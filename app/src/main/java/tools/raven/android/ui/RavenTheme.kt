package tools.raven.android.ui

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Reads `#rrggbb`, `#aarrggbb` or a CSS color name; a bad value gives gray. */
fun colorFromHex(hex: String): Color = try {
    Color(AndroidColor.parseColor(hex))
} catch (_: IllegalArgumentException) {
    Color(0xFF808A96)
}

/** The Liquid Glass colors of the app's interface, following the system appearance. */
data class GlassPalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val glowBlue: Color,
    val glowViolet: Color,
    val glowTeal: Color,
    val glowOpacity: Float,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val accentSoft: Color,
    val edgeStrong: Color,
    val edgeSoft: Color,
    val sheen: Color,
    val chipFill: Color,
    val shadow: Color,
)

@Composable
fun rememberGlassPalette(): GlassPalette = if (isSystemInDarkTheme()) DarkGlassPalette else LightGlassPalette

private val DarkGlassPalette = GlassPalette(
    isDark = true,
    backgroundTop = Color(0xFF081222),
    backgroundBottom = Color(0xFF0B1730),
    glowBlue = Color(0xFF0A84FF),
    glowViolet = Color(0xFF7C4DFF),
    glowTeal = Color(0xFF2DD4BF),
    glowOpacity = 0.42f,
    ink = Color(0xFFF2F7FF),
    muted = Color(0xFF9DB2D2),
    accent = Color(0xFF0A84FF),
    accentSoft = Color(0xFF64B5FF),
    edgeStrong = Color.White.copy(alpha = 0.42f),
    edgeSoft = Color.White.copy(alpha = 0.14f),
    sheen = Color.White.copy(alpha = 0.12f),
    chipFill = Color.White.copy(alpha = 0.12f),
    shadow = Color.Black.copy(alpha = 0.35f),
)

private val LightGlassPalette = GlassPalette(
    isDark = false,
    backgroundTop = Color(0xFFDFEAFF),
    backgroundBottom = Color(0xFFEEF5FF),
    glowBlue = Color(0xFF4AA8FF),
    glowViolet = Color(0xFFA78BFA),
    glowTeal = Color(0xFF5EEAD4),
    glowOpacity = 0.34f,
    ink = Color(0xFF0A1424),
    muted = Color(0xFF586A86),
    accent = Color(0xFF007AFF),
    accentSoft = Color(0xFF0060DF),
    edgeStrong = Color.White.copy(alpha = 0.95f),
    edgeSoft = Color.White.copy(alpha = 0.40f),
    sheen = Color.White.copy(alpha = 0.30f),
    chipFill = Color.Black.copy(alpha = 0.06f),
    shadow = Color.Black.copy(alpha = 0.14f),
)

@Composable
fun RavenTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFF0A84FF),
            onPrimary = Color.White,
            secondary = Color(0xFF64B5FF),
            background = Color(0xFF081222),
            onBackground = Color(0xFFF2F7FF),
            surface = Color(0xFF0C1A30),
            onSurface = Color(0xFFF2F7FF),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF007AFF),
            onPrimary = Color.White,
            secondary = Color(0xFF0060DF),
            background = Color(0xFFE9F1FF),
            onBackground = Color(0xFF0A1424),
            surface = Color(0xFFF4F8FF),
            onSurface = Color(0xFF0A1424),
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
