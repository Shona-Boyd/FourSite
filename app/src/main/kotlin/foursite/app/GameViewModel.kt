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
import foursite.core.Phase
import foursite.core.SelectionResult
import foursite.core.cellsBetween
import foursite.core.snapToLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    data class Playing(
        val game: GameState,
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
        /** When play started, on the clock that [GameViewModel] reads. */
        val startedAt: Long = 0,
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
    private val random: Random = Random.Default,
    /** Milliseconds on a clock that only moves forward. */
    private val clock: () -> Long = { SystemClock.elapsedRealtime() },
) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val state: StateFlow<ScreenState> = _state.asStateFlow()

    /** Empty until the word list loads, so play can start right away. */
    private var dictionary: Dictionary = Dictionary.Empty

    private var names: List<String> = emptyList()
    private var current = 0

    init {
        viewModelScope.launch {
            names = try {
                withContext(Dispatchers.IO) { library.names() }
            } catch (e: Exception) {
                emptyList()
            }
            open(0)
            dictionary = try {
                withContext(Dispatchers.IO) { library.dictionary() }
            } catch (e: Exception) {
                Dictionary.Empty
            }
        }
    }

    private suspend fun open(index: Int) {
        _state.value = try {
            val puzzle = withContext(Dispatchers.IO) { library.load(names[index]) }
            current = index
            ScreenState.Playing(GameState(puzzle), startedAt = clock(), hasNext = names.size > 1)
        } catch (e: Exception) {
            ScreenState.Failed
        }
    }

    /** Opens the next bundled puzzle, back to the first after the last. */
    fun onNextPuzzle() {
        if (names.isEmpty()) return
        viewModelScope.launch { open((current + 1) % names.size) }
    }

    /** Starts the same puzzle again from the find phase. */
    fun onPlayAgain() = updatePlaying { playing ->
        ScreenState.Playing(GameState(playing.puzzle), startedAt = clock(), hasNext = playing.hasNext)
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
                        finishedSeconds = (clock() - playing.startedAt).coerceAtLeast(0) / 1000,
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
        _state.update { state -> if (state is ScreenState.Playing) change(state) else state }
    }

    private companion object {
        const val GROUP_SIZE = 4

        /** Lines are picked as any number below this, then wrapped to the size of their list. */
        const val LINE_PICK = 1_000
    }
}
