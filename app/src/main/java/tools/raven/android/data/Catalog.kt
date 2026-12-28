package tools.raven.android.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

// MARK: - Theme catalog (ravenwo/themes/index.json)

data class ThemeColors(
    val bg: String?,
    val side: String?,
    val card: String?,
    val accent: String?,
    val text: String?,
    val muted: String?,
)

/** Six colors that draw a theme's preview card. */
data class ThemeSwatches(
    val bg: String,
    val side: String,
    val card: String,
    val accent: String,
    val text: String,
    val muted: String,
) {
    companion object {
        val Default = ThemeSwatches("#16181d", "#121419", "#1d2027", "#4c8dff", "#e6e9ef", "#9aa3b2")
    }
}

/** One theme in Raven's Theme Catalog. */
data class ThemeSummary(
    val id: String,
    val name: String,
    val description: String,
    val author: String,
    val version: String,
    val mode: String?,
    val file: String?,
    val url: String,
    val sha256: String?,
    val colors: ThemeColors?,
) {
    val swatches: ThemeSwatches
        get() {
            val fallback = ThemeSwatches.Default
            val source = colors ?: return fallback
            return ThemeSwatches(
                bg = source.bg ?: fallback.bg,
                side = source.side ?: fallback.side,
                card = source.card ?: fallback.card,
                accent = source.accent ?: fallback.accent,
                text = source.text ?: fallback.text,
                muted = source.muted ?: fallback.muted,
            )
        }
}

/** The Liquid Glass theme, shown first in the gallery and listed in the Theme Catalog. */
object LiquidGlass {
    const val Name = "Liquid Glass"
    const val Author = "Raven"
    const val Version = "1.0.0"
    const val Description =
        "Translucent, rounded glass surfaces that follow Apple's Liquid Glass look in dark and light mode."
    const val ThemeUrl =
        "https://raw.githubusercontent.com/ravenwo/themes/main/themes/liquid-glass.theme.css"
    const val SourceUrl =
        "https://github.com/ravenwo/themes/blob/main/themes/liquid-glass.theme.css"

    val Dark = ThemeSwatches("#081222", "#0c1a30", "#16294a", "#0a84ff", "#f2f7ff", "#9db2d2")
    val Light = ThemeSwatches("#e9f1ff", "#f4f8ff", "#ffffff", "#007aff", "#0a1424", "#586a86")

    val AsTheme = ThemeSummary(
        id = "liquid-glass",
        name = Name,
        description = Description,
        author = Author,
        version = Version,
        mode = null,
        file = "liquid-glass.theme.css",
        url = ThemeUrl,
        sha256 = null,
        colors = ThemeColors(Dark.bg, Dark.side, Dark.card, Dark.accent, Dark.text, Dark.muted),
    )
}

// MARK: - Plugin catalog (plugins/catalog.json)

/** One plugin in Raven's bundled plugin catalog. */
data class PluginSummary(
    val id: String,
    val description: String,
    val version: String,
    val author: String,
    val permissions: List<String>,
    val platforms: List<String>,
    val enabledByDefault: Boolean,
) {
    /** "call-timer" -> "Call Timer". */
    val displayName: String
        get() = id.split("-").joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }

    val platformList: List<String>
        get() = platforms.ifEmpty { listOf("desktop") }
}

// MARK: - Latest release (api.github.com/repos/ravenwo/raven/releases/latest)

/** What a release asset is for, read from its file name. */
enum class AssetKind(val title: String, val subtitle: String) {
    WindowsInstaller("Windows installer", "RavenInstaller.exe · Windows 10 or 11 (x64)"),
    MacDiskImage("Raven for macOS", "Raven.dmg · Apple silicon and Intel Macs"),
    BrowserChrome("Raven Web for Chrome", "raven-web-chrome.zip · Chrome, Edge, Brave"),
    BrowserFirefox("Raven Web for Firefox", "raven-web-firefox.zip · Firefox 128 or newer"),
    MacInstaller("macOS installer script", "raven-macos.sh · installs and updates Raven.app"),
    MacLoader("macOS loader", "Raven's macOS loader library"),
    Theme("Liquid Glass theme", "liquid-glass.theme.css · added by the Raven installers"),
    Other("Release file", "Asset on the GitHub release");

    companion object {
        /** The kinds to show first in the download list. */
        val Featured = listOf(WindowsInstaller, MacDiskImage, BrowserChrome, BrowserFirefox, Theme)

        fun of(name: String): AssetKind {
            val lower = name.lowercase()
            return when {
                lower == "raveninstaller.exe" -> WindowsInstaller
                lower == "raven.dmg" -> MacDiskImage
                lower == "raven-web-chrome.zip" -> BrowserChrome
                lower == "raven-web-firefox.zip" -> BrowserFirefox
                lower == "raven-macos.sh" -> MacInstaller
                lower == "liquid-glass.theme.css" -> Theme
                lower.startsWith("libraven_loader-macos-") && lower.endsWith(".dylib") -> MacLoader
                else -> Other
            }
        }
    }
}

data class ReleaseAsset(val name: String, val size: Long, val downloadUrl: String) {
    val kind: AssetKind get() = AssetKind.of(name)

    val sizeText: String
        get() {
            val kb = size / 1024.0
            return if (kb >= 1024) String.format(Locale.US, "%.1f MB", kb / 1024.0) else String.format(Locale.US, "%.0f KB", kb)
        }
}

data class ReleaseInfo(
    val tagName: String,
    val htmlUrl: String,
    val publishedAt: String?,
    val assets: List<ReleaseAsset>,
) {
    /** "v0.3.7" -> "0.3.7". */
    val version: String get() = if (tagName.startsWith("v")) tagName.drop(1) else tagName

    fun assetsOf(kind: AssetKind): List<ReleaseAsset> = assets.filter { it.kind == kind }

    /** Assets that are not one of the featured downloads. */
    val otherAssets: List<ReleaseAsset>
        get() = assets.filter { it.kind != AssetKind.Other && it.kind !in AssetKind.Featured }
}

/** Parses the public JSON files the app reads. */
object CatalogParser {
    fun parseThemes(json: String): List<ThemeSummary> {
        val root = JSONObject(json)
        return root.optJSONArray("themes").objects().map { obj ->
            val colors = obj.optJSONObject("colors")
            ThemeSummary(
                id = obj.optString("id"),
                name = obj.optString("name").ifEmpty { obj.optString("id") },
                description = obj.optString("description"),
                author = obj.optString("author").ifEmpty { "Raven" },
                version = obj.optString("version"),
                mode = obj.optString("mode").takeIf { it.isNotEmpty() },
                file = obj.optString("file").takeIf { it.isNotEmpty() },
                url = obj.optString("url"),
                sha256 = obj.optString("sha256").takeIf { it.isNotEmpty() },
                colors = colors?.let {
                    ThemeColors(
                        bg = it.optString("bg").takeIf { value -> value.isNotEmpty() },
                        side = it.optString("side").takeIf { value -> value.isNotEmpty() },
                        card = it.optString("card").takeIf { value -> value.isNotEmpty() },
                        accent = it.optString("accent").takeIf { value -> value.isNotEmpty() },
                        text = it.optString("text").takeIf { value -> value.isNotEmpty() },
                        muted = it.optString("muted").takeIf { value -> value.isNotEmpty() },
                    )
                },
            )
        }.filter { it.id.isNotEmpty() && it.url.isNotEmpty() }
    }

    fun parsePlugins(json: String): List<PluginSummary> {
        val root = JSONObject(json)
        return root.optJSONArray("plugins").objects().map { obj ->
            PluginSummary(
                id = obj.optString("id"),
                description = obj.optString("description"),
                version = obj.optString("version"),
                author = obj.optString("author"),
                permissions = obj.optJSONArray("permissions").strings(),
                platforms = obj.optJSONArray("platforms").strings(),
                enabledByDefault = obj.optBoolean("enabledByDefault", false),
            )
        }.filter { it.id.isNotEmpty() }.sortedBy { it.displayName.lowercase() }
    }

    fun parseRelease(json: String): ReleaseInfo {
        val root = JSONObject(json)
        val assets = root.optJSONArray("assets").objects().map { obj ->
            ReleaseAsset(
                name = obj.optString("name"),
                size = obj.optLong("size", 0L),
                downloadUrl = obj.optString("browser_download_url"),
            )
        }.filter { it.name.isNotEmpty() && it.downloadUrl.isNotEmpty() }
        return ReleaseInfo(
            tagName = root.optString("tag_name"),
            htmlUrl = root.optString("html_url"),
            publishedAt = root.optString("published_at").takeIf { it.isNotEmpty() },
            assets = assets,
        )
    }
}

private fun JSONArray?.objects(): List<JSONObject> {
    if (this == null) return emptyList()
    val list = ArrayList<JSONObject>(length())
    for (index in 0 until length()) {
        optJSONObject(index)?.let { list.add(it) }
    }
    return list
}

private fun JSONArray?.strings(): List<String> {
    if (this == null) return emptyList()
    val list = ArrayList<String>(length())
    for (index in 0 until length()) {
        val value = optString(index)
        if (value.isNotEmpty()) list.add(value)
    }
    return list
}
