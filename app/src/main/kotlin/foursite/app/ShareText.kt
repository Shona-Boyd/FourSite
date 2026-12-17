package foursite.app

/**
 * The spoiler-free text a player shares when they finish (FR-9). It names the puzzle and shows the
 * score, time, mistakes, and hints as icons, leaving the time out when the player hides the timer (FR-19),, never the words, the categories, or a grid of colors.
 */
object ShareText {
    fun build(title: String, score: Int, seconds: Long?, mistakes: Int, hints: Int): String {
        val time = if (seconds == null) "" else "⏱️ ${clock(seconds)}   "
        return "FourSite · $title\n" +
            "⭐ $score   $time❌ $mistakes   💡 $hints"
    }

    /** Minutes and seconds, like 4:07, or hours too past an hour, like 1:02:09. */
    fun clock(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }
}
