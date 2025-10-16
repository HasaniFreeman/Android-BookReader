package com.example.mobile_dev_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mobile_dev_project.ui.theme.AppTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mobile_dev_project.ui.navigation.BookReaderNavigation

import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Calculate screensize for adaptive navigation
 * Edge to Edge display
 *
 * Source: Week 4 navigation labs as well as material3 window size classs
 */
class MainActivity : ComponentActivity() {

    // Track immersive mode with a property and expose toggle
    private var isImmersiveMode: Boolean = false

    // MUST be called to update system bar immersive state
    // Toggles immersive mode (hide/show system bars) using WindowInsetsControllerCompat.
// Source: https://developer.android.com/develop/ui/views/layout/immersive

    fun setImmersiveModeCompat(enabled: Boolean) {
        val windowInsetsController =
            WindowCompat.getInsetsController(window, window.decorView)
        isImmersiveMode = enabled

        if (enabled) {
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val windowInsetsController =
            WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        // Fix: Use only WindowInsetsCompat in this listener
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, windowInsetsCompat ->
            if (windowInsetsCompat.isVisible(WindowInsetsCompat.Type.navigationBars())
                || windowInsetsCompat.isVisible(WindowInsetsCompat.Type.statusBars())
            ) {
                isImmersiveMode = false
            } else {
                isImmersiveMode = true
            }
            // Required for window insets to propagate
            ViewCompat.onApplyWindowInsets(view, windowInsetsCompat)
        }

        setContent {
            AppTheme(dynamicColor = false) {
                val windowSize = calculateWindowSizeClass(this)
                Surface {
                    BookReaderNavigation(
                        windowSize = windowSize.widthSizeClass,
                        onImmersiveModeChange = { enabled: Boolean -> setImmersiveModeCompat(enabled) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    AppTheme {
        Surface {
            BookReaderNavigation(onImmersiveModeChange = {})
        }
    }
}
