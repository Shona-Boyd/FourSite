package wordpuzzle.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class GridBuilderTest {
    @Test
    fun `a built puzzle passes every content rule`() {
        assertEquals(emptyList(), ContentRules.check(TestPuzzles.built))
    }

    @Test
    fun `every word appears exactly once`() {
        val grid = TestPuzzles.built.grid
        TestPuzzles.authored.words.forEach { assertEquals(1, grid.occurrencesOf(it).size, it) }
    }

    @Test
    fun `the same seed gives the same grid`() {
        val again = GridBuilder().build(TestPuzzles.authored, seed = 42)
        assertEquals(TestPuzzles.built, again)
    }

    @Test
    fun `a different seed gives a different grid`() {
        assertNotEquals(TestPuzzles.built.rows, GridBuilder().build(TestPuzzles.authored, seed = 7).rows)
    }

    @Test
    fun `filler uses only letters from the puzzle's words`() {
        val letters = TestPuzzles.authored.words.joinToString("").toSet()
        assertEquals(emptySet(), TestPuzzles.built.rows.joinToString("").toSet() - letters)
    }

    @Test
    fun `builds across many seeds`() {
        (1L..25L).forEach { seed -> assertEquals(emptyList(), ContentRules.check(GridBuilder().build(TestPuzzles.authored, seed))) }
    }

    @Test
    fun `refuses to build a puzzle that breaks a content rule`() {
        val bad = TestPuzzles.authored.copy(groups = TestPuzzles.authored.groups.dropLast(1))
        assertFailsWith<BuildFailure> { GridBuilder().build(bad, seed = 1) }
    }

    @Test
    fun `fails cleanly when the words can't fit`() {
        assertFailsWith<BuildFailure> { GridBuilder(gridSize = 5, maxAttempts = 20).build(TestPuzzles.authored, seed = 1) }
    }
}
