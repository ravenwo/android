package tools.raven.android.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.window.Dialog
import tools.raven.android.data.LiquidGlass
import tools.raven.android.data.ThemeSummary
import tools.raven.android.ui.EmptyCard
import tools.raven.android.ui.FailureCard
import tools.raven.android.ui.GlassButton
import tools.raven.android.ui.GlassCard
import tools.raven.android.ui.GlassPalette
import tools.raven.android.ui.Load
import tools.raven.android.ui.LoadingCard
import tools.raven.android.ui.Pill
import tools.raven.android.ui.ScreenTitle
import tools.raven.android.ui.SectionHeader
import tools.raven.android.ui.SwatchRow
import tools.raven.android.ui.ThemeCard
import tools.raven.android.ui.ThemePreview
import tools.raven.android.ui.UiState
import tools.raven.android.ui.liquidGlass
import tools.raven.android.ui.openUrl

/** The theme gallery: Liquid Glass first, then the Theme Catalog. */
@Composable
fun ThemesScreen(state: UiState, palette: GlassPalette, onRefresh: () -> Unit, modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf<ThemeSummary?>(null) }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTitle("Themes", palette, refreshing = state.refreshing, onRefresh = onRefresh) }
        item { ThemeCard(LiquidGlass.AsTheme, palette) { selected = LiquidGlass.AsTheme } }
        when (val themes = state.themes) {
            Load.Loading -> item { LoadingCard("Loading the theme catalog…", palette) }
            is Load.Failed -> item {
                FailureCard("The theme catalog could not load.", themes.message, palette, onRetry = onRefresh)
            }
            is Load.Loaded -> {
                // Liquid Glass is shown first as the built-in card, so skip its catalog copy.
                val catalogThemes = themes.value.filter { it.id != LiquidGlass.AsTheme.id }
                if (catalogThemes.isEmpty()) {
                    item { EmptyCard("The Theme Catalog is empty right now.", palette) }
                } else {
                    items(catalogThemes, key = { it.id }) { theme ->
                        ThemeCard(theme, palette) { selected = theme }
                    }
                }
            }
        }
    }
    selected?.let { theme ->
        ThemeDetailDialog(theme = theme, palette = palette) { selected = null }
    }
}

/** A theme's mock chat preview, its colors and its link, as a dialog. */
@Composable
fun ThemeDetailDialog(theme: ThemeSummary, palette: GlassPalette, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    val adaptive = theme.id == LiquidGlass.AsTheme.id
    var light by remember { mutableStateOf(false) }
    val swatches = if (adaptive) {
        if (light) LiquidGlass.Light else LiquidGlass.Dark
    } else {
        theme.swatches
    }
    val modeLabel = when {
        adaptive -> "Adaptive"
        theme.mode.isNullOrEmpty() -> "Theme"
        else -> theme.mode.replaceFirstChar { it.uppercase() }
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .liquidGlass(palette, 28.dp)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = theme.name,
                    color = palette.ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(palette.chipFill)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.ink, modifier = Modifier.size(18.dp))
                }
            }
            if (adaptive) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassButton("Dark", palette, prominent = !light) { light = false }
                    GlassButton("Light", palette, prominent = light) { light = true }
                }
            }
            ThemePreview(swatches)
            SwatchRow(swatches, palette)
            Text(
                theme.description.ifEmpty { "A theme for Raven." },
                color = palette.muted,
                fontSize = 13.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill(theme.author.ifEmpty { "Raven" }, palette)
                if (theme.version.isNotEmpty()) Pill("v${theme.version}", palette)
                Pill(modeLabel, palette)
            }
            Text(
                if (adaptive) {
                    "The Windows and macOS installers put liquid-glass.theme.css in Raven's themes folder for you. In Discord, open User Settings → Raven Settings → Themes → Liquid Glass and turn it on. The theme is also listed in the Theme Catalog."
                } else {
                    "In Discord, open User Settings → Raven Settings → Themes, import this theme by its URL, and turn it on."
                },
                color = palette.muted,
                fontSize = 13.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassButton(if (copied) "Copied" else "Copy theme URL", palette) {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Raven theme URL", theme.url))
                    copied = true
                }
                GlassButton("Open theme file", palette, prominent = false) { openUrl(context, theme.url) }
            }
        }
    }
}
