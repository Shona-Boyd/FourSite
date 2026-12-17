package foursite.app

import foursite.core.Phase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.shadows.ShadowLooper

/**
 * WP-14 and WP-15: the app opens on the pack, saves a puzzle in progress, picks it back up where
 * the player left it, and doesn't count time with the app in the background.
 */
@RunWith(RobolectricTestRunner::class)
class ProgressViewModelTest {
    private val app = RuntimeEnvironment.getApplication()
    private var now = 1_000_000L

    private fun viewModel(store: ProgressStore): GameViewModel {
        val model = GameViewModel(PuzzleLibrary(app.assets), store = store, clock = { now })
        val deadline = System.currentTimeMillis() + 10_000
        while (model.state.value is ScreenState.Loading && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
            ShadowLooper.idleMainLooper()
        }
        ShadowLooper.idleMainLooper()
        return model
    }

    private fun GameViewModel.playing() = state.value as ScreenState.Playing

    private fun GameViewModel.findFirstWords(count: Int) {
        playing().puzzle.placements.take(count).forEach { placement ->
            onTap(placement.start)
            onTap(placement.cells.last())
        }
    }

    private fun waitForWrite(store: ProgressStore, puzzleId: String, found: Int) {
        val deadline = System.currentTimeMillis() + 10_000
        while (store.read().record(puzzleId).game?.found?.size != found && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
            ShadowLooper.idleMainLooper()
        }
    }

    @Test
    fun opensOnThePackWithTheFirstPuzzleOpen() {
        val model = viewModel(ProgressStore.InMemory())
        val pack = model.state.value as ScreenState.Pack
        assertTrue(pack.entries.isNotEmpty())
        assertEquals(PuzzleStatus.New, pack.entries.first().status)
    }

    @Test
    fun picksUpWhereThePlayerLeftOff() {
        val store = ProgressStore.InFile(app.filesDir.resolve("progress-test.json"))
        val first = viewModel(store)
        first.onOpenPuzzle(0)
        first.findFirstWords(3)
        val id = first.playing().puzzle.id
        now += 90_000
        first.onBackToPack()
        waitForWrite(store, id, found = 3)
        assertEquals(PuzzleStatus.InProgress, (first.state.value as ScreenState.Pack).entries.first().status)

        // A fresh start, like reopening the app.
        val second = viewModel(store)
        second.onOpenPuzzle(0)
        assertEquals(3, second.playing().game.found.size)
        assertEquals(Phase.FIND, second.playing().game.phase)
        assertEquals(90_000L, now - second.playing().startedAt)
    }

    @Test
    fun timeInTheBackgroundDoesNotCount() {
        val store = ProgressStore.InMemory()
        val model = viewModel(store)
        model.onOpenPuzzle(0)
        now += 30_000
        model.onPause()
        now += 600_000
        model.onResume()
        now += 10_000
        assertEquals(40_000L, now - model.playing().startedAt)
    }

    @Test
    fun finishingRecordsTheBestScore() {
        val store = ProgressStore.InMemory()
        val model = viewModel(store)
        model.onOpenPuzzle(0)
        model.findFirstWords(model.playing().puzzle.placements.size)
        model.playing().puzzle.groups.forEach { group ->
            model.onClearPicks()
            group.words.forEach(model::onPickWord)
            model.onCheckGroup()
        }
        assertEquals(Phase.FINISHED, model.playing().game.phase)
        model.onBackToPack()
        val status = (model.state.value as ScreenState.Pack).entries.first().status
        assertEquals(PuzzleStatus.Finished(100), status)
    }
}
