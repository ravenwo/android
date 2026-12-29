#!/usr/bin/env bash
# Builds Raven for Android: the official Discord split APKs patched with the Raven
# loader, the bundled wasm plugins and CSS theme support.
#
#   RAVEN_DIR         checkout of ravenwo/raven with the mobile crates (required)
#   ANDROID_NDK_HOME  Android NDK r27 or newer (required)
#   DISCORD_VERSION   Discord versionCode to patch (default 359211)
#   PLUGINS_DIR       directory of .wasm plugins (default: ravenwo/plugins v1.0.0 zip)
#   OUT               output APK (default dist/Raven-Android-<version>.apk)
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RAVEN_DIR="${RAVEN_DIR:?set RAVEN_DIR to a raven checkout with the mobile crates}"
ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"
: "${ANDROID_NDK_HOME:?set ANDROID_NDK_HOME to the Android NDK}"
DISCORD_VERSION="${DISCORD_VERSION:-359211}"
OUT="${OUT:-$here/dist/Raven-Android-$DISCORD_VERSION.apk}"
TRACKER="https://tracker.vendetta.rocks/tracker"
BUILD="$here/build"
rm -rf "$BUILD"
mkdir -p "$BUILD/plugins" "$BUILD/splits" "$(dirname "$OUT")"

case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) host=windows-x86_64 ;;
  *) host=linux-x86_64 ;;
esac
TC="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$host"
CLANG="$TC/bin/aarch64-linux-android28-clang"
[ -x "$CLANG" ] || CLANG="$CLANG.cmd"
native() { if command -v cygpath >/dev/null 2>&1; then cygpath -m "$1"; else printf '%s' "$1"; fi; }
bindgen_args="--target=aarch64-linux-android28 --sysroot=$(native "$TC/sysroot") -isystem $(native "$TC/lib/clang/18/include")"

echo "Building the Raven Android loader..."
(cd "$RAVEN_DIR" && env \
  CC_aarch64_linux_android="$CLANG" \
  AR_aarch64_linux_android="$TC/bin/llvm-ar" \
  CXX_aarch64_linux_android="$TC/bin/aarch64-linux-android28-clang++" \
  CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER="$CLANG" \
  "BINDGEN_EXTRA_CLANG_ARGS_aarch64-linux-android=$bindgen_args" \
  cargo build --release --target aarch64-linux-android -p raven-loader)
if [ -x "$TC/bin/llvm-strip" ]; then
  "$TC/bin/llvm-strip" --strip-unneeded "$RAVEN_DIR/target/aarch64-linux-android/release/libraven_loader.so"
fi

echo "Building the patcher..."
(cd "$RAVEN_DIR" && cargo build --release -p raven-patcher)

if [ -n "${PLUGINS_DIR:-}" ]; then
  cp "$PLUGINS_DIR"/*.wasm "$BUILD/plugins/"
else
  echo "Downloading the bundled plugins..."
  zip="$BUILD/plugins.zip"
  curl -fsSL -o "$zip" "https://github.com/ravenwo/plugins/releases/download/v1.0.0/raven-plugins-wasm-v1.0.0.zip"
  unzip -q -o "$zip" -d "$BUILD/plugins"
  rm -f "$zip"
fi

echo "Downloading Discord $DISCORD_VERSION..."
for split in base config.arm64_v8a config.xxhdpi config.en; do
  curl -fsSL -o "$BUILD/splits/$split.apk" "$TRACKER/download/$DISCORD_VERSION/$split"
done

pargs=()
for plugin in "$BUILD"/plugins/*.wasm; do
  pargs+=(--plugin "$plugin")
done

echo "Patching and signing..."
"$RAVEN_DIR/target/release/raven-patcher" --merge \
  --package tools.raven.raven --label Raven --out "$OUT" \
  --loader "$RAVEN_DIR/target/aarch64-linux-android/release/libraven_loader.so" \
  --lib "$RAVEN_DIR/target/aarch64-linux-android/release/libshadowhook_nothing.so" \
  "${pargs[@]}" \
  "$BUILD/splits/base.apk" "$BUILD/splits/config.arm64_v8a.apk" \
  "$BUILD/splits/config.xxhdpi.apk" "$BUILD/splits/config.en.apk"

echo "Raven for Android: $OUT"
