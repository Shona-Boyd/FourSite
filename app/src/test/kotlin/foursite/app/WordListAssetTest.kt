package foursite.app

import foursite.core.Dictionary
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the bundled word list that earns points back (ADR 0010). */
class WordListAssetTest {
    private val lines = File("src/main/assets/dictionary/words.txt").readLines()

    @Test
    fun everyWordIsFourToTwelveCapitalLetters() {
        val bad = lines.filterNot { it.matches(Regex("[A-Z]{4,12}")) }
        assertTrue("Lines that don't fit: ${bad.take(5)}", bad.isEmpty())
    }

    @Test
    fun theListIsBigEnoughToBeUseful() {
        assertTrue(Dictionary.parse(lines.joinToString("\n")).size > 100_000)
    }
}
