package tools.raven.android.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Where the companion app reads its data: the same public files Raven's
 * desktop runtime uses.
 */
object RavenRepository {
    const val ThemeCatalogUrl = "https://raw.githubusercontent.com/ravenwo/themes/main/index.json"
    const val PluginCatalogUrl = "https://raw.githubusercontent.com/ravenwo/raven/main/plugins/catalog.json"
    const val LatestReleaseUrl = "https://api.github.com/repos/ravenwo/raven/releases/latest"
    const val ReleasesPageUrl = "https://github.com/ravenwo/raven/releases/latest"
    const val RepositoryUrl = "https://github.com/ravenwo/raven"
    const val ThemesRepositoryUrl = "https://github.com/ravenwo/themes"
    const val PluginsRepositoryUrl = "https://github.com/ravenwo/plugins"
    const val CommunityUrl = "https://discord.gg/m6NyWQkaSc"

    /** GETs `url` and returns the body as UTF-8 text. Call it off the main thread. */
    fun fetchText(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Raven-Android")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    fun themes(): List<ThemeSummary> = CatalogParser.parseThemes(fetchText(ThemeCatalogUrl))

    fun plugins(): List<PluginSummary> = CatalogParser.parsePlugins(fetchText(PluginCatalogUrl))

    fun latestRelease(): ReleaseInfo = CatalogParser.parseRelease(fetchText(LatestReleaseUrl))
}
