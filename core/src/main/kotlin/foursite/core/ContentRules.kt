package foursite.core

/** A broken content rule. [rule] matches an ID in the PRD, such as CR-1. */
data class Violation(val rule: String, val message: String) {
    override fun toString() = "$rule: $message"
}

/** The content rules from the PRD that code can check. Each check reports every problem it finds. */
object ContentRules {
    const val GROUP_COUNT = 4
    const val WORDS_PER_GROUP = 4
    val WORD_LENGTH = 3..9
    val TIERS = 1..4

    fun check(puzzle: AuthoredPuzzle): List<Violation> = buildList {
        if (puzzle.id.isBlank()) add(Violation("FORMAT", "The puzzle needs an id."))
        if (puzzle.title.isBlank()) add(Violation("FORMAT", "The puzzle needs a title."))

        // CR-1: four groups of four unique words.
        if (puzzle.groups.size != GROUP_COUNT) {
            add(Violation("CR-1", "Expected $GROUP_COUNT groups but found ${puzzle.groups.size}."))
        }
        puzzle.groups.forEachIndexed { i, group ->
            if (group.words.size != WORDS_PER_GROUP) {
                add(Violation("CR-1", "Group ${i + 1} (\"${group.category}\") has ${group.words.size} words, not $WORDS_PER_GROUP."))
            }
            if (group.category.isBlank()) add(Violation("FORMAT", "Group ${i + 1} needs a category."))
        }
        val words = puzzle.words.map { it.uppercase() }
        words.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach {
            add(Violation("CR-1", "$it appears more than once."))
        }

        // CR-2: 3 to 9 letters, A to Z only.
        words.distinct().forEach { word ->
            if (word.length !in WORD_LENGTH) {
                add(Violation("CR-2", "$word has ${word.length} letters; words need ${WORD_LENGTH.first} to ${WORD_LENGTH.last}."))
            }
            if (!word.all { it in 'A'..'Z' }) add(Violation("CR-2", "$word has a character other than A to Z."))
        }

        // CR-3: no word contains another word from the same puzzle.
        val unique = words.distinct()
        for (outer in unique) for (inner in unique) {
            if (outer != inner && (outer.contains(inner) || outer.contains(inner.reversed()))) {
                add(Violation("CR-3", "$outer contains $inner, so $inner would appear twice in the grid."))
            }
        }

        // CR-7: one group in each tier.
        val tiers = puzzle.groups.map { it.tier }
        if (tiers.sorted() != TIERS.toList()) {
            add(Violation("CR-7", "Groups need one each of tiers 1 to 4; found ${tiers.sorted()}."))
        }
    }

    /** Checks a built puzzle: its groups, that every word sits in the grid exactly once (CR-4), and spacing (CR-9). */
    fun check(puzzle: BuiltPuzzle): List<Violation> = buildList {
        addAll(check(AuthoredPuzzle(puzzle.id, puzzle.title, puzzle.groups)))
        val grid = try {
            puzzle.grid
        } catch (e: IllegalArgumentException) {
            add(Violation("FORMAT", e.message ?: "The grid is malformed."))
            return@buildList
        }
        val placed = puzzle.placements.map { it.word.uppercase() }.toSet()
        val words = puzzle.groups.flatMap { it.words }.map { it.uppercase() }.toSet()
        (words - placed).forEach { add(Violation("CR-4", "$it has no placement.")) }
        (placed - words).forEach { add(Violation("FORMAT", "$it is placed but isn't in any group.")) }
        puzzle.placements.forEach { placement ->
            val cells = grid.line(placement.start, placement.direction, placement.word.length)
            if (cells == null || grid.read(cells) != placement.word.uppercase()) {
                add(Violation("CR-4", "${placement.word} isn't where its placement says."))
            }
        }
        words.forEach { word ->
            val count = grid.occurrencesOf(word).size
            if (count != 1) add(Violation("CR-4", "$word appears $count times in the grid; it must appear once."))
        }

        // CR-9: space between words. Report each pair once.
        puzzle.placements.forEachIndexed { i, first ->
            puzzle.placements.drop(i + 1).forEach { second ->
                val problem = Spacing.problems(first, listOf(second)).firstOrNull()
                    ?: Spacing.problems(second, listOf(first)).firstOrNull()?.let { "${second.word} $it" }
                if (problem != null) {
                    val text = if (problem.startsWith(second.word)) problem else "${first.word} $problem"
                    add(Violation("CR-9", "$text. Words need space between them."))
                }
            }
        }
    }
}
