package foursite.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GameStateTest {
    private val puzzle = TestPuzzles.built

    private fun GameState.find(word: String): GameState {
        val cells = puzzle.placements.first { it.word == word }.cells
        return select(cells.first(), cells.last()).state
    }

    private fun allFound(): GameState = puzzle.placements.fold(GameState(puzzle)) { state, p -> state.find(p.word) }

    @Test
    fun `starts in the find phase with a full score`() {
        val state = GameState(puzzle)
        assertEquals(Phase.FIND, state.phase)
        assertEquals(100, state.score)
    }

    @Test
    fun `selecting a hidden word finds it`() {
        val p = puzzle.placements.first()
        val outcome = GameState(puzzle).select(p.cells.first(), p.cells.last())
        assertEquals(SelectionResult.Found(p.word), outcome.result)
        assertEquals(listOf(p.word), outcome.state.found)
    }

    @Test
    fun `selecting a word backward finds it`() {
        val p = puzzle.placements.first()
        assertEquals(SelectionResult.Found(p.word), GameState(puzzle).select(p.cells.last(), p.cells.first()).result)
    }

    @Test
    fun `selecting a found word again changes nothing`() {
        val p = puzzle.placements.first()
        val once = GameState(puzzle).find(p.word)
        val twice = once.select(p.cells.first(), p.cells.last())
        assertEquals(SelectionResult.AlreadyFound, twice.result)
        assertEquals(once, twice.state)
    }

    @Test
    fun `a selection off a straight line is rejected`() {
        assertEquals(SelectionResult.NotALine, GameState(puzzle).select(Cell(0, 0), Cell(1, 2)).result)
    }

    @Test
    fun `sorting can't start until every word is found`() {
        val result = GameState(puzzle).submitGroup(puzzle.groups.first().words.toSet()).result
        assertEquals(GroupResult.NotInSortPhase, result)
    }

    @Test
    fun `finding all 16 words moves to the sort phase`() {
        assertEquals(Phase.SORT, allFound().phase)
    }

    @Test
    fun `a correct group locks in`() {
        val group = puzzle.groups.first()
        val outcome = allFound().submitGroup(group.words.toSet())
        assertEquals(GroupResult.Correct(group), outcome.result)
        assertEquals(12, outcome.state.unsorted.size)
    }

    @Test
    fun `a wrong group costs 10 points, once`() {
        val wrong = puzzle.groups.take(2).flatMap { it.words.take(2) }.toSet()
        val first = allFound().submitGroup(wrong)
        assertEquals(GroupResult.Wrong, first.result)
        assertEquals(90, first.state.score)
        val again = first.state.submitGroup(wrong)
        assertEquals(GroupResult.AlreadyTried, again.result)
        assertEquals(90, again.state.score)
    }

    @Test
    fun `a group must have four unsorted words`() {
        assertIs<GroupResult.Invalid>(allFound().submitGroup(setOf("PIANO", "MAP")).result)
    }

    @Test
    fun `solving all four groups finishes the puzzle`() {
        val finished = puzzle.groups.fold(allFound()) { state, group -> state.submitGroup(group.words.toSet()).state }
        assertEquals(Phase.FINISHED, finished.phase)
        assertEquals(100, finished.score)
    }

    @Test
    fun `there are no hints in the find phase, and asking costs nothing`() {
        val outcome = GameState(puzzle).hint()
        assertEquals(Hint.NoneLeft, outcome.result)
        assertEquals(100, outcome.state.score)
    }

    @Test
    fun `a sort hint costs 5 points`() {
        assertEquals(95, allFound().hint().state.score)
    }

    @Test
    fun `a sort hint reveals a word from the first unsolved group, in the order the author wrote them`() {
        val outcome = allFound().hint()
        val first = puzzle.groups.first()
        assertEquals(Hint.GroupWord(first.words.first(), first.category), outcome.result)
    }

    @Test
    fun `the score never drops below zero`() {
        val words = puzzle.groups.flatMap { it.words }
        val wrongGroups = (0 until 12).map { i -> setOf(words[i], words[i + 1], words[i + 2], words[(i + 7) % 16]) }
        val state = wrongGroups.fold(allFound()) { s, g -> s.submitGroup(g).state }
        assertEquals(0, state.score)
    }
}
