package tools.raven.android.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tools.raven.android.data.AssetKind
import tools.raven.android.data.ReleaseAsset
import tools.raven.android.data.ThemeSummary
import tools.raven.android.data.ThemeSwatches

/** Opens an https link in the browser. */
fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    } catch (_: ActivityNotFoundException) {
        // No browser to open it with.
    }
}

/** A padded, full-width Liquid Glass card for a screen section. */
@Composable
fun GlassCard(
    palette: GlassPalette,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(palette, cornerRadius)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** The Raven mark: a Liquid Glass tile with a white feather. */
@Composable
fun RavenMark(size: Dp = 64.dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.235f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF0A84FF), Color(0xFF5AC8FA)))),
    ) {
        Canvas(Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(w * 0.28f, h * 0.2f),
                    radius = w * 0.6f,
                ),
                radius = w * 0.6f,
                center = Offset(w * 0.28f, h * 0.2f),
            )
            fun feather(x1: Float, y1: Float, x2: Float, y2: Float, alpha: Float) {
                drawLine(
                    color = Color.White.copy(alpha = alpha),
                    start = Offset(w * x1, h * y1),
                    end = Offset(w * x2, h * y2),
                    strokeWidth = w * 0.105f,
                    cap = StrokeCap.Round,
                )
            }
            feather(0.32f, 0.70f, 0.47f, 0.32f, 1f)
            feather(0.48f, 0.73f, 0.63f, 0.36f, 0.82f)
            feather(0.63f, 0.76f, 0.76f, 0.47f, 0.64f)
        }
        Box(
            Modifier
                .matchParentSize()
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f)),
                    ),
                    shape = shape,
                ),
        )
    }
}

/** Small uppercase heading for a card section. */
@Composable
fun SectionHeader(title: String, icon: ImageVector, palette: GlassPalette) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(icon, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(16.dp))
        Text(
            text = title.uppercase(),
            color = palette.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        )
    }
}

/** A small glass capsule with a label. */
@Composable
fun Pill(text: String, palette: GlassPalette) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.chipFill)
            .border(0.5.dp, palette.edgeSoft, CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(text, color = palette.ink.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** A capsule button that fits the glass cards. */
@Composable
fun GlassButton(
    text: String,
    palette: GlassPalette,
    modifier: Modifier = Modifier,
    prominent: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (prominent) palette.accent else palette.chipFill)
            .border(0.75.dp, if (prominent) Color.White.copy(alpha = 0.3f) else palette.edgeSoft, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(
            text = text,
            color = if (prominent) Color.White else palette.ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** A theme's six colors, in a compact grid. */
@Composable
fun SwatchGrid(swatches: ThemeSwatches, cell: Dp = 15.dp) {
    val gap = 3.dp
    val rows = listOf(
        listOf(swatches.bg, swatches.side, swatches.card),
        listOf(swatches.accent, swatches.text, swatches.muted),
    )
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        for (row in rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (hex in row) {
                    Box(
                        Modifier
                            .size(cell)
                            .clip(RoundedCornerShape(cell * 0.32f))
                            .background(colorFromHex(hex))
                            .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(cell * 0.32f)),
                    )
                }
            }
        }
    }
}

/** A theme's six colors with their names, side by side. */
@Composable
fun SwatchRow(swatches: ThemeSwatches, palette: GlassPalette) {
    val items = listOf(
        "Background" to swatches.bg,
        "Sidebar" to swatches.side,
        "Card" to swatches.card,
        "Accent" to swatches.accent,
        "Text" to swatches.text,
        "Muted" to swatches.muted,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for ((label, hex) in items) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorFromHex(hex))
                        .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(8.dp)),
                )
                Text(
                    text = label,
                    color = palette.muted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** A small mock Discord window painted with a theme's colors. */
@Composable
fun ThemePreview(swatches: ThemeSwatches, modifier: Modifier = Modifier) {
    val bg = colorFromHex(swatches.bg)
    val side = colorFromHex(swatches.side)
    val card = colorFromHex(swatches.card)
    val accent = colorFromHex(swatches.accent)
    val text = colorFromHex(swatches.text)
    val muted = colorFromHex(swatches.muted)
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape),
    ) {
        Column(
            modifier = Modifier
                .size(width = 76.dp, height = 196.dp)
                .background(side)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(16.dp).clip(CircleShape).background(accent))
                Box(
                    Modifier
                        .size(26.dp, 5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(text.copy(alpha = 0.85f)),
                )
            }
            listOf(38, 46, 38, 38).forEachIndexed { index, width ->
                Box(
                    Modifier
                        .size(width.dp, 5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (index == 1) accent.copy(alpha = 0.85f) else muted.copy(alpha = 0.45f)),
                )
            }
            Box(Modifier.weight(1f))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(card)
                    .border(0.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp)),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .height(196.dp)
                .background(bg)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                Modifier
                    .size(84.dp, 6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(text.copy(alpha = 0.9f)),
            )
            MessageRow(card, accent, text, muted)
            MessageRow(card, accent, text, muted)
            Box(Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(card.copy(alpha = 0.9f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(9.dp)),
                )
                Box(Modifier.size(22.dp).clip(CircleShape).background(accent))
            }
        }
    }
}

@Composable
private fun MessageRow(card: Color, accent: Color, text: Color, muted: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(18.dp).clip(CircleShape).background(accent.copy(alpha = 0.9f)))
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(card.copy(alpha = 0.85f))
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(Modifier.size(52.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(text.copy(alpha = 0.8f)))
            Box(Modifier.size(104.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(muted.copy(alpha = 0.6f)))
            Box(Modifier.size(72.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(muted.copy(alpha = 0.4f)))
        }
    }
}

fun iconFor(kind: AssetKind): ImageVector = when (kind) {
    AssetKind.WindowsInstaller -> Icons.Rounded.Computer
    AssetKind.MacDiskImage -> Icons.Rounded.Laptop
    AssetKind.BrowserChrome, AssetKind.BrowserFirefox -> Icons.Rounded.Public
    AssetKind.MacInstaller, AssetKind.MacLoader -> Icons.Rounded.Build
    AssetKind.Theme -> Icons.Rounded.Palette
    AssetKind.Other -> Icons.Rounded.Description
}

/** A release asset that opens its download when tapped. */
@Composable
fun DownloadRow(asset: ReleaseAsset, palette: GlassPalette, onOpen: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.chipFill)
            .border(0.5.dp, palette.edgeSoft.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            .clickable { onOpen(asset.downloadUrl) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(palette.accent, palette.accent.copy(alpha = 0.55f)))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(iconFor(asset.kind), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(asset.kind.title, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                text = asset.kind.subtitle,
                color = palette.muted,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(asset.sizeText, color = palette.muted, fontSize = 10.sp)
            Icon(Icons.Rounded.Download, contentDescription = "Download", tint = palette.accentSoft, modifier = Modifier.size(20.dp))
        }
    }
}

/** A row for a screen's loading state. */
@Composable
fun LoadingCard(text: String, palette: GlassPalette) {
    GlassCard(palette, cornerRadius = 22.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CircularProgressIndicator(Modifier.size(16.dp), color = palette.accentSoft, strokeWidth = 2.dp)
            Text(text, color = palette.muted, fontSize = 13.sp)
        }
    }
}

/** A card with a single muted message, for empty lists. */
@Composable
fun EmptyCard(text: String, palette: GlassPalette) {
    GlassCard(palette, cornerRadius = 22.dp) {
        Text(text, color = palette.muted, fontSize = 13.sp)
    }
}

/** A card for a screen's error state, with a retry button. */
@Composable
fun FailureCard(title: String, message: String, palette: GlassPalette, onRetry: () -> Unit) {
    GlassCard(palette, cornerRadius = 22.dp) {
        Text(title, color = palette.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(message, color = palette.muted, fontSize = 13.sp)
        GlassButton(text = "Try again", palette = palette, prominent = false, onClick = onRetry)
    }
}

/** A screen's title with an optional circular refresh button. */
@Composable
fun ScreenTitle(
    title: String,
    palette: GlassPalette,
    refreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            color = palette.ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (onRefresh != null) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.chipFill)
                    .border(0.5.dp, palette.edgeSoft, CircleShape)
                    .clickable(onClick = onRefresh),
                contentAlignment = Alignment.Center,
            ) {
                if (refreshing) {
                    CircularProgressIndicator(Modifier.size(16.dp), color = palette.accentSoft, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = palette.ink, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/** The theme card in the gallery and search results. */
@Composable
fun ThemeCard(theme: ThemeSummary, palette: GlassPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(palette, 24.dp)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(colorFromHex(theme.swatches.bg))
                .border(0.75.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                .padding(7.dp),
        ) {
            SwatchGrid(theme.swatches)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = theme.name,
                    color = palette.ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                val modeLabel = theme.mode?.takeIf { it.isNotEmpty() }?.uppercase() ?: "ADAPTIVE"
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.chipFill)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(modeLabel, color = palette.accentSoft, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                }
            }
            Text(
                text = theme.description.ifEmpty { "A theme for Raven." },
                color = palette.muted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text("by ${theme.author.ifEmpty { "Raven" }}", color = palette.muted.copy(alpha = 0.85f), fontSize = 11.sp)
        }
    }
}

/** One plugin in the catalog list. */
@Composable
fun PluginCard(plugin: tools.raven.android.data.PluginSummary, palette: GlassPalette) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(palette, 20.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = plugin.displayName,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f),
            )
            if (plugin.version.isNotEmpty()) {
                Text("v${plugin.version}", color = palette.muted, fontSize = 11.sp)
            }
        }
        Text(plugin.description.ifEmpty { "A Raven plugin." }, color = palette.muted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            plugin.platformList.forEach { platform ->
                Pill(if (platform == "mobile") "Mobile" else "Desktop", palette)
            }
            if (plugin.enabledByDefault) Pill("On by default", palette)
        }
    }
}
