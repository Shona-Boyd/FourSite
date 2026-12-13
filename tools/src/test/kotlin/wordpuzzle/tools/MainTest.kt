package wordpuzzle.tools

import wordpuzzle.core.GridBuilder
import wordpuzzle.core.PuzzleJson
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MainTest {
    private val sample = File("../content/puzzles/authored/sample-001.json")

    @Test
    fun `the sample puzzle builds and renders every word`() {
        val authored = PuzzleJson.readAuthored(sample.readText())
        val built = GridBuilder().build(authored, stableSeed(authored))
        val text = render(built)
        authored.words.forEach { assertTrue(it in text, "$it missing from output") }
    }

    @Test
    fun `a puzzle's seed is stable`() {
        val authored = PuzzleJson.readAuthored(sample.readText())
        assertEquals(stableSeed(authored), stableSeed(authored.copy()))
    }

    @Test
    fun `a built file reads back unchanged`() {
        val authored = PuzzleJson.readAuthored(sample.readText())
        val built = GridBuilder().build(authored, 1)
        assertEquals(built, PuzzleJson.readBuilt(PuzzleJson.write(built)))
    }
}
