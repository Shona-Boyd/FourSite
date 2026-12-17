package foursite.app

import java.net.URLEncoder

/**
 * The link that opens the tester feedback form with the puzzle and the app version already filled
 * in. The form's address lives in one place, the feedback_form_url value in res/values/config.xml.
 *
 * That value is a Google Forms pre-filled link, made with "Get pre-filled link" in the form, where
 * the puzzle question is answered PUZZLE_ID and the app version question APP_VERSION. Those two
 * words are swapped for the real values here, so no form field ids live in the code.
 */
object FeedbackLink {
    const val PUZZLE_TOKEN = "PUZZLE_ID"
    const val VERSION_TOKEN = "APP_VERSION"

    /** The link to open, or null while the form address is still blank. */
    fun build(template: String, puzzleId: String, version: String): String? {
        val base = template.trim()
        if (base.isEmpty()) return null
        return base
            .replace(PUZZLE_TOKEN, encode(puzzleId))
            .replace(VERSION_TOKEN, encode(version))
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
