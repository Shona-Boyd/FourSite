package foursite.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import foursite.app.R
import foursite.core.BuiltPuzzle
import foursite.core.Cell
import kotlin.math.atan2

/**
 * The letter grid. A player selects a word by dragging across it, or by tapping its first and
 * last letters (WP-8). Each found word gets a smooth loop in its own color, and its letters turn
 * bold, so color is never the only sign that a word is found (NFR-6). With TalkBack, each letter
 * says its row and column and whether it's picked or in a found word, and a double tap picks it.
 * With large letters on, each letter is 48 dp, the grid scrolls, and words are picked by taps only.
 * The grid draws no background of its own: the screen puts it on a card.
 */
@Composable
fun WordGrid(
    puzzle: BuiltPuzzle,
    found: List<String>,
    selection: List<Cell>,
    onTap: (Cell) -> Unit,
    onDragStart: (Cell) -> Unit,
    onDrag: (Cell) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    val colors = LocalGameColors.current
    val grid = puzzle.grid
    val size = grid.size
    val foundPlacements = puzzle.placements.filter { it.word in found }
    val boldCells = foundPlacements.flatMap { it.cells }.toSet() + selection
    val loopWidth = with(LocalDensity.current) { 2.2.dp.toPx() }

    var widthPx by remember { mutableIntStateOf(0) }
    val tap by rememberUpdatedState(onTap)
    val dragStart by rememberUpdatedState(onDragStart)
    val drag by rememberUpdatedState(onDrag)
    val dragEnd by rememberUpdatedState(onDragEnd)

    fun cellAt(position: Offset): Cell {
        val cellPx = widthPx.toFloat() / size
        return Cell(
            row = (position.y / cellPx).toInt().coerceIn(0, size - 1),
            col = (position.x / cellPx).toInt().coerceIn(0, size - 1),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(size, large) {
                if (large) {
                    // Large letters scroll, so only taps pick. Drags are left for the scroll.
                    detectTapGestures(onTap = { tap(cellAt(it)) })
                    return@pointerInput
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val start = cellAt(down.position)
                    var dragging = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        // The grid owns every touch that starts on it, from the first pixel of
                        // movement. Otherwise the page's scroll claims a slow vertical swipe before
                        // the finger reaches the next letter.
                        change.consume()
                        val cell = cellAt(change.position)
                        if (!dragging && cell != start) {
                            dragging = true
                            dragStart(start)
                        }
                        if (dragging) drag(cell)
                    }
                    if (dragging) dragEnd() else tap(start)
                }
            },
    ) {
        val description = stringResource(R.string.grid_description, size)
        Canvas(modifier = Modifier.fillMaxSize().semantics { contentDescription = description }) {
            val cellPx = this.size.width / size
            if (selection.isNotEmpty()) band(selection, cellPx, colors.selected, widthFactor = 0.76f)
            foundPlacements.forEach { placement ->
                loop(placement.cells, cellPx, colors.loopFor(found.indexOf(placement.word)), loopWidth)
            }
        }
        val foundCells = foundPlacements.flatMap { it.cells }.toSet()
        val pickedFirst = stringResource(R.string.grid_cell_picked)
        val inFoundWord = stringResource(R.string.grid_cell_found)
        val pickAction = stringResource(R.string.grid_cell_action)
        // With TalkBack, every letter is its own item in a 12 by 12 table. Double-tapping a letter
        // picks it, the same as a tap: pick the first letter, then the last (WP-16).
        Column(modifier = Modifier.fillMaxSize().semantics { collectionInfo = CollectionInfo(size, size) }) {
            for (row in 0 until size) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0 until size) {
                        val cell = Cell(row, col)
                        val letter = grid[cell].toString()
                        val spoken = stringResource(R.string.grid_cell, letter, row + 1, col + 1)
                        val cellState = when {
                            cell in selection -> pickedFirst
                            cell in foundCells -> inFoundWord
                            else -> null
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clearAndSetSemantics {
                                    contentDescription = spoken
                                    if (cellState != null) stateDescription = cellState
                                    collectionItemInfo = CollectionItemInfo(row, 1, col, 1)
                                    onClick(label = pickAction) {
                                        tap(cell)
                                        true
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = if (large) 24.sp else 15.sp),
                                fontWeight = if (cell in boldCells) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** How far a loop sits from the word's center line, as a share of one square. */
private const val LOOP_RADIUS = 0.38f

/**
 * Draws one smooth loop around a word: a rounded oval that runs from just past the first letter to
 * just past the last, at the word's angle.
 */
private fun DrawScope.loop(cells: List<Cell>, cellPx: Float, color: Color, strokePx: Float) {
    fun center(cell: Cell) = Offset((cell.col + 0.5f) * cellPx, (cell.row + 0.5f) * cellPx)
    val start = center(cells.first())
    val end = center(cells.last())
    val radius = cellPx * LOOP_RADIUS
    val length = (end - start).getDistance()
    val degrees = Math.toDegrees(atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())).toFloat()
    rotate(degrees = degrees, pivot = start) {
        drawRoundRect(
            color = color,
            topLeft = Offset(start.x - radius, start.y - radius),
            size = Size(length + 2 * radius, 2 * radius),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = strokePx),
        )
    }
}

/** Draws a rounded band from the first cell's center to the last cell's center. */
private fun DrawScope.band(cells: List<Cell>, cellPx: Float, color: Color, widthFactor: Float) {
    fun center(cell: Cell) = Offset((cell.col + 0.5f) * cellPx, (cell.row + 0.5f) * cellPx)
    drawLine(
        color = color,
        start = center(cells.first()),
        end = center(cells.last()),
        strokeWidth = cellPx * widthFactor,
        cap = StrokeCap.Round,
    )
}
