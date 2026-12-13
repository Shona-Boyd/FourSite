package foursite.core

import kotlin.test.Test
import kotlin.test.assertEquals

class SnapToLineTest {
    @Test
    fun `a drag that is already on a line stays put`() {
        assertEquals(Cell(2, 7), snapToLine(Cell(2, 2), Cell(2, 7), size = 10))
        assertEquals(Cell(6, 6), snapToLine(Cell(2, 2), Cell(6, 6), size = 10))
    }

    @Test
    fun `a slightly crooked drag across snaps to the row`() {
        assertEquals(Cell(4, 8), snapToLine(Cell(4, 1), Cell(5, 8), size = 10))
    }

    @Test
    fun `a slightly crooked diagonal drag snaps to the diagonal`() {
        assertEquals(Cell(5, 5), snapToLine(Cell(1, 1), Cell(6, 4), size = 10))
    }

    @Test
    fun `a drag up and left snaps to the diagonal going that way`() {
        assertEquals(Cell(4, 4), snapToLine(Cell(8, 8), Cell(3, 5), size = 10))
    }

    @Test
    fun `a snapped line never leaves the grid`() {
        assertEquals(Cell(9, 3), snapToLine(Cell(6, 0), Cell(9, 4), size = 10))
    }

    @Test
    fun `no movement selects the starting cell`() {
        assertEquals(Cell(3, 3), snapToLine(Cell(3, 3), Cell(3, 3), size = 10))
    }
}
