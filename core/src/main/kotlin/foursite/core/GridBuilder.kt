package foursite.core

import kotlin.random.Random

class BuildFailure(message: String) : Exception(message)

/**
 * Places an authored puzzle's words in a square grid and fills the rest.
 *
 * The same puzzle and seed always give the same grid. Words may cross at an angle where they share
 * a letter, but never overlap or touch end to end along the same line (see [Spacing]).
 * Filler letters are drawn from the puzzle's own letters, so the filler looks like the answers
 * and doesn't give words away.
 */
class GridBuilder(
    private val gridSize: Int = DEFAULT_SIZE,
    private val maxAttempts: Int = 200,
) {
    fun build(puzzle: AuthoredPuzzle, seed: Long): BuiltPuzzle {
        val problems = ContentRules.check(puzzle)
        if (problems.isNotEmpty()) {
            throw BuildFailure("Fix these before building:\n" + problems.joinToString("\n") { "  $it" })
        }
        val random = Random(seed)
        val groups = puzzle.groups.map { group -> group.copy(words = group.words.map { it.uppercase() }) }
        val words = puzzle.words.map { it.uppercase() }.sortedByDescending { it.length }
        val fillerPool = words.joinToString("")

        repeat(maxAttempts) {
            val built = tryOnce(words, fillerPool, random) ?: return@repeat
            val (rows, placements) = built
            val candidate = BuiltPuzzle(puzzle.id, puzzle.title, groups, rows, placements, seed)
            if (ContentRules.check(candidate).isEmpty()) return candidate
        }
        throw BuildFailure("No valid ${gridSize}x$gridSize grid found in $maxAttempts attempts. Try another seed or shorter words.")
    }

    private fun tryOnce(words: List<String>, fillerPool: String, random: Random): Pair<List<String>, List<Placement>>? {
        val letters = Array(gridSize) { CharArray(gridSize) }
        val placements = mutableListOf<Placement>()
        for (word in words) {
            val options = buildList {
                for (row in 0 until gridSize) for (col in 0 until gridSize) for (direction in Direction.entries) {
                    val placement = Placement(word, Cell(row, col), direction)
                    if (fits(letters, word, placement.start, direction) && Spacing.fits(placement, placements)) add(placement)
                }
            }
            if (options.isEmpty()) return null
            val choice = options.random(random)
            choice.cells.forEachIndexed { i, cell -> letters[cell.row][cell.col] = word[i] }
            placements += choice
        }
        val filler = buildList {
            for (row in 0 until gridSize) for (col in 0 until gridSize) if (letters[row][col] == EMPTY) add(Cell(row, col))
        }.toSet()
        filler.forEach { letters[it.row][it.col] = fillerPool[random.nextInt(fillerPool.length)] }
        return if (repairFiller(letters, placements, filler, fillerPool, random)) letters.map { String(it) } to placements else null
    }

    /**
     * Random filler often spells a short answer word by accident. Rather than start over,
     * re-roll one filler cell inside each accidental copy until none are left.
     * Returns false if an accidental copy uses no filler cells, since only a new layout can fix that.
     */
    private fun repairFiller(
        letters: Array<CharArray>,
        placements: List<Placement>,
        filler: Set<Cell>,
        fillerPool: String,
        random: Random,
    ): Boolean {
        repeat(MAX_REPAIRS) {
            val grid = Grid(letters.map { String(it) })
            val extra = placements.flatMap { placement ->
                grid.occurrencesOf(placement.word).filter { it.toSet() != placement.cells.toSet() }
            }
            if (extra.isEmpty()) return true
            for (cells in extra) {
                val fixable = cells.filter { it in filler }
                if (fixable.isEmpty()) return false
                val cell = fixable.random(random)
                letters[cell.row][cell.col] = fillerPool[random.nextInt(fillerPool.length)]
            }
        }
        return false
    }

    private fun fits(letters: Array<CharArray>, word: String, start: Cell, direction: Direction): Boolean {
        val endRow = start.row + (word.length - 1) * direction.dRow
        val endCol = start.col + (word.length - 1) * direction.dCol
        if (endRow !in 0 until gridSize || endCol !in 0 until gridSize) return false
        return word.indices.all { i ->
            val existing = letters[start.row + i * direction.dRow][start.col + i * direction.dCol]
            existing == EMPTY || existing == word[i]
        }
    }

    companion object {
        /** 12 by 12 leaves room for space between 16 words; 10 by 10 left them packed side by side. */
        const val DEFAULT_SIZE = 12
        private const val EMPTY = '\u0000'
        private const val MAX_REPAIRS = 200
    }
}
