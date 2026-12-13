package foursite.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Game colors that Material's color scheme has no slot for. */
@Immutable
data class GameColors(
    val cellFill: Color,
    val found: Color,
    val foundOutline: Color,
    val selected: Color,
    val muted: Color,
)

val LocalGameColors = staticCompositionLocalOf { Palette.Light.toGameColors() }

private fun Palette.toGameColors() = GameColors(
    cellFill = Color(cellFill),
    found = Color(found),
    foundOutline = Color(accent),
    selected = Color(selected),
    muted = Color(muted),
)

/**
 * Follows the phone's light or dark setting. It deliberately ignores wallpaper-based dynamic color,
 * so FourSite always looks like itself (NFR-7).
 */
@Composable
fun FourSiteTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val palette = if (darkTheme) Palette.Dark else Palette.Light
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(palette.accent),
            onPrimary = Color(palette.onAccent),
            background = Color(palette.background),
            onBackground = Color(palette.ink),
            surface = Color(palette.surface),
            onSurface = Color(palette.ink),
            surfaceVariant = Color(palette.cellFill),
            onSurfaceVariant = Color(palette.muted),
        )
    } else {
        lightColorScheme(
            primary = Color(palette.accent),
            onPrimary = Color(palette.onAccent),
            background = Color(palette.background),
            onBackground = Color(palette.ink),
            surface = Color(palette.surface),
            onSurface = Color(palette.ink),
            surfaceVariant = Color(palette.cellFill),
            onSurfaceVariant = Color(palette.muted),
        )
    }
    CompositionLocalProvider(LocalGameColors provides palette.toGameColors()) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
