package wordpuzzle.core

import kotlinx.serialization.Serializable

/** A position in the grid. Row 0 is the top row and column 0 is the left column. */
@Serializable
data class Cell(val row: Int, val col: Int) {
    operator fun plus(direction: Direction) = Cell(row + direction.dRow, col + direction.dCol)
}

/** The eight directions a word can run in. */
enum class Direction(val dRow: Int, val dCol: Int) {
    EAST(0, 1),
    WEST(0, -1),
    SOUTH(1, 0),
    NORTH(-1, 0),
    SOUTHEAST(1, 1),
    NORTHWEST(-1, -1),
    SOUTHWEST(1, -1),
    NORTHEAST(-1, 1),
}

/** A square grid of uppercase letters A to Z. */
data class Grid(val rows: List<String>) {
    val size: Int = rows.size

    init {
        require(size > 0) { "A grid needs at least one row." }
        require(rows.all { it.length == size }) { "A grid must be square: $size rows of $size letters." }
        require(rows.all { row -> row.all { it in 'A'..'Z' } }) { "A grid holds only the letters A to Z." }
    }

    operator fun contains(cell: Cell) = cell.row in 0 until size && cell.col in 0 until size

    operator fun get(cell: Cell): Char = rows[cell.row][cell.col]

    /** The cells of a line of [length] letters from [start], or null if any of it falls outside the grid. */
    fun line(start: Cell, direction: Direction, length: Int): List<Cell>? {
        val cells = generateSequence(start) { it + direction }.take(length).toList()
        return if (cells.all { it in this }) cells else null
    }

    fun read(cells: List<Cell>): String = cells.joinToString("") { this[it].toString() }

    /**
     * Every distinct set of cells that spells [word] in any direction.
     * A palindrome read forward and backward over the same cells counts once.
     */
    fun occurrencesOf(word: String): List<List<Cell>> {
        val target = word.uppercase()
        val seen = mutableSetOf<Set<Cell>>()
        val found = mutableListOf<List<Cell>>()
        for (row in 0 until size) for (col in 0 until size) {
            val start = Cell(row, col)
            if (this[start] != target.first()) continue
            for (direction in Direction.entries) {
                val cells = line(start, direction, target.length) ?: continue
                if (read(cells) == target && seen.add(cells.toSet())) found += cells
            }
        }
        return found
    }
}
