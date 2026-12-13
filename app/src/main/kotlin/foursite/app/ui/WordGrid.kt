package foursite.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import foursite.app.R
import foursite.core.BuiltPuzzle
import foursite.core.Cell

/**
 * The letter grid. A player selects a word by dragging across it, or by tapping its first and
 * last letters (WP-8). Found words get a filled band with an outline, and their letters turn bold.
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
) {
    val colors = LocalGameColors.current
    val grid = puzzle.grid
    val size = grid.size
    val foundPlacements = puzzle.placements.filter { it.word in found }
    val boldCells = foundPlacements.flatMap { it.cells }.toSet() + selection
    val outline = with(LocalDensity.current) { 2.dp.toPx() }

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
            .background(colors.cellFill, RoundedCornerShape(12.dp))
            .onSizeChanged { widthPx = it.width }
            .pointerInput(size) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val start = cellAt(down.position)
                    var dragging = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val cell = cellAt(change.position)
                        if (!dragging && cell != start) {
                            dragging = true
                            dragStart(start)
                        }
                        if (dragging) {
                            drag(cell)
                            change.consume()
                        }
                    }
                    if (dragging) dragEnd() else tap(start)
                }
            },
    ) {
        val description = stringResource(R.string.grid_description, size)
        Canvas(modifier = Modifier.fillMaxSize().semantics { contentDescription = description }) {
            val cellPx = this.size.width / size
            foundPlacements.forEach { placement ->
                band(placement.cells, cellPx, colors.foundOutline, widthFactor = 0.78f)
                band(placement.cells, cellPx, colors.found, widthFactor = 0.78f, inset = outline)
            }
            if (selection.isNotEmpty()) band(selection, cellPx, colors.selected, widthFactor = 0.84f)
        }
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0 until size) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (col in 0 until size) {
                        val cell = Cell(row, col)
                        Box(modifier = Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = grid[cell].toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (cell in boldCells) FontWeight.ExtraBold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Draws a rounded band from the first cell's center to the last cell's center. */
private fun DrawScope.band(cells: List<Cell>, cellPx: Float, color: Color, widthFactor: Float, inset: Float = 0f) {
    fun center(cell: Cell) = Offset((cell.col + 0.5f) * cellPx, (cell.row + 0.5f) * cellPx)
    drawLine(
        color = color,
        start = center(cells.first()),
        end = center(cells.last()),
        strokeWidth = cellPx * widthFactor - 2 * inset,
        cap = StrokeCap.Round,
    )
}
