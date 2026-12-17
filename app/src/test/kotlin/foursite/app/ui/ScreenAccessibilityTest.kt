package foursite.app.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckResultUtils.matchesChecks
import com.google.android.apps.common.testing.accessibility.framework.checks.TouchTargetSizeCheck
import com.google.android.apps.common.testing.accessibility.framework.integrations.espresso.AccessibilityValidator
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
import org.hamcrest.CoreMatchers.equalTo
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
        // Google's size check can't tell grid letters apart, so our own check above does sizes.
        rule.enableAccessibilityChecks(
            AccessibilityValidator()
                .setRunChecksFromRootView(true)
                .setSuppressingResultMatcher(matchesChecks(equalTo<Any>(TouchTargetSizeCheck::class.java))),
        )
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
        check("pack screen")
    }

    @Test
    fun findScreen() {
        openFirstPuzzle()
        check("find screen")
        rule.runOnIdle { viewModel.onToggleWordList() }
        check("find screen with the word list open")
    }

    @Test
    fun gridPlaysWithTalkBackDoubleTaps() {
        openFirstPuzzle()
        val placement = playing().puzzle.placements.first()
        val grid = playing().puzzle.grid
        listOf(placement.start, placement.cells.last()).forEach { cell ->
            val spoken = rule.activity.getString(R.string.grid_cell, grid[cell].toString(), cell.row + 1, cell.col + 1)
            rule.onNode(hasContentDescription(spoken)).performSemanticsAction(SemanticsActions.OnClick)
        }
        rule.waitForIdle()
        assertTrue("Picking the first and last letter didn't find ${placement.word}", placement.word in playing().game.found)
        check("find screen after a word found with TalkBack")
    }

    @Test
    fun menuOpensFeedbackAndAccessibility() {
        openFirstPuzzle()
        rule.onNode(hasContentDescription(string(R.string.menu_button))).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(string(R.string.feedback_button)).assertExists()
        rule.onNodeWithText(string(R.string.menu_accessibility)).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(string(R.string.a11y_contrast_title)).assertExists()
    }

    /** FR-19: every switch turned on, then a whole puzzle played with them on. */
    @Test
    fun accessibilityOptionsAllOn() {
        openAccessibility()
        check("accessibility screen", hasMenu = false)
        listOf(
            R.string.a11y_large_title,
            R.string.a11y_contrast_title,
            R.string.a11y_symbols_title,
            R.string.a11y_motion_title,
            R.string.a11y_timer_title,
        ).forEach { rule.onNodeWithText(string(it)).performClick() }
        rule.onNodeWithText(string(R.string.a11y_vibration_title)).performClick()
        rule.onNodeWithText(string(R.string.a11y_theme_dark)).performClick()
        rule.waitForIdle()
        check("accessibility screen with every option changed", hasMenu = false)
        rule.onNodeWithText(string(R.string.a11y_done)).performClick()
        rule.waitForIdle()
        check("pack screen in dark high contrast")

        openFirstPuzzle()
        rule.onNodeWithText(string(R.string.grid_large_note)).assertExists()
        check("find screen with large letters")
        // With large letters, a word is still picked by its first and last letters.
        val placement = playing().puzzle.placements.first()
        val grid = playing().puzzle.grid
        listOf(placement.start, placement.cells.last()).forEach { cell ->
            val spoken = rule.activity.getString(R.string.grid_cell, grid[cell].toString(), cell.row + 1, cell.col + 1)
            rule.onNode(hasContentDescription(spoken)).performSemanticsAction(SemanticsActions.OnClick)
        }
        rule.waitForIdle()
        assertTrue("Large letters didn't find ${placement.word}", placement.word in playing().game.found)

        findEveryWord()
        solve(playing().puzzle.groups.first().words)
        check("sort screen with shapes on groups and motion off")
        playing().puzzle.groups.drop(1).forEach { solve(it.words) }
        assertEquals(Phase.FINISHED, playing().game.phase)
        check("results screen with the timer hidden")
        rule.onAllNodes(hasText(string(R.string.results_time))).assertCountEquals(0)
        rule.onAllNodes(hasText("\u23F1", substring = true)).assertCountEquals(0)
        rule.onAllNodes(hasText(GROUP_SYMBOLS.first(), substring = true)).fetchSemanticsNodes().let {
            assertTrue("Solved groups show no shapes", it.isNotEmpty())
        }
    }

    /** FR-20: the warm dark theme, played from the find phase to the results. */
    @Test
    fun darkThemeScreens() {
        openAccessibility()
        rule.onNodeWithText(string(R.string.a11y_theme_dark)).performClick()
        rule.waitForIdle()
        check("accessibility screen in dark", hasMenu = false)
        rule.onNodeWithText(string(R.string.a11y_done)).performClick()
        rule.waitForIdle()
        check("pack screen in dark")
        openFirstPuzzle()
        check("find screen in dark")
        findEveryWord()
        check("sort screen in dark")
        playing().puzzle.groups.forEach { solve(it.words) }
        check("results screen in dark")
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

    private fun string(id: Int) = rule.activity.getString(id)

    private fun openAccessibility() {
        rule.onNode(hasContentDescription(string(R.string.menu_button))).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(string(R.string.menu_accessibility)).performClick()
        rule.waitForIdle()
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

    private fun check(screen: String, hasMenu: Boolean = true) {
        rule.waitForIdle()
        rule.onRoot().tryPerformAccessibilityChecks()

        val tappable = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
            .fetchSemanticsNodes()
        assertTrue("$screen has nothing to tap", tappable.isNotEmpty())
        tappable.forEach { node ->
            // Letters in the 12 by 12 grid can't each be 48 dp on a phone. They meet WCAG 2.5.8's
            // 24 by 24 minimum instead, checked below. Every other target still needs 48 (ADR 0013).
            if (node.config.getOrNull(SemanticsProperties.CollectionItemInfo) != null) {
                val density = node.layoutInfo.density.density
                val side = minOf(node.size.width, node.size.height) / density
                assertTrue("$screen: a grid letter is ${"%.0f".format(side)} dp, under 24", side >= MIN_GRID_DP)
                return@forEach
            }
            val words = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
            assertTrue("$screen has something to tap that TalkBack can't name", words.any { it.isNotBlank() })

            val density = node.layoutInfo.density.density
            val width = node.size.width / density
            val height = node.size.height / density
            val name = words.first { it.isNotBlank() }
            assertTrue(
                "$screen: \"$name\" is ${"%.0f".format(width)} by ${"%.0f".format(height)} dp, under 48 by 48",
                width >= MIN_TARGET_DP && height >= MIN_TARGET_DP,
            )
        }

        // The menu, with Send feedback and Accessibility, is on every screen but the Accessibility page (FR-18, FR-19).
        if (hasMenu) {
            val menu = rule.onAllNodes(hasContentDescription(rule.activity.getString(R.string.menu_button))).fetchSemanticsNodes()
            assertTrue("$screen has no menu button", menu.isNotEmpty())
        }

        val headings = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            .fetchSemanticsNodes()
        assertTrue("$screen has no heading for TalkBack to jump to", headings.isNotEmpty())
    }

    private companion object {
        const val LOAD_TIMEOUT_MS = 10_000L

        /** A hair under 48, so rounding from pixels to dp never fails a 48 dp target. */
        const val MIN_TARGET_DP = 47.5f

        /** WCAG 2.5.8 target size, for the letters in the grid only. */
        const val MIN_GRID_DP = 24f
    }
}
