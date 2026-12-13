package foursite.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import foursite.core.BuiltPuzzle
import foursite.core.Cell
import foursite.core.Dictionary
import foursite.core.GameState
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
    ) : ScreenState {
        val puzzle: BuiltPuzzle get() = game.puzzle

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
class GameViewModel(private val library: PuzzleLibrary) : ViewModel() {
    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val state: StateFlow<ScreenState> = _state.asStateFlow()

    /** Empty until the word list loads, so play can start right away. */
    private var dictionary: Dictionary = Dictionary.Empty

    init {
        viewModelScope.launch {
            _state.value = try {
                val puzzle = withContext(Dispatchers.IO) { library.load(library.names().first()) }
                ScreenState.Playing(GameState(puzzle))
            } catch (e: Exception) {
                ScreenState.Failed
            }
            dictionary = try {
                withContext(Dispatchers.IO) { library.dictionary() }
            } catch (e: Exception) {
                Dictionary.Empty
            }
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
        return playing.copy(game = outcome.state, feedback = feedback)
    }

    private fun updatePlaying(change: (ScreenState.Playing) -> ScreenState.Playing) {
        _state.update { current -> if (current is ScreenState.Playing) change(current) else current }
    }
}
