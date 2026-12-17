package foursite.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * One puzzle's game as it stood when the player left it (FR-11). Groups are kept by their place
 * in the puzzle, so a saved game holds no categories, only what the player already found.
 */
@Serializable
data class SavedGame(
    val found: List<String> = emptyList(),
    val solved: List<Int> = emptyList(),
    val wrongGroups: List<List<String>> = emptyList(),
    val hintsUsed: Int = 0,
    val revealedGroupWords: List<String> = emptyList(),
    val extraFinds: List<String> = emptyList(),
    val wordListCost: Int? = null,
    /** The order of the sort tiles, so they don't jump around after a restart. */
    val sortOrder: List<String> = emptyList(),
    /** Play time so far. Time with the app closed or in the background doesn't count. */
    val elapsedMillis: Long = 0,
) {
    /**
     * The game this was saved from, or null when it doesn't fit [puzzle], for example after the
     * puzzle changed in an update. The player then starts that puzzle fresh.
     */
    fun restore(puzzle: BuiltPuzzle): GameState? {
        val hidden = puzzle.placements.map { it.word }.toSet()
        if (!hidden.containsAll(found) || found.toSet().size != found.size) return null
        if (solved.any { it !in puzzle.groups.indices } || solved.toSet().size != solved.size) return null
        val groups = solved.map { puzzle.groups[it] }
        if (groups.any { !found.containsAll(it.words) }) return null
        if (!hidden.containsAll(revealedGroupWords)) return null
        if (hintsUsed < 0 || (wordListCost ?: 0) < 0 || elapsedMillis < 0) return null
        return GameState(
            puzzle = puzzle,
            found = found,
            solved = groups,
            wrongGroups = wrongGroups.map { it.toSet() }.toSet(),
            hintsUsed = hintsUsed,
            revealedGroupWords = revealedGroupWords.toSet(),
            extraFinds = extraFinds,
            wordListCost = wordListCost,
        )
    }

    companion object {
        fun from(state: GameState, sortOrder: List<String> = emptyList(), elapsedMillis: Long = 0) = SavedGame(
            found = state.found,
            solved = state.solved.map { state.puzzle.groups.indexOf(it) },
            wrongGroups = state.wrongGroups.map { it.sorted() },
            hintsUsed = state.hintsUsed,
            revealedGroupWords = state.revealedGroupWords.sorted(),
            extraFinds = state.extraFinds,
            wordListCost = state.wordListCost,
            sortOrder = sortOrder,
            elapsedMillis = elapsedMillis.coerceAtLeast(0),
        )
    }
}

/** What the player has done with one puzzle. A best score means they've finished it at least once. */
@Serializable
data class PuzzleRecord(
    val bestScore: Int? = null,
    val game: SavedGame? = null,
)

/**
 * Progress through the pack (FR-10, FR-11): each puzzle's record, by puzzle id. Puzzles open in
 * order. The first is always open, and each one after opens when the one before it is finished.
 */
@Serializable
data class PackProgress(
    val puzzles: Map<String, PuzzleRecord> = emptyMap(),
) {
    fun record(id: String): PuzzleRecord = puzzles[id] ?: PuzzleRecord()

    fun isFinished(id: String): Boolean = record(id).bestScore != null

    /** Whether the puzzle at [index] in [ids] is open to play. */
    fun isOpen(ids: List<String>, index: Int): Boolean =
        index == 0 || isFinished(ids[index]) || record(ids[index]).game != null || isFinished(ids[index - 1])

    fun withGame(id: String, game: SavedGame): PackProgress =
        copy(puzzles = puzzles + (id to record(id).copy(game = game)))

    /** Records a finish, keeping the better of this score and any earlier one. */
    fun withFinish(id: String, score: Int): PackProgress {
        val record = record(id)
        val best = maxOf(score, record.bestScore ?: score)
        return copy(puzzles = puzzles + (id to record.copy(bestScore = best)))
    }

    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

        /** Reads saved progress. Anything unreadable starts the pack fresh instead of crashing. */
        fun fromJson(text: String): PackProgress = try {
            json.decodeFromString(serializer(), text)
        } catch (e: Exception) {
            PackProgress()
        }
    }
}
