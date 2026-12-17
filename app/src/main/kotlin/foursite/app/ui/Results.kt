package foursite.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import foursite.app.R
import foursite.app.ScreenState
import foursite.app.ShareText

/**
 * The finish screen (WP-13): a headline picked at random, the score, time, mistakes, and hints,
 * the groups in the order they were solved, and the spoiler-free share text (FR-9).
 */
@Composable
internal fun Results(
    state: ScreenState.Playing,
    onNextPuzzle: () -> Unit,
    onPlayAgain: () -> Unit,
    onAllPuzzles: () -> Unit,
) {
    val game = state.game
    val colors = LocalGameColors.current
    val context = LocalContext.current
    val headlines = stringArrayResource(R.array.results_headlines)
    val seconds = state.finishedSeconds ?: 0
    val time = ShareText.clock(seconds)
    val hideTimer = LocalUiSettings.current.hideTimer
    val share = ShareText.build(
        state.puzzle.title,
        game.score,
        if (hideTimer) null else seconds,
        game.mistakes,
        game.hintsUsed,
    )
    val chooserTitle = stringResource(R.string.results_share_chooser)
    val onShare = {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, share)
        }
        context.startActivity(Intent.createChooser(send, chooserTitle))
    }
    Page {
        Header(title = headlines[state.headline % headlines.size], greeting = state.puzzle.title)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp))
                .background(colors.cellFill, RoundedCornerShape(16.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = game.score.toString(),
                fontSize = 56.sp,
                lineHeight = 56.sp,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.results_out_of),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!hideTimer) Stat(stringResource(R.string.results_time), time, slot = 0, Modifier.weight(1f))
            Stat(stringResource(R.string.results_mistakes), game.mistakes.toString(), slot = 2, Modifier.weight(1f))
            Stat(stringResource(R.string.results_hints), game.hintsUsed.toString(), slot = 3, Modifier.weight(1f))
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Heading(stringResource(R.string.results_groups))
            game.solved.forEachIndexed { index, group -> GroupCard(group = group, slot = index, compact = true) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Heading(stringResource(R.string.results_share_heading))
            val dash = colors.muted
            Text(
                text = share,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.cellFill.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .drawBehind {
                        drawRoundRect(
                            color = dash,
                            cornerRadius = CornerRadius(12.dp.toPx()),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                            ),
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = if (state.hasNext) onNextPuzzle else onPlayAgain,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(50),
            ) {
                Text(
                    text = stringResource(if (state.hasNext) R.string.results_next else R.string.results_play_again),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallButton(stringResource(R.string.results_share), onShare, Modifier.weight(1f))
                if (state.hasNext) {
                    SmallButton(stringResource(R.string.results_play_again), onPlayAgain, Modifier.weight(1f))
                }
            }
        }
        BottomLinks(onAllPuzzles = onAllPuzzles)
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() },
    )
}

/** One stat on a small tilted card, edged in one of the group colors. */
@Composable
private fun Stat(label: String, value: String, slot: Int, modifier: Modifier) {
    val colors = LocalGameColors.current
    val edge = colors.groupEdgeFor(slot)
    Column(
        modifier = modifier
            .rotate(STAT_TILTS[slot % STAT_TILTS.size])
            .drawBehind {
                val shift = Offset(2.dp.toPx(), 2.dp.toPx())
                drawRoundRect(edge, topLeft = shift, size = size, cornerRadius = CornerRadius(12.dp.toPx()))
            }
            .background(colors.cellFill, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label: $value" },
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.muted)
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
    }
}

private val STAT_TILTS = listOf(-2f, 1.5f, 1.5f, -1f)
