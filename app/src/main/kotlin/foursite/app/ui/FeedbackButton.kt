package foursite.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import foursite.app.FeedbackLink
import foursite.app.R

/** The quiet link at the bottom of the puzzle and finish screens. Send feedback is in the menu. */
@Composable
internal fun BottomLinks(onAllPuzzles: () -> Unit) {
    QuietLink(stringResource(R.string.all_puzzles), onAllPuzzles, Modifier.fillMaxWidth())
}

@Composable
private fun QuietLink(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textDecoration = TextDecoration.Underline,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Send feedback (FR-18): opens the tester feedback form in the browser, with the puzzle and the app
 * version filled in. It lives in the menu. While the form address is blank it says so instead of
 * opening an empty page. Returns the action to run; the caller shows [FeedbackMessage].
 */
@Composable
internal fun rememberFeedbackAction(puzzleId: String, onMessage: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val template = stringResource(R.string.feedback_form_url)
    val notReady = stringResource(R.string.feedback_not_ready)
    val noBrowser = stringResource(R.string.feedback_no_browser)
    return {
        val link = FeedbackLink.build(template, puzzleId, appVersion(context))
        if (link == null) {
            onMessage(notReady)
        } else {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
            } catch (e: ActivityNotFoundException) {
                onMessage(noBrowser)
            }
        }
    }
}

/** A short message about the feedback form, with an OK button. */
@Composable
internal fun FeedbackMessage(text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.feedback_ok)) }
        },
    )
}

private fun appVersion(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
} catch (e: Exception) {
    ""
}
