package wordpuzzle.core

import kotlin.math.abs
import kotlin.math.sign

/**
 * The cells on a straight line from [from] to [to], both included:
 * across, down, or at 45 degrees. Returns null when the two cells aren't on such a line.
 */
fun cellsBetween(from: Cell, to: Cell): List<Cell>? {
    val dRow = to.row - from.row
    val dCol = to.col - from.col
    if (dRow != 0 && dCol != 0 && abs(dRow) != abs(dCol)) return null
    val steps = maxOf(abs(dRow), abs(dCol))
    return List(steps + 1) { i -> Cell(from.row + i * dRow.sign, from.col + i * dCol.sign) }
}

/** The placement whose cells match [cells], read in either direction, or null. */
fun BuiltPuzzle.placementAt(cells: List<Cell>): Placement? =
    placements.firstOrNull { it.cells == cells || it.cells == cells.asReversed() }
