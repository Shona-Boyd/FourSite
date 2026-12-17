package foursite.app

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foursite.core.BuiltPuzzle
import foursite.core.Cell
import foursite.core.Dictionary
import foursite.core.GameState
import foursite.core.Group
import foursite.core.GroupResult
import foursite.core.Hint
import foursite.core.PackProgress
import foursite.core.SavedGame
import foursite.core.Phase
import foursite.core.SelectionResult
import foursite.core.cellsBetween
import foursite.core.snapToLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** What the player sees after a move. The screen turns each one into words. */
sealed interface Feedback {
    data class Found(val word: String) : Feedback
    data object AlreadyFound : Feedback

    /** A real word that isn't hidden. [points] is what it won back, which can be 0. */
    data class ExtraFind(val word: String, val points: Int) : Feedback
    data class ExtraAlreadyFound(val word: String) : Feedback
    data object NoMatch : Feedback
    data object NotALine : Feedback
    data object FirstTap : Feedback
}

/** What the player sees after checking a group or asking for a sort hint. */
sealed interface SortFeedback {
    /**
     * A correct group. [slot] is its place in solve order, from 0, which sets its color and which
     * set of lines the sticker draws from. [line] picks one line from that set.
     */
    data class Solved(val group: Group, val slot: Int, val line: Int) : SortFeedback
    data object Wrong : SortFeedback
    data object AlreadyTried : SortFeedback
}

/** Which set of sticker lines a solved group draws from. */
enum class LineSet { FIRST, MIDDLE, LAST }

fun SortFeedback.Solved.lineSet(groupCount: Int): LineSet = when (slot) {
    0 -> LineSet.FIRST
    groupCount - 1 -> LineSet.LAST
    else -> LineSet.MIDDLE
}

sealed interface ScreenState {
    data object Loading : ScreenState
    data object Failed : ScreenState

    /** The pack screen (WP-15): every puzzle in order, with where the player stands on each. */
    data class Pack(val entries: List<PackEntry>) : ScreenState {
        val finished: Int get() = entries.count { it.status is PuzzleStatus.Finished }
    }

    data class Playing(
        val game: GameState,
        /** The puzzle's place in the pack, from 0. */
        val index: Int = 0,
        /** The first letter of a two-tap selection, until the second tap. */
        val anchor: Cell? = null,
        /** The line under the player's finger while they drag. */
        val dragFrom: Cell? = null,
        val dragTo: Cell? = null,
        val feedback: Feedback? = null,
        /** Whether the word list is showing. Paying for it once lets the player hide and show it. */
        val wordListShowing: Boolean = false,
        /** The order the sort tiles show in. Set once the last word is found, and on Shuffle. */
        val sortOrder: List<String> = emptyList(),
        /** Words picked for the next group check, at most four. */
        val picked: Set<String> = emptySet(),
        val sortFeedback: SortFeedback? = null,
        /** The latest sort hint, until the player solves a group. */
        val sortHint: Hint? = null,
        /**
         * When play started, on the clock that [GameViewModel] reads, moved later by any time the
         * app spent in the background, so the timer only counts play.
         */
        val startedAt: Long = 0,
        /** When the app went to the background, or null while it's showing. */
        val pausedAt: Long? = null,
        /** How long the puzzle took, set when the last group is solved. */
        val finishedSeconds: Long? = null,
        /** Picks the results headline. */
        val headline: Int = 0,
        /** Whether another puzzle is bundled after this one. */
        val hasNext: Boolean = false,
    ) : ScreenState {
        val puzzle: BuiltPuzzle get() = game.puzzle

        /** The words still to sort, in tile order. */
        val tiles: List<String>
            get() {
                val left = game.unsorted
                return sortOrder.filter { it in left } + left.filter { it !in sortOrder }
            }

        /** The cells to highlight as the current selection. */
        val selection: List<Cell>
            get() = when {
                dragFrom != null && dragTo != null -> cellsBetween(dragFrom, dragTo).orEmpty()
                anchor != null -> listOf(anchor)
                else -> emptyList()
            }
    }
}

/**
 * Holds one puzzle in play and turns taps and drags into moves on [GameState]. The rules live in
 * the core module. This class only tracks what the player is pointing at.
 */
class GameViewModel(
    private val library: PuzzleLibrary,
    private val store: ProgressStore = ProgressStore.InMemory(),
    private val random: Random = Random.Default,
    /** Milliseconds on a clock that only moves forward. */
    private val clock: () -> Long = { SystemClock.elapsedRealtime() },
) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val state: StateFlow<ScreenState> = _state.asStateFlow()

    /** Empty until the word list loads, so play can start right away. */
    private var dictionary: Dictionary = Dictionary.Empty

    private var puzzles: List<BuiltPuzzle> = emptyList()
    private var progress = PackProgress()

    /** The latest progress to write. Writes happen off the main thread, newest first. */
    private val toWrite = MutableStateFlow<PackProgress?>(null)

    init {
        viewModelScope.launch {
            puzzles = withContext(Dispatchers.IO) {
                val names = try {
                    library.names()
                } catch (e: Exception) {
                    emptyList()
                }
                // A puzzle that fails to load or breaks the rules is left out, not the whole pack.
                names.mapNotNull { name -> runCatching { library.load(name) }.getOrNull() }
            }
            progress = withContext(Dispatchers.IO) { store.read() }
            _state.value = if (puzzles.isEmpty()) ScreenState.Failed else pack()
            dictionary = try {
                withContext(Dispatchers.IO) { library.dictionary() }
            } catch (e: Exception) {
                Dictionary.Empty
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            toWrite.filterNotNull().collect { runCatching { store.write(it) } }
        }
    }

    private fun pack(): ScreenState.Pack {
        val ids = puzzles.map { it.id }
        val entries = puzzles.mapIndexed { index, puzzle ->
            val record = progress.record(puzzle.id)
            val best = record.bestScore
            val status = when {
                !progress.isOpen(ids, index) -> PuzzleStatus.Locked
                best != null -> PuzzleStatus.Finished(best)
                record.game != null -> PuzzleStatus.InProgress
                else -> PuzzleStatus.New
            }
            PackEntry(index = index, title = puzzle.title, status = status)
        }
        return ScreenState.Pack(entries)
    }

    /**
     * Opens the puzzle at [index] where the player left it, or fresh. A locked puzzle stays shut.
     * A finished puzzle opens on its results, with Play again to replay it (FR-13).
     */
    fun onOpenPuzzle(index: Int) {
        if (index !in puzzles.indices || !progress.isOpen(puzzles.map { it.id }, index)) return
        val puzzle = puzzles[index]
        val saved = progress.record(puzzle.id).game
        val restored = saved?.restore(puzzle)
        val game = restored ?: GameState(puzzle)
        val elapsed = if (restored != null) saved.elapsedMillis else 0L
        val now = clock()
        _state.value = ScreenState.Playing(
            game = game,
            index = index,
            sortOrder = if (game.phase == Phase.SORT) restoredOrder(saved, game) else emptyList(),
            startedAt = now - elapsed,
            finishedSeconds = if (game.phase == Phase.FINISHED) elapsed / 1000 else null,
            headline = random.nextInt(LINE_PICK),
            hasNext = index < puzzles.lastIndex,
        )
        save()
    }

    /** The saved tile order, if it still matches the words left to sort, or a fresh shuffle. */
    private fun restoredOrder(saved: SavedGame?, game: GameState): List<String> {
        val order = saved?.sortOrder.orEmpty()
        return if (order.toSet() == game.found.toSet()) order else game.found.shuffled(random)
    }

    /** Saves the puzzle in play and goes back to the pack screen. */
    fun onBackToPack() {
        save()
        if (puzzles.isNotEmpty()) _state.value = pack()
    }

    /** Opens the next puzzle in the pack. Finishing this one has just opened it. */
    fun onNextPuzzle() {
        val playing = _state.value as? ScreenState.Playing ?: return
        save()
        onOpenPuzzle(playing.index + 1)
    }

    /** Starts the same puzzle again from the find phase. The best score stays. */
    fun onPlayAgain() = updatePlaying { playing ->
        ScreenState.Playing(
            game = GameState(playing.puzzle),
            index = playing.index,
            startedAt = clock(),
            hasNext = playing.hasNext,
        )
    }

    /** The app went to the background: stop the timer and save. */
    fun onPause() {
        val now = clock()
        _state.update { state ->
            if (state is ScreenState.Playing && state.pausedAt == null) state.copy(pausedAt = now) else state
        }
        save()
    }

    /** The app is showing again: start the timer from where it stopped. */
    fun onResume() {
        val now = clock()
        _state.update { state ->
            val paused = (state as? ScreenState.Playing)?.pausedAt
            if (state is ScreenState.Playing && paused != null) {
                state.copy(startedAt = state.startedAt + (now - paused), pausedAt = null)
            } else {
                state
            }
        }
    }

    /** Play time so far, leaving out time in the background. */
    private fun elapsed(playing: ScreenState.Playing): Long =
        playing.finishedSeconds?.let { it * 1000 } ?: ((playing.pausedAt ?: clock()) - playing.startedAt).coerceAtLeast(0)

    /** Records the puzzle in play, and its finish if it's done, then queues a write. */
    private fun save() {
        val playing = _state.value as? ScreenState.Playing ?: return
        val id = playing.puzzle.id
        progress = progress.withGame(id, SavedGame.from(playing.game, playing.sortOrder, elapsed(playing)))
        if (playing.game.phase == Phase.FINISHED) progress = progress.withFinish(id, playing.game.score)
        toWrite.value = progress
    }

    /** Picks or unpicks a word for the next group check. Four is the most. */
    fun onPickWord(word: String) = updatePlaying { playing ->
        when {
            playing.game.phase != Phase.SORT -> playing
            word in playing.picked -> playing.copy(picked = playing.picked - word)
            playing.picked.size >= GROUP_SIZE -> playing
            else -> playing.copy(picked = playing.picked + word)
        }
    }

    fun onClearPicks() = updatePlaying { it.copy(picked = emptySet()) }

    fun onShuffle() = updatePlaying { playing ->
        if (playing.game.phase != Phase.SORT) playing else playing.copy(sortOrder = playing.tiles.shuffled(random))
    }

    fun onSortHint() = updatePlaying { playing ->
        if (playing.game.phase != Phase.SORT) return@updatePlaying playing
        val outcome = playing.game.hint()
        playing.copy(game = outcome.state, sortHint = outcome.result)
    }

    fun onCheckGroup() = updatePlaying { playing ->
        if (playing.picked.size != GROUP_SIZE) return@updatePlaying playing
        val outcome = playing.game.submitGroup(playing.picked)
        when (val result = outcome.result) {
            is GroupResult.Correct -> {
                val next = playing.copy(
                    game = outcome.state,
                    picked = emptySet(),
                    sortHint = null,
                    sortFeedback = SortFeedback.Solved(result.group, playing.game.solved.size, random.nextInt(LINE_PICK)),
                )
                if (outcome.state.phase == Phase.FINISHED) {
                    next.copy(
                        finishedSeconds = elapsed(playing) / 1000,
                        headline = random.nextInt(LINE_PICK),
                    )
                } else {
                    next
                }
            }
            GroupResult.Wrong -> playing.copy(game = outcome.state, sortFeedback = SortFeedback.Wrong)
            GroupResult.AlreadyTried -> playing.copy(sortFeedback = SortFeedback.AlreadyTried)
            is GroupResult.Invalid, GroupResult.NotInSortPhase -> playing
        }
    }

    /** Shows or hides the word list. The first time costs 1 point per word still hidden. */
    fun onToggleWordList() = updatePlaying { playing ->
        if (playing.wordListShowing) {
            playing.copy(wordListShowing = false)
        } else {
            playing.copy(game = playing.game.openWordList(), wordListShowing = true)
        }
    }

    fun onTap(cell: Cell) = updatePlaying { playing ->
        val anchor = playing.anchor
        when {
            anchor == null -> playing.copy(anchor = cell, feedback = Feedback.FirstTap)
            anchor == cell -> playing.copy(anchor = null, feedback = null)
            else -> submit(playing.copy(anchor = null), anchor, cell)
        }
    }

    fun onDragStart(cell: Cell) = updatePlaying { it.copy(anchor = null, dragFrom = cell, dragTo = cell, feedback = null) }

    fun onDrag(cell: Cell) = updatePlaying { playing ->
        val from = playing.dragFrom ?: return@updatePlaying playing
        playing.copy(dragTo = snapToLine(from, cell, playing.puzzle.grid.size))
    }

    fun onDragEnd() = updatePlaying { playing ->
        val from = playing.dragFrom
        val to = playing.dragTo
        val cleared = playing.copy(dragFrom = null, dragTo = null)
        if (from == null || to == null || from == to) cleared else submit(cleared, from, to)
    }

    private fun submit(playing: ScreenState.Playing, from: Cell, to: Cell): ScreenState.Playing {
        val outcome = playing.game.select(from, to, dictionary)
        val feedback = when (val result = outcome.result) {
            is SelectionResult.Found -> Feedback.Found(result.word)
            SelectionResult.AlreadyFound -> Feedback.AlreadyFound
            is SelectionResult.ExtraFind -> Feedback.ExtraFind(result.word, result.pointsBack)
            is SelectionResult.ExtraAlreadyFound -> Feedback.ExtraAlreadyFound(result.word)
            SelectionResult.NoMatch -> Feedback.NoMatch
            SelectionResult.NotALine -> Feedback.NotALine
            SelectionResult.NotInFindPhase -> null
        }
        val next = playing.copy(game = outcome.state, feedback = feedback)
        // The last word found starts the sort phase, with the tiles in a fresh order.
        return if (playing.game.phase == Phase.FIND && next.game.phase == Phase.SORT) {
            next.copy(sortOrder = next.game.found.shuffled(random), wordListShowing = false)
        } else {
            next
        }
    }

    private fun updatePlaying(change: (ScreenState.Playing) -> ScreenState.Playing) {
        val before = _state.value as? ScreenState.Playing
        _state.update { state -> if (state is ScreenState.Playing) change(state) else state }
        val after = _state.value as? ScreenState.Playing
        // Drags and picks change nothing worth keeping. Moves, hints, and shuffles do.
        if (after != null && (after.game != before?.game || after.sortOrder != before.sortOrder)) save()
    }

    private companion object {
        const val GROUP_SIZE = 4

        /** Lines are picked as any number below this, then wrapped to the size of their list. */
        const val LINE_PICK = 1_000
    }
}
