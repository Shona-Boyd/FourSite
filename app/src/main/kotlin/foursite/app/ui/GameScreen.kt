package foursite.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import foursite.app.Feedback
import foursite.app.GameViewModel
import foursite.app.R
import foursite.app.ScreenState
import foursite.core.Phase

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (val current = state) {
            ScreenState.Loading -> Centered {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading), modifier = Modifier.padding(top = 16.dp))
            }
            ScreenState.Failed -> Centered {
                Text(stringResource(R.string.load_failed), style = MaterialTheme.typography.bodyLarge)
            }
            is ScreenState.Playing -> Playing(
                state = current,
                onTap = viewModel::onTap,
                onDragStart = viewModel::onDragStart,
                onDrag = viewModel::onDrag,
                onDragEnd = viewModel::onDragEnd,
            )
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

@Composable
private fun Playing(
    state: ScreenState.Playing,
    onTap: (foursite.core.Cell) -> Unit,
    onDragStart: (foursite.core.Cell) -> Unit,
    onDrag: (foursite.core.Cell) -> Unit,
    onDragEnd: () -> Unit,
) {
    val game = state.game
    val total = state.puzzle.placements.size
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = state.puzzle.title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.found_count, game.found.size, total),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalGameColors.current.muted,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            WordGrid(
                puzzle = state.puzzle,
                found = game.found,
                selection = state.selection,
                onTap = onTap,
                onDragStart = onDragStart,
                onDrag = onDrag,
                onDragEnd = onDragEnd,
            )
            Text(
                text = state.feedback?.let { feedbackText(it) }.orEmpty(),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(top = 12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (game.phase == Phase.SORT) AllFoundCard()
            FoundTray(words = game.found)
        }
    }
}

@Composable
private fun feedbackText(feedback: Feedback): String = when (feedback) {
    is Feedback.Found -> stringResource(R.string.feedback_found, feedback.word)
    Feedback.AlreadyFound -> stringResource(R.string.feedback_already_found)
    Feedback.NoMatch -> stringResource(R.string.feedback_no_match)
    Feedback.NotALine -> stringResource(R.string.feedback_not_a_line)
    Feedback.FirstTap -> stringResource(R.string.feedback_first_tap)
}

@Composable
private fun AllFoundCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.all_found_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.all_found_body),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoundTray(words: List<String>) {
    if (words.isEmpty()) {
        Text(
            text = stringResource(R.string.tray_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalGameColors.current.muted,
        )
        return
    }
    val colors = LocalGameColors.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEach { word ->
            Box(
                modifier = Modifier
                    .background(colors.found, RoundedCornerShape(50))
                    .border(1.5.dp, colors.foundOutline, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(text = word, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}
