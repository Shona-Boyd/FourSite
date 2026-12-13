package foursite.core

enum class Phase { FIND, SORT, FINISHED }

/** What happened after a player's move, together with the state that follows it. */
data class Outcome<out R>(val state: GameState, val result: R)

sealed interface SelectionResult {
    data class Found(val word: String) : SelectionResult
    data object AlreadyFound : SelectionResult

    /**
     * A real word that isn't one of the hidden words (ADR 0010). [pointsBack] is what it added to
     * the score just now, which is 0 when there's nothing left to win back.
     */
    data class ExtraFind(val word: String, val pointsBack: Int) : SelectionResult

    /** A real word the player already found as an extra find. */
    data class ExtraAlreadyFound(val word: String) : SelectionResult
    data object NoMatch : SelectionResult
    data object NotALine : SelectionResult
    data object NotInFindPhase : SelectionResult
}

sealed interface GroupResult {
    data class Correct(val group: Group) : GroupResult
    data object Wrong : GroupResult

    /** The same wrong group was already tried. No points are taken a second time. */
    data object AlreadyTried : GroupResult
    data class Invalid(val reason: String) : GroupResult
    data object NotInSortPhase : GroupResult
}

sealed interface Hint {
    /** The first letter of a word the player hasn't found. */
    data class FirstLetter(val cell: Cell) : Hint

    /** One word of a group the player hasn't solved, and that group's category. */
    data class GroupWord(val word: String, val category: String) : Hint
    data object NoneLeft : Hint
}

/**
 * The state of one puzzle in play. Every move returns a new state, which keeps the rules
 * easy to test and lets the app save and restore a puzzle at any point.
 *
 * Scoring follows ADR 0002 and ADR 0010: start at 100, lose 10 per wrong group, 15 per hint, and 1
 * per word still hidden when the player opens the word list. Each extra find wins back 2 points,
 * but only up to what those costs took, so the score never goes above 100 or below 0.
 */
data class GameState(
    val puzzle: BuiltPuzzle,
    val found: List<String> = emptyList(),
    val solved: List<Group> = emptyList(),
    val wrongGroups: Set<Set<String>> = emptySet(),
    val hintsUsed: Int = 0,
    val revealedFirstLetters: Set<Cell> = emptySet(),
    val revealedGroupWords: Set<String> = emptySet(),
    /** Real words found that aren't hidden words, in the order found. */
    val extraFinds: List<String> = emptyList(),
    /** Points paid to open the word list, or null while it has never been opened. */
    val wordListCost: Int? = null,
) {
    val phase: Phase
        get() = when {
            solved.size == puzzle.groups.size -> Phase.FINISHED
            found.size == puzzle.placements.size -> Phase.SORT
            else -> Phase.FIND
        }

    val mistakes: Int get() = wrongGroups.size

    /** Everything taken off the score so far, before any points are won back. */
    val pointsLost: Int get() = WRONG_GROUP_COST * mistakes + HINT_COST * hintsUsed + (wordListCost ?: 0)

    /** Points won back by extra finds. Never more than [pointsLost]. */
    val pointsBack: Int get() = minOf(EXTRA_FIND_POINTS * extraFinds.size, pointsLost)

    val score: Int get() = (START_SCORE - pointsLost + pointsBack).coerceIn(0, START_SCORE)

    val wordListOpen: Boolean get() = wordListCost != null

    /** What opening the word list would cost right now: 1 point per word still hidden. */
    val wordListPrice: Int get() = if (wordListOpen) 0 else WORD_LIST_COST_PER_WORD * (puzzle.placements.size - found.size)

    /** Found words not yet locked into a solved group. */
    val unsorted: List<String> get() = found.filter { word -> solved.none { word in it.words } }

    /**
     * Checks a selection from [from] to [to]. A hidden word is found. Otherwise, a real word from
     * [dictionary], read in either direction, is an extra find, unless it sits wholly inside one
     * hidden word, like WORD inside SWORD.
     */
    fun select(from: Cell, to: Cell, dictionary: Dictionary = Dictionary.Empty): Outcome<SelectionResult> {
        if (phase != Phase.FIND) return Outcome(this, SelectionResult.NotInFindPhase)
        val cells = cellsBetween(from, to) ?: return Outcome(this, SelectionResult.NotALine)
        val placement = puzzle.placementAt(cells)
        if (placement != null) {
            if (placement.word in found) return Outcome(this, SelectionResult.AlreadyFound)
            return Outcome(copy(found = found + placement.word), SelectionResult.Found(placement.word))
        }
        val extra = extraWordAt(cells, dictionary) ?: return Outcome(this, SelectionResult.NoMatch)
        if (extra in extraFinds) return Outcome(this, SelectionResult.ExtraAlreadyFound(extra))
        val next = copy(extraFinds = extraFinds + extra)
        return Outcome(next, SelectionResult.ExtraFind(extra, next.score - score))
    }

    private fun extraWordAt(cells: List<Cell>, dictionary: Dictionary): String? {
        if (cells.size < Dictionary.MIN_LENGTH) return null
        if (puzzle.placements.any { it.cells.containsAll(cells) }) return null
        val grid = puzzle.grid
        val forward = cells.map { grid[it] }.joinToString("")
        val backward = forward.reversed()
        val word = listOf(forward, backward).firstOrNull { it in dictionary } ?: return null
        return word.takeUnless { hidden -> puzzle.placements.any { it.word == hidden } }
    }

    /**
     * Opens the word list during the find phase. It costs 1 point per word still hidden, paid once.
     * Opening it again costs nothing.
     */
    fun openWordList(): GameState = when {
        wordListOpen || phase != Phase.FIND -> this
        else -> copy(wordListCost = wordListPrice)
    }

    fun submitGroup(words: Set<String>): Outcome<GroupResult> {
        if (phase != Phase.SORT) return Outcome(this, GroupResult.NotInSortPhase)
        val picked = words.map { it.uppercase() }.toSet()
        if (picked.size != ContentRules.WORDS_PER_GROUP) {
            return Outcome(this, GroupResult.Invalid("Pick exactly ${ContentRules.WORDS_PER_GROUP} words."))
        }
        if (!unsorted.containsAll(picked)) {
            return Outcome(this, GroupResult.Invalid("Pick only words that aren't already in a group."))
        }
        val match = puzzle.groups.firstOrNull { it.words.map(String::uppercase).toSet() == picked }
        return when {
            match != null -> Outcome(copy(solved = solved + match), GroupResult.Correct(match))
            picked in wrongGroups -> Outcome(this, GroupResult.AlreadyTried)
            else -> Outcome(copy(wrongGroups = wrongGroups + setOf(picked)), GroupResult.Wrong)
        }
    }

    fun hint(): Outcome<Hint> = when (phase) {
        Phase.FIND -> {
            val next = puzzle.placements.firstOrNull { it.word !in found && it.start !in revealedFirstLetters }
            if (next == null) {
                Outcome(this, Hint.NoneLeft)
            } else {
                Outcome(
                    copy(hintsUsed = hintsUsed + 1, revealedFirstLetters = revealedFirstLetters + next.start),
                    Hint.FirstLetter(next.start),
                )
            }
        }
        Phase.SORT -> {
            val group = puzzle.groups.filter { it !in solved }.minByOrNull { it.tier }
            val word = group?.words?.firstOrNull { it !in revealedGroupWords }
            if (group == null || word == null) {
                Outcome(this, Hint.NoneLeft)
            } else {
                Outcome(
                    copy(hintsUsed = hintsUsed + 1, revealedGroupWords = revealedGroupWords + word),
                    Hint.GroupWord(word, group.category),
                )
            }
        }
        Phase.FINISHED -> Outcome(this, Hint.NoneLeft)
    }

    companion object {
        const val START_SCORE = 100
        const val WRONG_GROUP_COST = 10
        const val HINT_COST = 15
        const val WORD_LIST_COST_PER_WORD = 1
        const val EXTRA_FIND_POINTS = 2
    }
}
