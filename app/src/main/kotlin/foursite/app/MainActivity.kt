package foursite.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
        setContent {
            FourSiteTheme {
                val gameViewModel = viewModel {
                    GameViewModel(
                        library = PuzzleLibrary(applicationContext.assets),
                        store = ProgressStore.InFile(applicationContext.filesDir.resolve("progress.json")),
                    )
                }
                GameScreen(gameViewModel)
            }
        }
    }
}
