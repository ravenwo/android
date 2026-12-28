# Raven for Android

Raven for Android is the companion app for [Raven](https://github.com/ravenwo/raven),
the open-source client modification for Discord Phoenix. It shows the latest
release and its downloads, the Theme Catalog, and the bundled plugin catalog,
with a Liquid Glass look that follows the system's dark or light theme.

This repository is the home of Raven for Android. It is part of the [Raven](https://github.com/ravenwo/raven) org.

## Features

- **Get Raven** — the latest release from GitHub with its downloads: the Windows installer, `Raven.dmg` for macOS, the Raven Web browser extension for Chrome and Firefox, the Liquid Glass theme, and the other release files. Tap a row to open the download.
- **Themes** — the Liquid Glass theme with Dark and Light previews, then the themes from [`ravenwo/themes`](https://github.com/ravenwo/themes). Each theme opens a dialog with a mock chat preview painted in its colors, its color swatches, and buttons to copy its URL or open the theme file.
- **Plugins** — the bundled plugin catalog from [`plugins/catalog.json`](https://github.com/ravenwo/raven/blob/main/plugins/catalog.json) with search by name or description and Desktop/Mobile tags.
- **About** — links to Raven's GitHub, the catalogs and the Discord, plus a note on the Liquid Glass design.

## Liquid Glass design

The interface uses a Liquid Glass look built with Jetpack Compose:

- A soft, multi-color backdrop (`LiquidBackground`: blue, violet and teal radial glows over deep navy in dark mode, a cool sky-tinted white in light mode) that the glass cards float over.
- Translucent glass cards (`Modifier.liquidGlass`): a white vertical gradient, a tinted glass fill, a bright hairline edge (`Brush.linearGradient` border), large continuous corner radii and a soft colored shadow.
- On iPhone and iPad the companion iOS app uses Apple's native Liquid Glass effect on iOS 26 and later; Android has no system glass effect, so this app draws the same layers itself.
- The app's palette matches the Liquid Glass theme in [`themes/liquid-glass.theme.css`](https://github.com/ravenwo/themes/blob/main/themes/liquid-glass.theme.css): `#081222`/`#0c1a30`/`#16294a` with the `#0a84ff` accent in dark mode, and `#e9f1ff`/`#f4f8ff`/`#ffffff` with `#007aff` in light mode.
- The launcher icon is an adaptive icon with the same blue glass tile and white feather as the other Raven icons.

## Requirements

- Android Studio (Ladybug or newer) or the Android SDK with platform 35
- JDK 17
- An Android 8.0 (API 26) or newer device or emulator

## Build and run

The project uses Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21 and the Compose BOM 2024.12.01.

```sh
sh gradlew assembleDebug                # builds app/build/outputs/apk/debug/app-debug.apk
sh gradlew installDebug                 # installs on a connected device or emulator
```

In Command Prompt use `gradlew.bat assembleDebug`. Or open the repository root in Android Studio and click Run.

On macOS or Linux, if Git did not keep the executable bit on `gradlew`, run `chmod +x gradlew` (or call it with `sh gradlew` as shown).

## Data sources

The app reads the same public files as Raven itself:

| What | URL |
| :--- | :--- |
| Theme Catalog | `https://raw.githubusercontent.com/ravenwo/themes/main/index.json` |
| Plugin Catalog | `https://raw.githubusercontent.com/ravenwo/raven/main/plugins/catalog.json` |
| Latest release | `https://api.github.com/repos/ravenwo/raven/releases/latest` |
| Liquid Glass theme | `https://raw.githubusercontent.com/ravenwo/themes/main/themes/liquid-glass.theme.css` |

`RavenRepository` fetches the JSON with `HttpURLConnection` on `Dispatchers.IO`; `CatalogParser` reads it with `org.json`, which is part of Android. The refresh button on each screen loads the data again.

## Layout

| Path | Description |
| :--- | :--- |
| `app/src/main/java/tools/raven/android/data/` | `Catalog.kt` (models, JSON parsing, asset classification, Liquid Glass constants) and `RavenRepository.kt` |
| `app/src/main/java/tools/raven/android/ui/` | `RavenApp.kt` (tabs), `RavenViewModel.kt` (load state), `RavenTheme.kt` (palette), `LiquidGlass.kt` (backdrop and glass cards), `Components.kt` (shared glass components) |
| `app/src/main/java/tools/raven/android/ui/screens/` | Home (downloads), Themes (gallery and theme dialog), Plugins (search), About |
| `app/src/main/res/` | Strings, theme, colors and the adaptive launcher icon (vectors) |
| `gradle/libs.versions.toml` | Version catalog |

## Notes

- The app is a companion for Raven on Discord Phoenix; it does not connect to your Discord account or change Discord on the phone.
- Raven is not affiliated with Discord Inc. Licensed under EUPL-1.2.
