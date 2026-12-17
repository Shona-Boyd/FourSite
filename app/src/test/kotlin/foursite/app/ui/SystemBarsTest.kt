package foursite.app.ui

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import foursite.app.GameViewModel
import foursite.app.MainActivity
import foursite.app.R
import foursite.app.ScreenState
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * The paper runs behind the phone's status bar and button bar, but nothing you read or tap may sit
 * under them. These tests give the app a status bar and a three-button bar, then check that each
 * screen's scrolling area stops at both, with larger letters on too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h800dp")
class SystemBarsTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private lateinit var viewModel: GameViewModel

    @Before
    fun openApp() {
        rule.waitForIdle()
        viewModel = ViewModelProvider(rule.activity)[GameViewModel::class.java]
        val deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS
        while (viewModel.state.value is ScreenState.Loading && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
            ShadowLooper.idleMainLooper()
        }
        rule.waitForIdle()
        assertTrue("The pack didn't open", viewModel.state.value is ScreenState.Pack)
        giveThePhoneSystemBars()
    }

    @Test
    fun packScreenStaysClearOfTheBars() {
        assertClearOfBars("pack screen")
    }

    @Test
    fun findScreenStaysClearOfTheBars() {
        openFirstPuzzle()
        assertClearOfBars("find screen")
        assertLinkClearOfBars("find screen")
    }

    @Test
    fun largeLettersStayClearOfTheBars() {
        rule.onNode(hasContentDescription(string(R.string.menu_button))).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(string(R.string.menu_accessibility)).performClick()
        rule.waitForIdle()
        assertClearOfBars("accessibility page")
        rule.onNodeWithText(string(R.string.a11y_large_title)).performClick()
        rule.onNodeWithText(string(R.string.a11y_done)).performScrollTo().performClick()
        rule.waitForIdle()
        openFirstPuzzle()
        rule.onNodeWithText(string(R.string.grid_large_note)).assertExists()
        assertClearOfBars("find screen with large letters")
        assertLinkClearOfBars("find screen with large letters")
    }

    @Test
    fun sortAndResultsStayClearOfTheBars() {
        openFirstPuzzle()
        rule.runOnIdle {
            playing().puzzle.placements.forEach { viewModel.onTap(it.start); viewModel.onTap(it.cells.last()) }
        }
        assertClearOfBars("sort screen")
        assertLinkClearOfBars("sort screen")
        rule.runOnIdle {
            playing().puzzle.groups.forEach { group ->
                viewModel.onClearPicks()
                group.words.forEach(viewModel::onPickWord)
                viewModel.onCheckGroup()
            }
        }
        assertClearOfBars("results screen")
        assertLinkClearOfBars("results screen")
    }

    private fun giveThePhoneSystemBars() {
        val density = rule.activity.resources.displayMetrics.density
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, (STATUS_BAR_DP * density).toInt(), 0, 0))
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (BUTTON_BAR_DP * density).toInt()))
            .build()
        // The first round lets any opening animation finish, since a layout during one can bring
        // Robolectric's empty insets back. The second round then stays.
        repeat(2) {
            rule.waitForIdle()
            rule.runOnUiThread {
                ViewCompat.dispatchApplyWindowInsets(rule.activity.window.decorView, insets)
            }
            rule.waitForIdle()
        }
    }

    /** The scrolling area starts below the status bar and ends above the button bar. */
    private fun assertClearOfBars(screen: String) {
        // Robolectric hands the app its own empty insets again after a new screen lays out, which
        // a real phone never does, so the bars go back on before each measurement.
        giveThePhoneSystemBars()
        val density = rule.activity.resources.displayMetrics.density
        val screenHeight = rule.onRoot().fetchSemanticsNode().size.height / density
        val page = rule.onNodeWithTag(PAGE_SCROLL_TAG).fetchSemanticsNode().boundsInRoot
        val top = page.top / density
        val bottom = page.bottom / density
        assertTrue(
            "$screen: the page starts at ${"%.0f".format(top)} dp, under the $STATUS_BAR_DP dp status bar",
            top >= STATUS_BAR_DP - 1,
        )
        assertTrue(
            "$screen: the page ends at ${"%.0f".format(bottom)} dp, but the button bar starts at " +
                "${"%.0f".format(screenHeight - BUTTON_BAR_DP)} dp",
            bottom <= screenHeight - BUTTON_BAR_DP + 1,
        )
    }

    /** Scrolled to, the All puzzles link sits fully above the button bar. */
    private fun assertLinkClearOfBars(screen: String) {
        giveThePhoneSystemBars()
        val density = rule.activity.resources.displayMetrics.density
        val screenHeight = rule.onRoot().fetchSemanticsNode().size.height / density
        val link = rule.onNodeWithText(string(R.string.all_puzzles)).performScrollTo().fetchSemanticsNode().boundsInRoot
        val bottom = link.bottom / density
        assertTrue(
            "$screen: All puzzles ends at ${"%.0f".format(bottom)} dp, under the button bar at " +
                "${"%.0f".format(screenHeight - BUTTON_BAR_DP)} dp",
            bottom <= screenHeight - BUTTON_BAR_DP + 1,
        )
    }

    private fun openFirstPuzzle() {
        rule.runOnIdle { viewModel.onOpenPuzzle(0) }
        rule.waitForIdle()
        assertTrue("The first puzzle didn't open", viewModel.state.value is ScreenState.Playing)
    }

    private fun playing() = viewModel.state.value as ScreenState.Playing

    private fun string(id: Int) = rule.activity.getString(id)

    private companion object {
        const val LOAD_TIMEOUT_MS = 10_000L
        const val STATUS_BAR_DP = 24f
        const val BUTTON_BAR_DP = 48f
    }
}
