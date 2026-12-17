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
 * is never the only way to tell groups apart (NFR-6). The dark palette keeps the week 2 colors until
 * a warm dark theme is designed.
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

        /** High contrast for dark mode: white ink on black, with the same rules as [LightHighContrast]. */
        val DarkHighContrast = Palette(
            background = 0xFF000000,
            surface = 0xFF14100D,
            cellFill = 0xFF1E1814,
            ink = 0xFFFFFFFF,
            muted = 0xFFEADFD6,
            accent = 0xFFFFC2A3,
            onAccent = 0xFF2A0D02,
            chip = 0xFFFFFFFF,
            onChip = 0xFF000000,
            selected = 0xFF5A2A12,
            paperDots = 0x00000000,
            circles = listOf(0xFF000000, 0xFF000000, 0xFF000000),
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

        val Dark = Palette(
            background = 0xFF16120F,
            surface = 0xFF221C18,
            cellFill = 0xFF3A2E27,
            ink = 0xFFF2EBE4,
            muted = 0xFFC2B6AC,
            accent = 0xFFFFB08A,
            onAccent = 0xFF4A1A06,
            chip = 0xFFF2EBE4,
            onChip = 0xFF16120F,
            selected = 0xFF7A3F22,
            paperDots = 0x14FFFFFF,
            circles = listOf(0xFF2A1F1A, 0xFF2E1E1C, 0xFF2C2418),
            loops = listOf(0xFFFF8FB8, 0xFFFFA06B, 0xFFE8C25A, 0xFFFF8A80, 0xFFD9A0E8),
            groupCards = listOf(0xFF4A3812, 0xFF4F2A14, 0xFF4F2420, 0xFF1C4232),
            groupEdges = listOf(0xFFE8C25A, 0xFFFFA06B, 0xFFFF8A80, 0xFF7FD1A8),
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
