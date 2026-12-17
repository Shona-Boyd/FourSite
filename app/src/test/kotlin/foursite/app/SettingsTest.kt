package foursite.app

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** FR-19: accessibility choices are kept between visits, and large letters follow the phone until chosen. */
@RunWith(RobolectricTestRunner::class)
class SettingsTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test
    fun startsWithEverythingOffButVibration() {
        val settings = SettingsStore.OnPhone.from(context).settings.value
        assertEquals(Settings(), settings)
        assertNull(settings.largeLetters)
        assertTrue(settings.vibration)
    }

    @Test
    fun choicesAreKeptBetweenVisits() {
        SettingsStore.OnPhone.from(context).update {
            it.copy(largeLetters = false, highContrast = true, groupSymbols = true, reduceMotion = true, hideTimer = true, vibration = false)
        }
        val next = SettingsStore.OnPhone.from(context).settings.value
        assertEquals(
            Settings(largeLetters = false, highContrast = true, groupSymbols = true, reduceMotion = true, hideTimer = true, vibration = false),
            next,
        )
    }

    @Test
    fun largeLettersFollowThePhoneUntilChosen() {
        assertFalse(Settings().largeLettersFor(1f))
        assertTrue(Settings().largeLettersFor(1.5f))
        assertFalse(Settings(largeLetters = false).largeLettersFor(2f))
        assertTrue(Settings(largeLetters = true).largeLettersFor(1f))
    }
}
