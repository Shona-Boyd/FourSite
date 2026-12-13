package wordpuzzle.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GridTest {
    private val grid = Grid(listOf("CAT", "XOX", "TAC"))

    @Test
    fun `rejects a grid that isn't square`() {
        assertFailsWith<IllegalArgumentException> { Grid(listOf("AB", "C")) }
    }

    @Test
    fun `rejects characters other than A to Z`() {
        assertFailsWith<IllegalArgumentException> { Grid(listOf("ab", "CD")) }
    }

    @Test
    fun `reads a line in each direction`() {
        assertEquals("CAT", grid.read(grid.line(Cell(0, 0), Direction.EAST, 3)!!))
        assertEquals("TAC", grid.read(grid.line(Cell(0, 2), Direction.WEST, 3)!!))
        assertEquals("COC", grid.read(grid.line(Cell(0, 0), Direction.SOUTHEAST, 3)!!))
        assertEquals("TOT", grid.read(grid.line(Cell(2, 0), Direction.NORTHEAST, 3)!!))
    }

    @Test
    fun `a line that leaves the grid is null`() {
        assertNull(grid.line(Cell(0, 1), Direction.EAST, 3))
    }

    @Test
    fun `finds every occurrence of a word`() {
        // CAT across the top, and CAT read backward along the bottom.
        assertEquals(2, grid.occurrencesOf("CAT").size)
    }

    @Test
    fun `a palindrome over the same cells counts once`() {
        assertEquals(1, Grid(listOf("XYX", "QRS", "TUV")).occurrencesOf("XYX").size)
    }
}
