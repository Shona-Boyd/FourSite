package foursite.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import foursite.app.R

/** Game colors that Material's color scheme has no slot for. */
@Immutable
data class GameColors(
    val cellFill: Color,
    val selected: Color,
    val muted: Color,
    val chip: Color,
    val onChip: Color,
    val paperDots: Color,
    val circles: List<Color>,
    val loops: List<Color>,
    val groupCards: List<Color>,
    val groupEdges: List<Color>,
) {
    /** The loop color for the word found in this position, counting from 0. */
    fun loopFor(foundIndex: Int): Color = loops[foundIndex % loops.size]

    /** The card fill for the group solved in this position, counting from 0. */
    fun groupCardFor(solvedIndex: Int): Color = groupCards[solvedIndex % groupCards.size]

    /** The card edge for the group solved in this position, counting from 0. */
    fun groupEdgeFor(solvedIndex: Int): Color = groupEdges[solvedIndex % groupEdges.size]
}

val LocalGameColors = staticCompositionLocalOf { Palette.Light.toGameColors() }

private fun Palette.toGameColors() = GameColors(
    cellFill = Color(cellFill),
    selected = Color(selected),
    muted = Color(muted),
    chip = Color(chip),
    onChip = Color(onChip),
    paperDots = Color(paperDots),
    circles = circles.map(::Color),
    loops = loops.map(::Color),
    groupCards = groupCards.map(::Color),
    groupEdges = groupEdges.map(::Color),
)

/** Bricolage Grotesque, bundled as one variable font (SIL Open Font License, see licenses/). */
@OptIn(ExperimentalTextApi::class)
val Bricolage = FontFamily(
    listOf(FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold).map { weight ->
        Font(
            resId = R.font.bricolage_grotesque,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    },
)

private val FourSiteTypography = Typography().let { base ->
    fun TextStyle.bricolage() = copy(fontFamily = Bricolage)
    base.copy(
        displayLarge = base.displayLarge.bricolage(),
        displayMedium = base.displayMedium.bricolage(),
        displaySmall = base.displaySmall.bricolage(),
        headlineLarge = base.headlineLarge.bricolage(),
        headlineMedium = base.headlineMedium.bricolage(),
        headlineSmall = base.headlineSmall.bricolage(),
        titleLarge = base.titleLarge.bricolage(),
        titleMedium = base.titleMedium.bricolage(),
        titleSmall = base.titleSmall.bricolage(),
        bodyLarge = base.bodyLarge.bricolage(),
        bodyMedium = base.bodyMedium.bricolage(),
        bodySmall = base.bodySmall.bricolage(),
        labelLarge = base.labelLarge.bricolage(),
        labelMedium = base.labelMedium.bricolage(),
        labelSmall = base.labelSmall.bricolage(),
    )
}

/**
 * Follows the phone's light or dark setting, with a high contrast version of each. It deliberately ignores wallpaper-based dynamic color,
 * so FourSite always looks like itself (NFR-7).
 */
@Composable
fun FourSiteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = Palette.of(darkTheme, highContrast)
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
        MaterialTheme(colorScheme = scheme, typography = FourSiteTypography, content = content)
    }
}
