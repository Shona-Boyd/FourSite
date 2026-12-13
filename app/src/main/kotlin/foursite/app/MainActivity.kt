package foursite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import foursite.app.ui.FourSiteTheme
import foursite.app.ui.GameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FourSiteTheme {
                val gameViewModel = viewModel { GameViewModel(PuzzleLibrary(applicationContext.assets)) }
                GameScreen(gameViewModel)
            }
        }
    }
}
