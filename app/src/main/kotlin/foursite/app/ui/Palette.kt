package foursite.app.ui

/**
 * FourSite's own colors, as ARGB values. They live in plain Kotlin, apart from Compose, so a fast
 * unit test can check every text color against WCAG 2.2 AA contrast (NFR-5).
 *
 * The palette is warm paper and terracotta. It has no four-color group scheme (NFR-7), and found
 * words are also marked by an outline and bold letters, so color is never the only signal (NFR-6).
 */
data class Palette(
    val background: Long,
    val surface: Long,
    val cellFill: Long,
    val ink: Long,
    val muted: Long,
    val accent: Long,
    val onAccent: Long,
    val found: Long,
    val selected: Long,
) {
    /** Every text color paired with each background it's drawn on. */
    val textPairs: Map<String, Pair<Long, Long>>
        get() = mapOf(
            "ink on background" to (ink to background),
            "ink on surface" to (ink to surface),
            "ink on grid" to (ink to cellFill),
            "ink on found word" to (ink to found),
            "ink on selection" to (ink to selected),
            "muted on background" to (muted to background),
            "muted on surface" to (muted to surface),
            "accent on background" to (accent to background),
            "text on accent" to (onAccent to accent),
        )

    companion object {
        val Light = Palette(
            background = 0xFFFBF7F1,
            surface = 0xFFFFFFFF,
            cellFill = 0xFFF3E7DC,
            ink = 0xFF1F1A17,
            muted = 0xFF5E544D,
            accent = 0xFF9C3D1B,
            onAccent = 0xFFFFFFFF,
            found = 0xFFF1D9C4,
            selected = 0xFFEDBFA4,
        )

        val Dark = Palette(
            background = 0xFF16120F,
            surface = 0xFF221C18,
            cellFill = 0xFF3A2E27,
            ink = 0xFFF2EBE4,
            muted = 0xFFC2B6AC,
            accent = 0xFFFFB08A,
            onAccent = 0xFF4A1A06,
            found = 0xFF5A3420,
            selected = 0xFF7A3F22,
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
