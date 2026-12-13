package wordpuzzle.core

import kotlinx.serialization.Serializable

/** One category of four words. Tier 1 is the most direct link and tier 4 is built on wordplay. */
@Serializable
data class Group(
    val category: String,
    val tier: Int,
    val words: List<String>,
)

/** A puzzle as the author writes it: words and categories, no grid. */
@Serializable
data class AuthoredPuzzle(
    val id: String,
    val title: String,
    val groups: List<Group>,
) {
    val words: List<String> get() = groups.flatMap { it.words }
}

/** Where one word sits in the grid. */
@Serializable
data class Placement(
    val word: String,
    val start: Cell,
    val direction: Direction,
) {
    val cells: List<Cell>
        get() = List(word.length) { i -> Cell(start.row + i * direction.dRow, start.col + i * direction.dCol) }
}

/** A puzzle ready to play: the authored groups plus a grid and where each word is. */
@Serializable
data class BuiltPuzzle(
    val id: String,
    val title: String,
    val groups: List<Group>,
    val rows: List<String>,
    val placements: List<Placement>,
    val seed: Long,
) {
    val grid: Grid get() = Grid(rows)

    fun groupOf(word: String): Group? = groups.firstOrNull { word in it.words }
}
