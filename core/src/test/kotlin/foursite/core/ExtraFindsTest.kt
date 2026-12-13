package foursite.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ExtraFindsTest {
    private val puzzle = TestPuzzles.built
    private val grid = puzzle.grid

    private fun GameState.find(word: String): GameState {
        val cells = puzzle.placements.first { it.word == word }.cells
        return select(cells.first(), cells.last()).state
    }

    /** A run of four cells across a row that isn't inside any hidden word, and its letters. */
    private val run: Pair<List<Cell>, String> = run {
        val rows = puzzle.rows.size
        val cols = puzzle.rows.first().length
        (0 until rows).asSequence().flatMap { r ->
            (0..cols - 4).asSequence().map { c -> List(4) { Cell(r, c + it) } }
        }.first { cells ->
            puzzle.placements.none { it.cells.containsAll(cells) } &&
                puzzle.placements.none { it.word == cells.map { c -> grid[c] }.joinToString("") }
        }.let { it to it.map { c -> grid[c] }.joinToString("") }
    }
    private val cells = run.first
    private val word = run.second
    private val dictionary = Dictionary(listOf(word))

    private fun GameState.selectRun() = select(cells.first(), cells.last(), dictionary)

    @Test
    fun `a real word that isn't hidden is an extra find`() {
        val outcome = GameState(puzzle).selectRun()
        assertEquals(SelectionResult.ExtraFind(word, 0), outcome.result)
        assertEquals(listOf(word), outcome.state.extraFinds)
    }

    @Test
    fun `an extra word reads backward too`() {
        val outcome = GameState(puzzle).select(cells.last(), cells.first(), dictionary)
        assertEquals(SelectionResult.ExtraFind(word, 0), outcome.result)
    }

    @Test
    fun `finding the same extra word twice changes nothing`() {
        val once = GameState(puzzle).selectRun().state
        val twice = once.selectRun()
        assertEquals(SelectionResult.ExtraAlreadyFound(word), twice.result)
        assertEquals(once, twice.state)
    }

    @Test
    fun `with no dictionary the same selection is not a match`() {
        assertEquals(SelectionResult.NoMatch, GameState(puzzle).select(cells.first(), cells.last()).result)
    }

    @Test
    fun `short words don't count`() {
        val three = cells.take(3)
        val shortDictionary = Dictionary(listOf(three.map { grid[it] }.joinToString("")))
        assertEquals(0, shortDictionary.size)
        assertEquals(SelectionResult.NoMatch, GameState(puzzle).select(three.first(), three.last(), shortDictionary).result)
    }

    @Test
    fun `a word inside a hidden word doesn't count`() {
        val long = puzzle.placements.first { it.word.length >= 5 }
        val inside = long.cells.take(4)
        val insideDictionary = Dictionary(listOf(inside.map { grid[it] }.joinToString("")))
        assertEquals(SelectionResult.NoMatch, GameState(puzzle).select(inside.first(), inside.last(), insideDictionary).result)
    }

    @Test
    fun `extra finds win back points only up to what was lost`() {
        val hinted = GameState(puzzle, hintsUsed = 1)
        assertEquals(95, hinted.score)
        val outcome = hinted.selectRun()
        assertEquals(SelectionResult.ExtraFind(word, 2), outcome.result)
        assertEquals(97, outcome.state.score)
    }

    @Test
    fun `points back never push the score past 100`() {
        val state = GameState(puzzle, extraFinds = listOf("ONE", "TWO", "SIX"), hintsUsed = 0)
        assertEquals(100, state.score)
        val capped = GameState(puzzle, extraFinds = List(20) { "W$it" }, hintsUsed = 1)
        assertEquals(100, capped.score)
    }

    @Test
    fun `the word list costs 1 point per word still hidden`() {
        val first = puzzle.placements[0].word
        val second = puzzle.placements[1].word
        val state = GameState(puzzle).find(first).find(second)
        assertEquals(puzzle.placements.size - 2, state.wordListPrice)
        val open = state.openWordList()
        assertTrue(open.wordListOpen)
        assertEquals(100 - (puzzle.placements.size - 2), open.score)
        assertEquals(0, open.wordListPrice)
    }

    @Test
    fun `the word list is paid for once`() {
        val open = GameState(puzzle).openWordList()
        assertEquals(open, open.openWordList())
        assertEquals(100 - puzzle.placements.size, open.find(puzzle.placements[0].word).score)
    }

    @Test
    fun `the word list can't be opened once every word is found`() {
        val all = puzzle.placements.fold(GameState(puzzle)) { s, p -> s.find(p.word) }
        assertFalse(all.openWordList().wordListOpen)
    }

    @Test
    fun `extra finds can win back the word list cost`() {
        val open = GameState(puzzle).openWordList()
        val outcome = open.selectRun()
        assertIs<SelectionResult.ExtraFind>(outcome.result)
        assertEquals(open.score + 2, outcome.state.score)
    }

    @Test
    fun `the dictionary reads one word per line`() {
        val dictionary = Dictionary.parse("bread\n\nCAT\n  toast  \n")
        assertTrue("BREAD" in dictionary)
        assertTrue("toast" in dictionary)
        assertFalse("CAT" in dictionary)
        assertEquals(2, dictionary.size)
    }
}
