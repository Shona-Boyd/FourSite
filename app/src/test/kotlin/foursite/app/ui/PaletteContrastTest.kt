package foursite.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WP-10 and NFR-5: every text color meets WCAG 2.2 AA (4.5 to 1) in both themes, and every loop
 * color stands out from the grid (3 to 1, WCAG 1.4.11).
 */
class PaletteContrastTest {
    @Test
    fun lightThemeTextMeetsAA() = assertAA("light", Palette.Light)

    @Test
    fun darkThemeTextMeetsAA() = assertAA("dark", Palette.Dark)

    @Test
    fun lightThemeLoopsStandOut() = assertLoops("light", Palette.Light)

    @Test
    fun darkThemeLoopsStandOut() = assertLoops("dark", Palette.Dark)

    @Test
    fun contrastMatchesTheWcagFormula() {
        assertEquals(21.0, contrastRatio(0xFF000000, 0xFFFFFFFF), 0.01)
        assertEquals(1.0, contrastRatio(0xFF777777, 0xFF777777), 0.01)
    }

    private fun assertAA(theme: String, palette: Palette) {
        palette.textPairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$theme theme, $name is %.2f to 1".format(ratio), ratio >= 4.5)
        }
    }

    private fun assertLoops(theme: String, palette: Palette) {
        palette.loopPairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$theme theme, $name is %.2f to 1".format(ratio), ratio >= 3.0)
        }
    }
}

/** FR-19: high contrast text meets WCAG AAA (7 to 1), and its loops reach 4.5 to 1. */
class HighContrastPaletteTest {
    @Test
    fun lightHighContrastMeetsAAA() = assertStrong("light high contrast", Palette.LightHighContrast)

    @Test
    fun darkHighContrastMeetsAAA() = assertStrong("dark high contrast", Palette.DarkHighContrast)

    private fun assertStrong(theme: String, palette: Palette) {
        palette.textPairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$theme, $name is %.2f to 1".format(ratio), ratio >= 7.0)
        }
        palette.loopPairs.forEach { (name, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$theme, $name is %.2f to 1".format(ratio), ratio >= 4.5)
        }
    }
}
