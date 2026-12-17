package foursite.app

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The player's accessibility and theme choices (FR-19, FR-20). They stay on the phone and are kept between visits.
 *
 * TalkBack and text size belong to the phone, not the app, so they aren't here: FourSite follows
 * them. [largeLetters] is null until the player chooses, and until then it follows the phone's text
 * size. Motion also turns off when the phone's own animations are off.
 */
data class Settings(
    val largeLetters: Boolean? = null,
    val highContrast: Boolean = false,
    val groupSymbols: Boolean = false,
    val reduceMotion: Boolean = false,
    val hideTimer: Boolean = false,
    val vibration: Boolean = true,
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
) {
    /** Large letters as the player sees them: their choice, or the phone's text size if they haven't chosen. */
    fun largeLettersFor(fontScale: Float): Boolean = largeLetters ?: (fontScale >= LARGE_TEXT_SCALE)

    companion object {
        /** From this text size up, the grid starts with large letters until the player says otherwise. */
        const val LARGE_TEXT_SCALE = 1.3f
    }
}

/** Light or dark. Both are warm; the phone's own setting decides until the player picks one. */
enum class ThemeChoice {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    /** Whether to draw the dark theme, given the phone's own light or dark setting. */
    fun isDark(phoneIsDark: Boolean): Boolean = when (this) {
        SYSTEM -> phoneIsDark
        LIGHT -> false
        DARK -> true
    }
}

/** Where [Settings] are kept. */
interface SettingsStore {
    val settings: StateFlow<Settings>
    fun update(change: (Settings) -> Settings)

    /** Kept in the app's own preferences on the phone. */
    class OnPhone(private val prefs: SharedPreferences) : SettingsStore {
        private val state = MutableStateFlow(read())
        override val settings: StateFlow<Settings> = state.asStateFlow()

        override fun update(change: (Settings) -> Settings) {
            val next = change(state.value)
            state.value = next
            prefs.edit().apply {
                if (next.largeLetters == null) remove(LARGE) else putBoolean(LARGE, next.largeLetters)
                putBoolean(CONTRAST, next.highContrast)
                putBoolean(SYMBOLS, next.groupSymbols)
                putBoolean(MOTION, next.reduceMotion)
                putBoolean(TIMER, next.hideTimer)
                putBoolean(VIBRATION, next.vibration)
                putString(THEME, next.theme.name)
            }.apply()
        }

        private fun read() = Settings(
            largeLetters = if (prefs.contains(LARGE)) prefs.getBoolean(LARGE, false) else null,
            highContrast = prefs.getBoolean(CONTRAST, false),
            groupSymbols = prefs.getBoolean(SYMBOLS, false),
            reduceMotion = prefs.getBoolean(MOTION, false),
            hideTimer = prefs.getBoolean(TIMER, false),
            vibration = prefs.getBoolean(VIBRATION, true),
            theme = ThemeChoice.entries.firstOrNull { it.name == prefs.getString(THEME, null) } ?: ThemeChoice.SYSTEM,
        )

        companion object {
            fun from(context: Context) = OnPhone(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
            private const val LARGE = "large_letters"
            private const val CONTRAST = "high_contrast"
            private const val SYMBOLS = "group_symbols"
            private const val MOTION = "reduce_motion"
            private const val TIMER = "hide_timer"
            private const val VIBRATION = "vibration"
            private const val THEME = "theme"
        }
    }

    /** Kept in memory only, for tests. */
    class InMemory(start: Settings = Settings()) : SettingsStore {
        private val state = MutableStateFlow(start)
        override val settings: StateFlow<Settings> = state.asStateFlow()
        override fun update(change: (Settings) -> Settings) {
            state.value = change(state.value)
        }
    }
}
