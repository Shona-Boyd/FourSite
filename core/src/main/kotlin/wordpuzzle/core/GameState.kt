package wordpuzzle.core

enum class Phase { FIND, SORT, FINISHED }

/** What happened after a player's move, together with the state that follows it. */
data class Outcome<out R>(val state: GameState, val result: R)

sealed interface SelectionResult {
    data class Found(val word: String) : SelectionResult
    data object AlreadyFound : SelectionResult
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
 * Scoring follows ADR 0002: start at 100, lose 10 per wrong group and 15 per hint, never below 0.
 */
data class GameState(
    val puzzle: BuiltPuzzle,
    val found: List<String> = emptyList(),
    val solved: List<Group> = emptyList(),
    val wrongGroups: Set<Set<String>> = emptySet(),
    val hintsUsed: Int = 0,
    val revealedFirstLetters: Set<Cell> = emptySet(),
    val revealedGroupWords: Set<String> = emptySet(),
) {
    val phase: Phase
        get() = when {
            solved.size == puzzle.groups.size -> Phase.FINISHED
            found.size == puzzle.placements.size -> Phase.SORT
            else -> Phase.FIND
        }

    val mistakes: Int get() = wrongGroups.size

    val score: Int get() = (START_SCORE - WRONG_GROUP_COST * mistakes - HINT_COST * hintsUsed).coerceAtLeast(0)

    /** Found words not yet locked into a solved group. */
    val unsorted: List<String> get() = found.filter { word -> solved.none { word in it.words } }

    fun select(from: Cell, to: Cell): Outcome<SelectionResult> {
        if (phase != Phase.FIND) return Outcome(this, SelectionResult.NotInFindPhase)
        val cells = cellsBetween(from, to) ?: return Outcome(this, SelectionResult.NotALine)
        val placement = puzzle.placementAt(cells) ?: return Outcome(this, SelectionResult.NoMatch)
        if (placement.word in found) return Outcome(this, SelectionResult.AlreadyFound)
        return Outcome(copy(found = found + placement.word), SelectionResult.Found(placement.word))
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
    }
}
