package foursite.app.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.lifecycle.ViewModelProvider
import foursite.app.GameViewModel
import foursite.app.MainActivity
import foursite.app.PuzzleLibrary
import foursite.app.R
import foursite.app.ScreenState
import foursite.core.Phase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * Accessibility is a requirement on every screen (NFR-6, NFR-9). These tests open the real app,
 * play the bundled sample puzzle from start to finish, and check each screen on the way:
 *
 * - Google's Accessibility Test Framework, the same checks as the Play Console's pre-launch report.
 * - Everything you can tap says what it is to TalkBack and is at least 48 by 48 dp.
 * - Each screen has a heading, so TalkBack can jump to it.
 *
 * The screen is tall so nothing is scrolled out of view while the checks measure it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp")
class ScreenAccessibilityTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private lateinit var viewModel: GameViewModel

    @Before
    fun startPuzzle() {
        rule.enableAccessibilityChecks()
        rule.waitForIdle()
        viewModel = ViewModelProvider(rule.activity)[GameViewModel::class.java]
        // The puzzle loads on a background thread and lands on the main thread. Robolectric only
        // runs main-thread work when asked, so this waits by hand and runs it.
        val deadline = System.currentTimeMillis() + LOAD_TIMEOUT_MS
        while (viewModel.state.value is ScreenState.Loading && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
            ShadowLooper.idleMainLooper()
        }
        rule.waitForIdle()
        val bundled = PuzzleLibrary(rule.activity.assets).names()
        assertTrue("The pack didn't open. Bundled puzzles: $bundled", viewModel.state.value is ScreenState.Pack)
    }

    private fun openFirstPuzzle() {
        rule.runOnIdle { viewModel.onOpenPuzzle(0) }
        rule.waitForIdle()
        assertTrue("The first puzzle didn't open", viewModel.state.value is ScreenState.Playing)
    }

    @Test
    fun packScreen() {
        check("pack screen", hasFeedback = false)
    }

    @Test
    fun findScreen() {
        openFirstPuzzle()
        check("find screen")
        rule.runOnIdle { viewModel.onToggleWordList() }
        check("find screen with the word list open")
    }

    @Test
    fun sortScreen() {
        openFirstPuzzle()
        findEveryWord()
        assertEquals(Phase.SORT, playing().game.phase)
        check("sort screen")

        val first = playing().puzzle.groups.first()
        solve(first.words)
        rule.runOnIdle {
            viewModel.onSortHint()
            playing().tiles.take(2).forEach(viewModel::onPickWord)
        }
        check("sort screen with a solved group, a hint, and two picked tiles")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun sortScreenWithLargeText() {
        openFirstPuzzle()
        findEveryWord()
        rule.runOnIdle { playing().tiles.take(2).forEach(viewModel::onPickWord) }
        check("sort screen at 200% text size")
    }

    @Test
    fun resultsScreen() {
        openFirstPuzzle()
        findEveryWord()
        playing().puzzle.groups.forEach { solve(it.words) }
        assertEquals(Phase.FINISHED, playing().game.phase)
        check("results screen")
    }

    private fun playing() = viewModel.state.value as ScreenState.Playing

    private fun findEveryWord() = rule.runOnIdle {
        playing().puzzle.placements.forEach { placement ->
            viewModel.onTap(placement.start)
            viewModel.onTap(placement.cells.last())
        }
    }

    private fun solve(words: List<String>) = rule.runOnIdle {
        viewModel.onClearPicks()
        words.forEach(viewModel::onPickWord)
        viewModel.onCheckGroup()
    }

    private fun check(screen: String, hasFeedback: Boolean = true) {
        rule.waitForIdle()
        rule.onRoot().tryPerformAccessibilityChecks()

        val tappable = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
            .fetchSemanticsNodes()
        assertTrue("$screen has nothing to tap", tappable.isNotEmpty())
        tappable.forEach { node ->
            val words = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
            assertTrue("$screen has something to tap that TalkBack can't name", words.any { it.isNotBlank() })

            val density = node.layoutInfo.density.density
            val width = node.boundsInRoot.width / density
            val height = node.boundsInRoot.height / density
            val name = words.first { it.isNotBlank() }
            assertTrue(
                "$screen: \"$name\" is ${"%.0f".format(width)} by ${"%.0f".format(height)} dp, under 48 by 48",
                width >= MIN_TARGET_DP && height >= MIN_TARGET_DP,
            )
        }

        // Testers can send feedback from every screen (FR-18).
        if (hasFeedback) {
            val feedback = rule.onAllNodes(hasText(rule.activity.getString(R.string.feedback_button))).fetchSemanticsNodes()
            assertTrue("$screen has no Send feedback button", feedback.isNotEmpty())
        }

        val headings = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .fetchSemanticsNodes()
        assertTrue("$screen has no heading for TalkBack to jump to", headings.isNotEmpty())
    }

    private companion object {
        const val LOAD_TIMEOUT_MS = 10_000L

        /** A hair under 48, so rounding from pixels to dp never fails a 48 dp target. */
        const val MIN_TARGET_DP = 47.5f
    }
}
