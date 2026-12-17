package foursite.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** WP-13: the share text shows the result as icons and never gives away the puzzle. */
class ShareTextTest {
    @Test
    fun showsTitleScoreTimeMistakesAndHints() {
        val text = ShareText.build(title = "Under lock and key", score = 85, seconds = 252, mistakes = 1, hints = 0)
        assertEquals("FourSite · Under lock and key\n⭐ 85   ⏱️ 4:12   ❌ 1   💡 0", text)
    }

    @Test
    fun leavesTheTimeOutWhenTheTimerIsHidden() {
        val text = ShareText.build(title = "Under lock and key", score = 85, seconds = null, mistakes = 1, hints = 0)
        assertEquals("FourSite · Under lock and key\n⭐ 85   ❌ 1   💡 0", text)
    }

    @Test
    fun neverIncludesWordsOrCategories() {
        val text = ShareText.build(title = "Under lock and key", score = 70, seconds = 61, mistakes = 3, hints = 0)
        listOf("PIANO", "SPONGE", "keys", "cake").forEach { assertFalse(it, text.contains(it, ignoreCase = true)) }
    }

    @Test
    fun formatsTheClock() {
        assertEquals("0:05", ShareText.clock(5))
        assertEquals("4:12", ShareText.clock(252))
        assertEquals("1:02:09", ShareText.clock(3729))
        assertEquals("0:00", ShareText.clock(-3))
    }
}
