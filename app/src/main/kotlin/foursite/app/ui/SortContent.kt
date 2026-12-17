package foursite.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import foursite.app.LineSet
import foursite.app.R
import foursite.app.ScreenState
import foursite.app.SortFeedback
import foursite.app.lineSet
import foursite.core.Group
import foursite.core.Hint

/** What the sort screen's buttons and tiles do. */
class SortActions(
    val onPick: (String) -> Unit,
    val onCheck: () -> Unit,
    val onShuffle: () -> Unit,
    val onHint: () -> Unit,
    val onClear: () -> Unit,
)

/**
 * The sort phase (WP-11, WP-12): the 16 found words as tiles, solved groups as tilted cards, and a
 * sticker after each correct group. Cards take their color from the order they were solved, never
 * from difficulty (NFR-7), and each one names its category (NFR-6).
 */
@Composable
internal fun SortContent(state: ScreenState.Playing, actions: SortActions) {
    val game = state.game
    val groupCount = game.puzzle.groups.size
    Header(title = state.puzzle.title, greeting = stringResource(R.string.sort_greeting))
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val left = groupCount - game.solved.size
            CountLine(
                done = game.solved.size,
                doneLabel = stringResource(R.string.sorted_label),
                left = left,
                spoken = stringResource(R.string.sort_count, game.solved.size, left),
            )
            Score(points = game.score)
        }
        game.solved.forEachIndexed { index, group -> GroupCard(group = group, slot = index) }
        TileGrid(words = state.tiles, picked = state.picked, onPick = actions.onPick)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 24.dp)
                .padding(horizontal = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            when (val feedback = state.sortFeedback) {
                is SortFeedback.Solved -> Sticker(feedback, feedback.lineSet(groupCount))
                SortFeedback.Wrong -> Plain(stringResource(R.string.sort_wrong))
                SortFeedback.AlreadyTried -> Plain(stringResource(R.string.sort_already_tried))
                null -> Plain(stringResource(R.string.sort_start))
            }
        }
        state.sortHint?.let { HintCard(it) }
        SortButtons(pickedCount = state.picked.size, actions = actions)
    }
}

@Composable
private fun Plain(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = LocalGameColors.current.muted)
}

/** A solved group: its category and words on a tilted card in its solve-order color. */
@Composable
internal fun GroupCard(group: Group, slot: Int, compact: Boolean = false) {
    val colors = LocalGameColors.current
    val edge = colors.groupEdgeFor(slot)
    val words = group.words.joinToString("  ·  ")
    val spoken = stringResource(R.string.sort_group_solved, group.category, group.words.joinToString(", "))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .rotate(CARD_TILTS[slot % CARD_TILTS.size])
            .drawBehind {
                val shift = Offset(2.dp.toPx(), 3.dp.toPx())
                drawRoundRect(edge, topLeft = shift, size = size, cornerRadius = CornerRadius(14.dp.toPx()))
            }
            .background(colors.groupCardFor(slot), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 12.dp)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val symbol = if (LocalUiSettings.current.groupSymbols) groupSymbolFor(slot) + "  " else ""
        Text(
            text = symbol + group.category,
            style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = words,
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
    }
}

/** The words still to sort, four to a row. A picked tile turns dark, lifts, and tilts. */
@Composable
private fun TileGrid(words: List<String>, picked: Set<String>, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        words.chunked(TILES_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { i, word ->
                    Tile(
                        word = word,
                        picked = word in picked,
                        tilt = TILE_TILTS[i % TILE_TILTS.size],
                        onPick = { onPick(word) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(TILES_PER_ROW - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Tile(word: String, picked: Boolean, tilt: Float, onPick: () -> Unit, modifier: Modifier) {
    val colors = LocalGameColors.current
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(12.dp)
    val state = stringResource(if (picked) R.string.sort_tile_picked else R.string.sort_tile_not_picked)
    Box(
        modifier = modifier
            .offset(y = if (picked) (-3).dp else 0.dp)
            .rotate(if (picked) tilt else 0f)
            .then(
                if (picked) {
                    Modifier.drawBehind {
                        val shift = Offset(2.dp.toPx(), 3.dp.toPx())
                        drawRoundRect(accent, topLeft = shift, size = size, cornerRadius = CornerRadius(12.dp.toPx()))
                    }
                } else {
                    Modifier.shadow(elevation = 1.dp, shape = shape)
                },
            )
            .background(if (picked) colors.chip else colors.cellFill, shape)
            .toggleable(value = picked, role = Role.Checkbox, onValueChange = { onPick() })
            .semantics { stateDescription = state }
            .heightIn(min = 58.dp)
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = word,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.3.sp,
                textAlign = TextAlign.Center,
                color = if (picked) colors.onChip else MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
            overflow = TextOverflow.Clip,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 14.sp, stepSize = 0.5.sp),
        )
    }
}

/**
 * The sticker after a correct group: a dark, tilted card with a line from the right set, edged in
 * the group's color. It pops in each time a group is solved, unless motion is off (FR-19).
 */
@Composable
private fun Sticker(feedback: SortFeedback.Solved, set: LineSet) {
    val colors = LocalGameColors.current
    val lines = stringArrayResource(
        when (set) {
            LineSet.FIRST -> R.array.sort_lines_first
            LineSet.MIDDLE -> R.array.sort_lines_middle
            LineSet.LAST -> R.array.sort_lines_last
        },
    )
    val line = lines[feedback.line % lines.size]
    val edge = colors.groupEdgeFor(feedback.slot)
    val rim = colors.groupCardFor(feedback.slot)
    val motion = LocalUiSettings.current.motion
    val scale = remember(feedback) { Animatable(if (motion) 0.6f else 1f) }
    LaunchedEffect(feedback) {
        if (motion) {
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = -2f
            }
            .drawBehind {
                val shift = Offset(3.dp.toPx(), 4.dp.toPx())
                drawRoundRect(edge, topLeft = shift, size = size, cornerRadius = CornerRadius(14.dp.toPx()))
            }
            .background(colors.chip, RoundedCornerShape(14.dp))
            .border(BorderStroke(3.dp, rim), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = line,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onChip,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = (if (LocalUiSettings.current.groupSymbols) groupSymbolFor(feedback.slot) + "  " else "") +
                feedback.group.category,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onChip,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun HintCard(hint: Hint) {
    val text = when (hint) {
        is Hint.GroupWord -> stringResource(R.string.sort_hint_text, hint.word, hint.category)
        else -> stringResource(R.string.sort_hint_none)
    }
    val accent = MaterialTheme.colorScheme.primary
    val label = stringResource(R.string.sort_hint_label)
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(label) }
            append(" ")
            append(text)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxWidth()
            .rotate(-1f)
            .drawBehind {
                val shift = Offset(2.dp.toPx(), 2.dp.toPx())
                drawRoundRect(accent, topLeft = shift, size = size, cornerRadius = CornerRadius(12.dp.toPx()))
            }
            .background(LocalGameColors.current.cellFill, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun SortButtons(pickedCount: Int, actions: SortActions) {
    val ready = pickedCount == TILES_PER_ROW
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = actions.onCheck,
            enabled = ready,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = LocalGameColors.current.cellFill.copy(alpha = 0.6f),
                disabledContentColor = LocalGameColors.current.muted,
            ),
        ) {
            Text(
                text = if (ready) {
                    stringResource(R.string.sort_check)
                } else {
                    val more = TILES_PER_ROW - pickedCount
                    pluralStringResource(R.plurals.sort_pick_more, more, more)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton(stringResource(R.string.sort_shuffle), actions.onShuffle, Modifier.weight(1f))
            SmallButton(stringResource(R.string.sort_hint), actions.onHint, Modifier.weight(1f))
            SmallButton(stringResource(R.string.sort_clear), actions.onClear, Modifier.weight(1f))
        }
    }
}

@Composable
internal fun SmallButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground),
    ) {
        Text(text = label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private const val TILES_PER_ROW = 4

/** Fixed tilts, in degrees, so tiles and cards feel placed by hand. */
private val TILE_TILTS = listOf(-2f, 1.5f, -1f, 2f)
internal val CARD_TILTS = listOf(-1.5f, 1f, -0.5f, 1.5f)
