package foursite.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** FR-10 and FR-11: progress saves, restores, and opens the pack in order. */
class ProgressTest {
    private val puzzle = TestPuzzles.built

    private fun GameState.find(word: String): GameState {
        val cells = puzzle.placements.first { it.word == word }.cells
        return select(cells.first(), cells.last()).state
    }

    private fun midSort(): GameState {
        val all = puzzle.placements.fold(GameState(puzzle)) { state, p -> state.find(p.word) }
        val first = puzzle.groups.first()
        val wrong = all.unsorted.filter { it !in first.words }.take(3) + first.words.first()
        return all
            .submitGroup(wrong.toSet()).state
            .hint().state
            .submitGroup(puzzle.groups[1].words.toSet()).state
    }

    @Test
    fun `a saved game restores to the same game`() {
        val state = midSort()
        val saved = SavedGame.from(state, sortOrder = state.unsorted.reversed(), elapsedMillis = 61_000)
        val restored = saved.restore(puzzle)
        assertEquals(state, restored)
        assertEquals(state.score, restored?.score)
        assertEquals(61_000, saved.elapsedMillis)
    }

    @Test
    fun `progress survives a trip through JSON`() {
        val state = midSort()
        val progress = PackProgress()
            .withGame(puzzle.id, SavedGame.from(state, elapsedMillis = 5_000))
            .withFinish("other", 88)
        val back = PackProgress.fromJson(progress.toJson())
        assertEquals(progress, back)
        assertEquals(state, back.record(puzzle.id).game?.restore(puzzle))
    }

    @Test
    fun `a saved game that doesn't fit the puzzle starts fresh`() {
        assertNull(SavedGame(found = listOf("NOTAWORD")).restore(puzzle))
        assertNull(SavedGame(solved = listOf(9)).restore(puzzle))
        // A solved group needs all its words found first.
        assertNull(SavedGame(solved = listOf(0)).restore(puzzle))
    }

    @Test
    fun `unreadable progress starts the pack fresh`() {
        assertEquals(PackProgress(), PackProgress.fromJson("not json"))
        assertEquals(PackProgress(), PackProgress.fromJson(""))
    }

    @Test
    fun `puzzles open in order`() {
        val ids = listOf("a", "b", "c")
        val fresh = PackProgress()
        assertTrue(fresh.isOpen(ids, 0))
        assertFalse(fresh.isOpen(ids, 1))
        val afterFirst = fresh.withFinish("a", 90)
        assertTrue(afterFirst.isOpen(ids, 1))
        assertFalse(afterFirst.isOpen(ids, 2))
    }

    @Test
    fun `the best score is kept`() {
        val progress = PackProgress().withFinish("a", 70).withFinish("a", 95).withFinish("a", 80)
        assertEquals(95, progress.record("a").bestScore)
    }
}
