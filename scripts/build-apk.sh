#!/usr/bin/env bash
# Builds Raven for Android: normal Discord's split APKs patched with the Raven
# loader, the bundled wasm plugins and CSS theme support. The merged APK keeps
# Discord's package (com.discord) and label, so it installs as normal Discord.
#
#   RAVEN_DIR         checkout of ravenwo/raven with the mobile crates (required)
#   ANDROID_NDK_HOME  Android NDK r27 or newer (required)
#   DISCORD_VERSION   Discord versionCode to patch (default 359024, 359.24 Stable)
#   PLUGINS_DIR       directory of packed .wasm plugins (default: ravenwo/plugins v1.0.1 zip)
#   OUT               output APK (default dist/Raven-Discord-<version>.apk)
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RAVEN_DIR="${RAVEN_DIR:?set RAVEN_DIR to a raven checkout with the mobile crates}"
ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"
: "${ANDROID_NDK_HOME:?set ANDROID_NDK_HOME to the Android NDK}"
DISCORD_VERSION="${DISCORD_VERSION:-359024}"
OUT="${OUT:-$here/dist/Raven-Discord-$DISCORD_VERSION.apk}"
TRACKER="https://tracker.vendetta.rocks/tracker"
BUILD="$here/build"
rm -rf "$BUILD"
mkdir -p "$BUILD/plugins" "$BUILD/splits" "$(dirname "$OUT")"

case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) host=windows-x86_64; exe=.exe ;;
  *) host=linux-x86_64; exe= ;;
esac
TC="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$host"
tool() { if [ -n "$2" ] && [ -f "$1$2" ]; then printf '%s' "$1$2"; elif [ -x "$1" ]; then printf '%s' "$1"; else printf '%s' "$1$2"; fi; }
CLANG="$(tool "$TC/bin/aarch64-linux-android28-clang" .cmd)"
CXX="$(tool "$TC/bin/aarch64-linux-android28-clang++" .cmd)"
AR="$(tool "$TC/bin/llvm-ar" .exe)"
STRIP="$(tool "$TC/bin/llvm-strip" .exe)"
clang_include="$(ls -d "$TC"/lib/clang/*/include 2>/dev/null | head -n 1 || true)"
native() { if command -v cygpath >/dev/null 2>&1; then cygpath -m "$1"; else printf '%s' "$1"; fi; }
sysroot="$(native "$TC/sysroot")"
bindgen_args="--target=aarch64-linux-android28 --sysroot=$sysroot -isystem $(native "$clang_include") -isystem $sysroot/usr/include -isystem $sysroot/usr/include/aarch64-linux-android"

echo "Building the Raven Android loader..."
(cd "$RAVEN_DIR" && env \
  CC_aarch64_linux_android="$CLANG" \
  AR_aarch64_linux_android="$AR" \
  CXX_aarch64_linux_android="$CXX" \
  CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$CLANG" \
  "BINDGEN_EXTRA_CLANG_ARGS_aarch64-linux-android=$bindgen_args" \
  cargo build --release --target aarch64-linux-android -p raven-loader)
if [ -x "$STRIP" ]; then
  "$STRIP" --strip-unneeded "$RAVEN_DIR/target/aarch64-linux-android/release/libraven_loader.so"
fi

echo "Building the patcher..."
(cd "$RAVEN_DIR" && cargo build --release -p raven-patcher)

if [ -n "${PLUGINS_DIR:-}" ]; then
  cp "$PLUGINS_DIR"/*.wasm "$BUILD/plugins/"
else
  echo "Downloading the packed plugins from ravenwo/plugins v1.0.1..."
  zip="$BUILD/plugins.zip"
  curl -fsSL -o "$zip" "https://github.com/ravenwo/plugins/releases/download/v1.0.1/raven-plugins-wasm-v1.0.1.zip"
  unzip -q -o "$zip" -d "$BUILD/plugins"
  rm -f "$zip"
fi

shopt -s nullglob
wasm=("$BUILD"/plugins/*.wasm)
shopt -u nullglob
if [ "${#wasm[@]}" -eq 0 ]; then
  echo "build-apk.sh: no .wasm plugins found" >&2
  exit 1
fi
for plugin in "${wasm[@]}"; do
  magic="$(od -An -tx1 -N8 "$plugin" | tr -d ' 
')"
  if [ "$magic" != "0061736d0d000100" ]; then
    echo "build-apk.sh: $(basename "$plugin") is not a WebAssembly component" >&2
    exit 1
  fi
done
echo "Using ${#wasm[@]} packed WebAssembly plugins"

echo "Downloading Discord $DISCORD_VERSION..."
for split in base config.arm64_v8a config.xxhdpi config.en; do
  curl -fsSL -o "$BUILD/splits/$split.apk" "$TRACKER/download/$DISCORD_VERSION/$split"
done

pargs=()
for plugin in "$BUILD"/plugins/*.wasm; do
  pargs+=(--plugin "$plugin")
done

echo "Patching and signing..."
"$RAVEN_DIR/target/release/raven-patcher$exe" --merge \
  --out "$OUT" \
  --loader "$RAVEN_DIR/target/aarch64-linux-android/release/libraven_loader.so" \
  --lib "$RAVEN_DIR/target/aarch64-linux-android/release/libshadowhook_nothing.so" \
  "${pargs[@]}" \
  "$BUILD/splits/base.apk" "$BUILD/splits/config.arm64_v8a.apk" \
  "$BUILD/splits/config.xxhdpi.apk" "$BUILD/splits/config.en.apk"

echo "Raven for Discord on Android: $OUT"
