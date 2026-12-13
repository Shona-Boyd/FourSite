package foursite.core

/**
 * CR-9: words get space between them.
 *
 * Two words never share a square while running along the same line, and the square just before
 * a word and the square just after it, along its own line, belong to no other word. Words may
 * still cross at an angle where they share a letter.
 */
object Spacing {
    /** Which line a direction runs along. A word and its reverse run along the same line. */
    fun axis(direction: Direction): Int = when (direction) {
        Direction.EAST, Direction.WEST -> 0
        Direction.SOUTH, Direction.NORTH -> 1
        Direction.SOUTHEAST, Direction.NORTHWEST -> 2
        Direction.SOUTHWEST, Direction.NORTHEAST -> 3
    }

    /** True when [candidate] and every one of [others] keep their space from each other, both ways. */
    fun fits(candidate: Placement, others: List<Placement>): Boolean =
        problems(candidate, others).isEmpty() && others.none { problems(it, listOf(candidate)).isNotEmpty() }

    /** Each word in [others] that [candidate] overlaps on its line, or that sits just past one of [candidate]'s ends. */
    fun problems(candidate: Placement, others: List<Placement>): List<String> {
        val cells = candidate.cells
        val ends = setOf(cells.first() + opposite(candidate.direction), cells.last() + candidate.direction)
        val axis = axis(candidate.direction)
        return others.filter { it !== candidate && it.word != candidate.word }.mapNotNull { other ->
            val otherCells = other.cells.toSet()
            when {
                axis(other.direction) == axis && cells.any { it in otherCells } -> "overlaps ${other.word} on the same line"
                ends.any { it in otherCells } -> "touches ${other.word} at one end"
                else -> null
            }
        }
    }

    private fun opposite(direction: Direction): Direction =
        Direction.entries.first { it.dRow == -direction.dRow && it.dCol == -direction.dCol }
}
