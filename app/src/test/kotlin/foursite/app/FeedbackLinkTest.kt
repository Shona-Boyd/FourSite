package foursite.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** FR-18: the feedback link fills in the puzzle and the app version, and stays off while blank. */
class FeedbackLinkTest {
    @Test
    fun fillsInThePuzzleAndVersion() {
        val template = "https://docs.google.com/forms/d/e/abc/viewform?usp=pp_url&entry.1=PUZZLE_ID&entry.2=APP_VERSION"
        assertEquals(
            "https://docs.google.com/forms/d/e/abc/viewform?usp=pp_url&entry.1=pack1-017&entry.2=0.4.0%20beta",
            FeedbackLink.build(template, puzzleId = "pack1-017", version = "0.4.0 beta"),
        )
    }

    @Test
    fun noLinkWhileTheFormAddressIsBlank() {
        assertNull(FeedbackLink.build("", "pack1-001", "0.3.0"))
        assertNull(FeedbackLink.build("   ", "pack1-001", "0.3.0"))
    }

    @Test
    fun escapesCharactersThatWouldBreakTheLink() {
        val link = FeedbackLink.build("https://x.test/?p=PUZZLE_ID", puzzleId = "a&b=c", version = "1")
        assertEquals("https://x.test/?p=a%26b%3Dc", link)
    }
}
