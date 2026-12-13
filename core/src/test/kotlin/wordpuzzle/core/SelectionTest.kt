package wordpuzzle.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SelectionTest {
    @Test
    fun `cells between two points on a row`() {
        assertEquals(listOf(Cell(1, 1), Cell(1, 2), Cell(1, 3)), cellsBetween(Cell(1, 1), Cell(1, 3)))
    }

    @Test
    fun `cells between two points on a diagonal, selected backward`() {
        assertEquals(listOf(Cell(3, 3), Cell(2, 2), Cell(1, 1)), cellsBetween(Cell(3, 3), Cell(1, 1)))
    }

    @Test
    fun `a single cell is a line of one`() {
        assertEquals(listOf(Cell(2, 2)), cellsBetween(Cell(2, 2), Cell(2, 2)))
    }

    @Test
    fun `points off a straight line give no cells`() {
        assertNull(cellsBetween(Cell(0, 0), Cell(1, 2)))
    }

    @Test
    fun `a selection matches its word forward and backward`() {
        val puzzle = TestPuzzles.built
        val placement = puzzle.placements.first()
        assertEquals(placement, puzzle.placementAt(placement.cells))
        assertEquals(placement, puzzle.placementAt(placement.cells.reversed()))
    }

    @Test
    fun `a partial word doesn't match`() {
        val puzzle = TestPuzzles.built
        val placement = puzzle.placements.first()
        assertNull(puzzle.placementAt(placement.cells.dropLast(1)))
    }
}
