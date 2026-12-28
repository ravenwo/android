package tools.raven.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tools.raven.android.data.AssetKind
import tools.raven.android.data.LiquidGlass
import tools.raven.android.data.RavenRepository
import tools.raven.android.data.ReleaseInfo
import tools.raven.android.data.ThemeSummary
import tools.raven.android.ui.DownloadRow
import tools.raven.android.ui.GlassButton
import tools.raven.android.ui.GlassCard
import tools.raven.android.ui.GlassPalette
import tools.raven.android.ui.Load
import tools.raven.android.ui.Pill
import tools.raven.android.ui.RavenMark
import tools.raven.android.ui.ScreenTitle
import tools.raven.android.ui.SectionHeader
import tools.raven.android.ui.ThemePreview
import tools.raven.android.ui.UiState
import tools.raven.android.ui.openUrl

/** Downloads for the latest release and the steps to install them. */
@Composable
fun HomeScreen(state: UiState, palette: GlassPalette, onRefresh: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<ThemeSummary?>(null) }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenTitle("Get Raven", palette, refreshing = state.refreshing, onRefresh = onRefresh) }
        item { HomeHeader(state.release, palette) }
        item {
            DownloadCard(
                release = state.release,
                palette = palette,
                onRetry = onRefresh,
                onOpen = { url -> openUrl(context, url) },
            )
        }
        item { InstallCard(palette) }
        item { LiquidGlassPromo(palette) { selected = LiquidGlass.AsTheme } }
    }
    selected?.let { theme ->
        ThemeDetailDialog(theme = theme, palette = palette) { selected = null }
    }
}

@Composable
private fun HomeHeader(release: Load<ReleaseInfo>, palette: GlassPalette) {
    GlassCard(palette) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            RavenMark(56.dp)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Raven", color = palette.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Plugins, themes and more for Discord Phoenix.",
                    color = palette.muted,
                    fontSize = 13.sp,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Pill("Windows", palette)
            Pill("macOS", palette)
            Pill("Browser", palette)
        }
        if (release is Load.Loaded) {
            Text(
                "Latest release: v${release.value.version}",
                color = palette.ink.copy(alpha = 0.85f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun DownloadCard(
    release: Load<ReleaseInfo>,
    palette: GlassPalette,
    onRetry: () -> Unit,
    onOpen: (String) -> Unit,
) {
    GlassCard(palette) {
        SectionHeader("Download", Icons.Rounded.Download, palette)
        when (release) {
            Load.Loading -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = palette.accentSoft,
                    strokeWidth = 2.dp,
                )
                Text("Checking the latest release…", color = palette.muted, fontSize = 13.sp)
            }
            is Load.Failed -> {
                Text(
                    "The release list could not load. ${release.message}",
                    color = palette.muted,
                    fontSize = 13.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassButton("Try again", palette, prominent = false, onClick = onRetry)
                    GlassButton("GitHub Releases", palette) { onOpen(RavenRepository.ReleasesPageUrl) }
                }
            }
            is Load.Loaded -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (kind in AssetKind.Featured) {
                        for (asset in release.value.assetsOf(kind)) {
                            DownloadRow(asset, palette, onOpen)
                        }
                    }
                }
                if (release.value.otherAssets.isNotEmpty()) {
                    Text(
                        "More release files",
                        color = palette.ink.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (asset in release.value.otherAssets) {
                            DownloadRow(asset, palette, onOpen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstallCard(palette: GlassPalette) {
    GlassCard(palette) {
        SectionHeader("Install", Icons.Rounded.Download, palette)
        InstallStep(1, "Windows: run RavenInstaller.exe and click Install. It needs no administrator rights.", palette)
        InstallStep(2, "macOS: open Raven.dmg and double-click Install Raven.command, then open Raven.app.", palette)
        InstallStep(3, "Browser: unpack raven-web-chrome.zip or raven-web-firefox.zip and load the folder as an unpacked extension.", palette)
        InstallStep(4, "In Discord, open User Settings → Raven Settings → Themes → Liquid Glass and turn it on. The Raven installers add the theme to your themes folder for you.", palette)
    }
}

@Composable
private fun InstallStep(number: Int, text: String, palette: GlassPalette) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(palette.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", color = androidx.compose.ui.graphics.Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Text(text, color = palette.ink.copy(alpha = 0.88f), fontSize = 13.sp)
    }
}

@Composable
private fun LiquidGlassPromo(palette: GlassPalette, onClick: () -> Unit) {
    GlassCard(palette, modifier = Modifier.clickable(onClick = onClick)) {
        SectionHeader(LiquidGlass.Name, Icons.Rounded.Download, palette)
        Text(LiquidGlass.Description, color = palette.muted, fontSize = 13.sp)
        ThemePreview(if (palette.isDark) LiquidGlass.Dark else LiquidGlass.Light)
        Text(
            "Open theme preview",
            color = palette.accentSoft,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
