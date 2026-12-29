# Raven for Android

Raven for Android is **normal Discord for Android patched to run [Raven](https://github.com/ravenwo/raven)**:
the official Discord app with the Raven loader, the bundled Raven WebAssembly plugins, and
Raven's CSS themes (including Liquid Glass, which is installed in the Themes page from the start). You do not need a Phoenix alpha build, Nitro early
access, or a separate app.

## Install

1. Download `Raven-Discord-359024-arm64.apk` from [Releases](../../releases/latest).
2. Uninstall the Discord app from the Play Store. Raven signs the APK with its own key, so Android
   will not update over Discord's copy.
3. Install the APK and sign in. It installs as **Discord** (`com.discord`).

Raven's settings are inside Discord's settings. Open **Settings → Raven** to turn plugins on or off,
and **Themes** to turn on **Liquid Glass** or install a theme from the **Theme Catalog**
(themes from `ravenwo/themes` tagged `mobile`; the app reads the catalog from GitHub). Themes are
painted into Discord's color tables, so they follow the dark and light appearance. Plugins that
need desktop-only features carry a `desktop` platform label and show as unsupported on the phone
instead of failing to load.

Releases also keep `Raven-Android-359211-arm64.apk` (v0.3.7-android): the same patch on Discord
359.11 Alpha, installed next to Discord as **Raven** (`tools.raven.raven`).

## What is in the APK

- Discord 359.24 Stable (`versionCode` 359024), `arm64-v8a`, Android 7+.
- `lib/arm64-v8a/libapp.so`: Discord's new Rust client, which Discord already ships inside the
  normal app behind an early-access gate. The patcher makes its access evaluator return true and
  renames its `liblog.so` dependency to the loader; the launcher is made to always pick it.
- `lib/arm64-v8a/libplm.so`: the Raven loader (`raven-loader` built with the Android NDK).
- `lib/arm64-v8a/libshadowhook_nothing.so`: ShadowHook's helper library, loaded by the loader.
- `lib/arm64-v8a/libplm.plugins.so`: the packed plugins from
  [`ravenwo/plugins`](https://github.com/ravenwo/plugins) v1.0.1, installed on first launch and
  off by default.
- Signed with Raven's key (`CN=Raven`), v2 and v3.

The launcher and access-evaluator patches are found by pattern, so they work on Discord 359.24
Stable as well as 359.11 Alpha. The mobile runtime's locators match too: `raven-sigscan --check-mobile
libapp.so` (in `ravenwo/raven`) finds all four mobile locators — access evaluator, color tables,
viewer star and emoji check — in Discord 359.24 Stable's `libapp.so` and in 359.11 Alpha's. Other
Discord versions need the locators to match the build.

## Build

Needs a checkout of `ravenwo/raven` with the mobile crates, the Android NDK (r27 or newer), Rust
with the `aarch64-linux-android` target, `curl` and `unzip`.

```sh
export RAVEN_DIR=/path/to/raven
export ANDROID_NDK_HOME=/path/to/android-ndk
scripts/build-apk.sh
```

The script builds `libraven_loader.so` and `raven-patcher`, downloads the Discord 359024 splits
from the Vendetta tracker, downloads the packed plugin zip from the `ravenwo/plugins` v1.0.1
release (it checks that every plugin is a WebAssembly component), and writes
`dist/Raven-Discord-359024.apk`. `DISCORD_VERSION`, `PLUGINS_DIR` and `OUT` override the inputs
and output.
