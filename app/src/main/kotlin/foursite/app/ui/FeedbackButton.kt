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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import foursite.app.FeedbackLink
import foursite.app.R

/**
 * Send feedback (FR-18): opens the tester feedback form in the browser, with the puzzle and the app
 * version filled in. It sits at the bottom of the puzzle and results screens. While the form
 * address is blank it says so instead of opening an empty page.
 */
@Composable
internal fun FeedbackButton(puzzleId: String) {
    val context = LocalContext.current
    val template = stringResource(R.string.feedback_form_url)
    val notReady = stringResource(R.string.feedback_not_ready)
    val noBrowser = stringResource(R.string.feedback_no_browser)
    var message by remember { mutableStateOf<String?>(null) }

    val open = {
        val link = FeedbackLink.build(template, puzzleId, appVersion(context))
        if (link == null) {
            message = notReady
        } else {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
            } catch (e: ActivityNotFoundException) {
                message = noBrowser
            }
        }
    }

    TextButton(
        onClick = open,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Text(
            text = stringResource(R.string.feedback_button),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textDecoration = TextDecoration.Underline,
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text(stringResource(R.string.feedback_not_ready_title)) },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { message = null }) { Text(stringResource(R.string.feedback_ok)) }
            },
        )
    }
}

private fun appVersion(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
} catch (e: Exception) {
    ""
}
