package foursite.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import foursite.app.PackEntry
import foursite.app.PuzzleStatus
import foursite.app.R
import foursite.app.ScreenState

/**
 * The pack screen (WP-15): all the puzzles in order. Finished ones show the best score, the one in
 * progress says so, and locked ones say which puzzle opens them. A first draft for Shona's markup.
 */
@Composable
internal fun PackScreen(state: ScreenState.Pack, onOpen: (Int) -> Unit) {
    val colors = LocalGameColors.current
    Page {
        Header(title = stringResource(R.string.pack_title), greeting = stringResource(R.string.pack_greeting))
        Text(
            text = pluralStringResource(R.plurals.pack_progress, state.entries.size, state.finished, state.entries.size),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.muted,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.pack_list_heading),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() },
            )
            state.entries.forEach { entry -> PackRow(entry, onOpen) }
        }
    }
}

@Composable
private fun PackRow(entry: PackEntry, onOpen: (Int) -> Unit) {
    val colors = LocalGameColors.current
    val locked = entry.status == PuzzleStatus.Locked
    val shape = RoundedCornerShape(14.dp)
    val edge = colors.groupEdgeFor(entry.index % 4)
    val spoken = spokenRow(entry)
    val title = if (locked) stringResource(R.string.pack_locked_title, entry.number - 1) else entry.title
    val status = when (val s = entry.status) {
        PuzzleStatus.Locked -> stringResource(R.string.pack_status_locked)
        PuzzleStatus.New -> stringResource(R.string.pack_status_new)
        PuzzleStatus.InProgress -> stringResource(R.string.pack_status_in_progress)
        is PuzzleStatus.Finished -> stringResource(R.string.pack_status_best, s.bestScore)
    }
    val tappable = if (locked) {
        Modifier.clearAndSetSemantics { contentDescription = spoken }
    } else {
        Modifier
            .clip(shape)
            .clickable(role = Role.Button) { onOpen(entry.index) }
            .clearAndSetSemantics { contentDescription = spoken }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .drawBehind {
                if (!locked) {
                    val shift = Offset(2.dp.toPx(), 2.dp.toPx())
                    drawRoundRect(edge, topLeft = shift, size = size, cornerRadius = CornerRadius(14.dp.toPx()))
                }
            }
            .then(if (locked) Modifier else Modifier.background(colors.cellFill, shape))
            .then(tappable)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(modifier = Modifier.widthIn(min = 28.dp)) {
            Text(
                text = entry.number.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (locked) colors.muted else MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (locked) FontWeight.Medium else FontWeight.Bold,
            color = if (locked) colors.muted else MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = status,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.muted,
        )
    }
}

@Composable
private fun spokenRow(entry: PackEntry): String = when (val s = entry.status) {
    PuzzleStatus.Locked -> stringResource(R.string.pack_spoken_locked, entry.number, entry.number - 1)
    PuzzleStatus.New -> stringResource(R.string.pack_spoken_new, entry.number, entry.title)
    PuzzleStatus.InProgress -> stringResource(R.string.pack_spoken_in_progress, entry.number, entry.title)
    is PuzzleStatus.Finished -> stringResource(R.string.pack_spoken_finished, entry.number, entry.title, s.bestScore)
}
