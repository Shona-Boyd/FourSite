package foursite.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import foursite.app.ui.FourSiteTheme
import foursite.app.ui.GameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The paper runs behind both system bars. Without the transparent style and the contrast
        // setting, Android paints a white band behind the button bar on some phones.
        enableEdgeToEdge(navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val settingsStore = SettingsStore.OnPhone.from(applicationContext)
        setContent {
            val settings by settingsStore.settings.collectAsStateWithLifecycle()
            val dark = settings.theme.isDark(isSystemInDarkTheme())
            // The bar icons follow the app's theme, not only the phone's, so they stay readable
            // when the player picks a theme the phone isn't using.
            LaunchedEffect(dark) {
                val bars = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            FourSiteTheme(darkTheme = dark, highContrast = settings.highContrast) {
                val gameViewModel = viewModel {
                    GameViewModel(
                        library = PuzzleLibrary(applicationContext.assets),
                        store = ProgressStore.InFile(applicationContext.filesDir.resolve("progress.json")),
                    )
                }
                GameScreen(gameViewModel, settings = settings, onChangeSettings = settingsStore::update)
            }
        }
    }
}
