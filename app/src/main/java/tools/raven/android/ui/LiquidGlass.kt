package tools.raven.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The soft multi-color backdrop the glass cards float over. */
@Composable
fun LiquidBackground(modifier: Modifier = Modifier, palette: GlassPalette = rememberGlassPalette()) {
    Canvas(modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(palette.backgroundTop, palette.backgroundBottom),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            size = size,
        )
        blob(
            center = Offset(size.width * 0.05f, size.height * 0.05f),
            radius = size.width * 0.62f,
            color = palette.glowBlue.copy(alpha = palette.glowOpacity),
        )
        blob(
            center = Offset(size.width, size.height * 0.2f),
            radius = size.width * 0.55f,
            color = palette.glowViolet.copy(alpha = palette.glowOpacity * 0.9f),
        )
        blob(
            center = Offset(size.width * 0.5f, size.height * 1.02f),
            radius = size.width * 0.68f,
            color = palette.glowTeal.copy(alpha = palette.glowOpacity * 0.8f),
        )
    }
}

private fun DrawScope.blob(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

/**
 * A card in the Liquid Glass style: a translucent white gradient, a tinted
 * glass fill and a bright hairline edge clipped to large rounded corners.
 * Android has no system glass effect, so the look is drawn with translucent
 * layers over the Liquid Background.
 */
fun Modifier.liquidGlass(palette: GlassPalette, cornerRadius: Dp = 28.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(elevation = 18.dp, shape = shape, ambientColor = palette.shadow, spotColor = palette.shadow)
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.72f),
                    if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.42f),
                ),
            ),
        )
        .background(palette.chipFill.copy(alpha = if (palette.isDark) 0.35f else 0.5f))
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(palette.edgeStrong, palette.edgeSoft, palette.edgeSoft),
            ),
            shape = shape,
        )
}
