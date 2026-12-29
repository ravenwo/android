# Raven for Android

Raven for Android is **Discord, patched to run [Raven](https://github.com/ravenwo/raven)** inside it:
a real Discord Phoenix build with the Raven loader, the bundled Raven WebAssembly plugins, and
Raven's CSS themes (including Liquid Glass). It is not a separate chat app: it is the official
Discord Android build with Raven added.

## Install

1. Download `Raven-Android-359211-arm64.apk` from [Releases](../../releases/latest).
2. Install it and sign in with your Discord account. The app installs as **Raven**
   (`tools.raven.raven`) next to the Discord app you already have.

Raven's settings are inside Discord's settings. Open **Settings -> Raven** to turn plugins on or off,
and **Themes** to import a theme: paste
`https://raw.githubusercontent.com/ravenwo/themes/main/themes/liquid-glass.theme.css`
in *Import from a link* and turn **Liquid Glass** on. Themes are painted into Discord's color
tables, so they follow the dark and light appearance.

## What is in the APK

- Discord Phoenix 359.11 Alpha (`versionCode` 359211), `arm64-v8a`, Android 7+.
- `lib/arm64-v8a/libplm.so`: the Raven loader (`raven-loader` built with the Android NDK).
- `lib/arm64-v8a/libshadowhook_nothing.so`: ShadowHook's helper library, loaded by the loader.
- `lib/arm64-v8a/libplm.plugins.so`: the 68 bundled plugins from
  [`ravenwo/plugins`](https://github.com/ravenwo/plugins) v1.0.0, installed on first launch and
  off by default.
- Discord's launcher and access gate patched open, signed with Raven's key (`CN=Raven`).

Discord 359211 is the build Raven's mobile locators and color tables are pinned to. Other Discord
versions need their locators checked first.

## Build

Needs a checkout of `ravenwo/raven` with the mobile crates, the Android NDK (r27 or newer), Rust
with the `aarch64-linux-android` target, `curl`, `unzip` and `sha256sum`.

```sh
export RAVEN_DIR=/path/to/raven
export ANDROID_NDK_HOME=/path/to/android-ndk
scripts/build-apk.sh
```

The script builds `libraven_loader.so` and `raven-patcher`, downloads the Discord 359211 splits
from the Vendetta tracker, downloads the plugin bundle from the `ravenwo/plugins` v1.0.0 release,
and writes `dist/Raven-Android-359211.apk`. `DISCORD_VERSION`, `PLUGINS_DIR` and `OUT` override the
inputs and output.
