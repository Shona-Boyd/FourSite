package foursite.app.ui

/**
 * FourSite's own colors, as ARGB values. They live in plain Kotlin, apart from Compose, so a fast
 * unit test can check them against WCAG 2.2 AA contrast (NFR-5).
 *
 * The light palette is the "warmer" direction from docs/design/visual-direction.md: peach paper,
 * warm decorative circles, and one loop color per found word. Found words are also marked by a loop
 * shape and bold letters, so color is never the only signal (NFR-6).
 *
 * Solved groups take [groupCards] in the order the player solves them, not by difficulty, so a
 * color never gives away how hard a group was (NFR-7). Each card also names its category, so color
 * is never the only way to tell groups apart (NFR-6). The dark palette is the same warm look at
 * night: cocoa paper, cream ink, and the light theme's apricot, rose and honey turned down, never a
 * cold gray (FR-20).
 */
data class Palette(
    val background: Long,
    val surface: Long,
    val cellFill: Long,
    val ink: Long,
    val muted: Long,
    val accent: Long,
    val onAccent: Long,
    val chip: Long,
    val onChip: Long,
    val selected: Long,
    val paperDots: Long,
    val circles: List<Long>,
    val loops: List<Long>,
    /** The fill of a solved group's card, by the order it was solved. */
    val groupCards: List<Long>,
    /** The shadow and edge of a solved group's card, matching [groupCards]. */
    val groupEdges: List<Long>,
) {
    /** Every text color paired with each background it's drawn on. Text needs 4.5 to 1. */
    val textPairs: Map<String, Pair<Long, Long>>
        get() = mapOf(
            "ink on background" to (ink to background),
            "ink on surface" to (ink to surface),
            "ink on grid" to (ink to cellFill),
            "ink on selection" to (ink to selected),
            "muted on background" to (muted to background),
            "muted on surface" to (muted to surface),
            "muted on grid" to (muted to cellFill),
            "text on accent" to (onAccent to accent),
            "text on chip" to (onChip to chip),
        ) + circles.mapIndexed { i, circle -> "ink on circle ${i + 1}" to (ink to circle) } +
            circles.mapIndexed { i, circle -> "muted on circle ${i + 1}" to (muted to circle) } +
            groupCards.mapIndexed { i, card -> "ink on group card ${i + 1}" to (ink to card) }

    /** Each loop color against the grid it's drawn on. Graphics need 3 to 1 (WCAG 1.4.11). */
    val loopPairs: Map<String, Pair<Long, Long>>
        get() = loops.mapIndexed { i, loop -> "loop ${i + 1} on grid" to (loop to cellFill) }.toMap()

    /** The loop color for the word found in this position, counting from 0. */
    fun loopFor(foundIndex: Int): Long = loops[foundIndex % loops.size]

    companion object {
        val Light = Palette(
            background = 0xFFFFDCC2,
            surface = 0xFFFFFFFF,
            cellFill = 0xFFFFFFFF,
            ink = 0xFF2B1610,
            muted = 0xFF5E3D2E,
            accent = 0xFFC2410C,
            onAccent = 0xFFFFFFFF,
            chip = 0xFF2B1610,
            onChip = 0xFFFFFFFF,
            selected = 0xFFFFD9BF,
            paperDots = 0x295E3D2E,
            circles = listOf(0xFFFFB98A, 0xFFFF9F8F, 0xFFFFD27F),
            loops = listOf(0xFFC8326B, 0xFFC2410C, 0xFF9A6A00, 0xFF9C2F2F, 0xFF8E3B8E),
            groupCards = listOf(0xFFFFD27F, 0xFFFFB98A, 0xFFFF9F8F, 0xFFBFE3D0),
            groupEdges = listOf(0xFF9A6A00, 0xFFC2410C, 0xFF9C2F2F, 0xFF2F6B4F),
        )

        /**
         * High contrast (FR-19): near-black ink on pale paper, every text pair at 7 to 1 or more
         * (WCAG AAA), and no decorative circles or dots behind the text.
         */
        val LightHighContrast = Palette(
            background = 0xFFFFF3EA,
            surface = 0xFFFFFFFF,
            cellFill = 0xFFFFFFFF,
            ink = 0xFF140804,
            muted = 0xFF3D2216,
            accent = 0xFF8A2A06,
            onAccent = 0xFFFFFFFF,
            chip = 0xFF140804,
            onChip = 0xFFFFFFFF,
            selected = 0xFFFFD2B0,
            paperDots = 0x00000000,
            circles = listOf(0xFFFFF3EA, 0xFFFFF3EA, 0xFFFFF3EA),
            loops = listOf(0xFFA3164F, 0xFF8A2A06, 0xFF6B4A00, 0xFF7A1D1D, 0xFF6E2470),
            groupCards = listOf(0xFFFFE7A8, 0xFFFFD3B5, 0xFFFFCCC4, 0xFFD6F0E2),
            groupEdges = listOf(0xFF6B4A00, 0xFF8A2A06, 0xFF7A1D1D, 0xFF1F5139),
        )

        /**
         * High contrast for dark mode: warm white ink on a near-black cocoa, with the same rules as
         * [LightHighContrast].
         */
        val DarkHighContrast = Palette(
            background = 0xFF140A06,
            surface = 0xFF1E130D,
            cellFill = 0xFF241710,
            ink = 0xFFFFF7F0,
            muted = 0xFFF3E2D4,
            accent = 0xFFFFC4A3,
            onAccent = 0xFF2A0D02,
            chip = 0xFFFFF7F0,
            onChip = 0xFF140A06,
            selected = 0xFF5A2A12,
            paperDots = 0x00000000,
            circles = listOf(0xFF140A06, 0xFF140A06, 0xFF140A06),
            loops = listOf(0xFFFFB3D0, 0xFFFFBE96, 0xFFF5D98C, 0xFFFFB1A9, 0xFFE9C2F2),
            groupCards = listOf(0xFF3A2A06, 0xFF3D1E0C, 0xFF3D1A16, 0xFF0F3222),
            groupEdges = listOf(0xFFF5D98C, 0xFFFFBE96, 0xFFFFB1A9, 0xFF9FE3C2),
        )

        /** The palette for this theme and contrast choice. */
        fun of(dark: Boolean, highContrast: Boolean): Palette = when {
            dark && highContrast -> DarkHighContrast
            dark -> Dark
            highContrast -> LightHighContrast
            else -> Light
        }

        /** The warm dark theme (FR-20): a first draft for the owner's markup. */
        val Dark = Palette(
            background = 0xFF2B1A13,
            surface = 0xFF3A251B,
            cellFill = 0xFF402A1F,
            ink = 0xFFFFE9DA,
            muted = 0xFFE6C6B0,
            accent = 0xFFFF9B6A,
            onAccent = 0xFF3A1204,
            chip = 0xFFFFE9DA,
            onChip = 0xFF2B1A13,
            selected = 0xFF7A3A1C,
            paperDots = 0x1FFFD9BF,
            circles = listOf(0xFF5A3020, 0xFF5C2A2A, 0xFF54401C),
            loops = listOf(0xFFFF8FB8, 0xFFFFA06B, 0xFFF2C75C, 0xFFFF8A80, 0xFFDDA6EC),
            groupCards = listOf(0xFF5A4415, 0xFF603218, 0xFF5E2B26, 0xFF1F4A38),
            groupEdges = listOf(0xFFF2C75C, 0xFFFFA06B, 0xFFFF8A80, 0xFF7FD1A8),
        )
    }
}

/** The WCAG contrast ratio between two opaque ARGB colors, from 1 to 21. */
fun contrastRatio(foreground: Long, background: Long): Double {
    val a = relativeLuminance(foreground)
    val b = relativeLuminance(background)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}

private fun relativeLuminance(argb: Long): Double {
    fun channel(shift: Int): Double {
        val value = ((argb shr shift) and 0xFF) / 255.0
        return if (value <= 0.03928) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
}
