package foursite.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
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

/**
 * The end cell of the straight line nearest to a drag from [from] to [to], kept inside a grid of
 * [size] by [size]. A drag rarely runs exactly along a line, so the app snaps it to the closest of the
 * eight directions before it highlights or checks anything.
 */
fun snapToLine(from: Cell, to: Cell, size: Int): Cell {
    val dRow = to.row - from.row
    val dCol = to.col - from.col
    if (dRow == 0 && dCol == 0) return from
    val octant = Math.round(atan2(dRow.toDouble(), dCol.toDouble()) / (PI / 4)).toInt()
    val direction = when (Math.floorMod(octant, 8)) {
        0 -> Direction.EAST
        1 -> Direction.SOUTHEAST
        2 -> Direction.SOUTH
        3 -> Direction.SOUTHWEST
        4 -> Direction.WEST
        5 -> Direction.NORTHWEST
        6 -> Direction.NORTH
        else -> Direction.NORTHEAST
    }
    var length = when {
        direction.dRow == 0 -> abs(dCol)
        direction.dCol == 0 -> abs(dRow)
        else -> Math.round((abs(dRow) + abs(dCol)) / 2.0).toInt()
    }
    fun end(steps: Int) = Cell(from.row + direction.dRow * steps, from.col + direction.dCol * steps)
    while (length > 0 && !(end(length).row in 0 until size && end(length).col in 0 until size)) length--
    return end(length)
}
