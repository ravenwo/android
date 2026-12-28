package tools.raven.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tools.raven.android.data.RavenRepository
import tools.raven.android.ui.GlassCard
import tools.raven.android.ui.GlassPalette
import tools.raven.android.ui.RavenMark
import tools.raven.android.ui.ScreenTitle
import tools.raven.android.ui.SectionHeader
import tools.raven.android.ui.openUrl

/** Version, links and a note about the Liquid Glass design. */
@Composable
fun AboutScreen(palette: GlassPalette, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenTitle("About", palette) }
        item {
            GlassCard(palette) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RavenMark(76.dp)
                    Text("Raven", color = palette.ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Version ${BuildConfigInfo.Version}", color = palette.muted, fontSize = 13.sp)
                    Text(
                        "The companion app for Raven, the open-source client modification for Discord Phoenix. Browse themes, plugins and downloads, with a Liquid Glass look that follows this phone or tablet.",
                        color = palette.muted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        item {
            GlassCard(palette) {
                SectionHeader("Links", Icons.Rounded.Download, palette)
                LinkRow("Raven on GitHub", RavenRepository.RepositoryUrl, palette) { openUrl(context, it) }
                LinkRow("Theme catalog", RavenRepository.ThemesRepositoryUrl, palette) { openUrl(context, it) }
                LinkRow("Plugin catalog", RavenRepository.PluginsRepositoryUrl, palette) { openUrl(context, it) }
                LinkRow("Join the Discord", RavenRepository.CommunityUrl, palette) { openUrl(context, it) }
            }
        }
        item {
            GlassCard(palette) {
                SectionHeader("About Liquid Glass", Icons.Rounded.Download, palette)
                Text(
                    "The interface uses translucent glass cards over a soft colored backdrop, with bright hairline edges and large rounded corners. iPhone and iPad build on Apple's Liquid Glass effect; this app draws the same look with translucent layers on Android.",
                    color = palette.muted,
                    fontSize = 13.sp,
                )
            }
        }
        item {
            Text(
                "Raven is not affiliated with Discord Inc. Licensed under EUPL-1.2.",
                color = palette.muted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
private fun LinkRow(title: String, url: String, palette: GlassPalette, onOpen: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(url) }
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = palette.ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text("↗", color = palette.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

/** The app's version, kept in one place for the About screen. */
object BuildConfigInfo {
    const val Version = "0.3.7"
}
