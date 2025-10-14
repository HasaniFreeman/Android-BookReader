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

/**
 * Calculate screensize for adaptive navigation
 * Edge to Edge display
 *
 * Source: Week 4 navigation labs as well as material3 window size classs
 */
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme(dynamicColor = false) { //this makes it use the new theme colours

                // Calculate the window size class for adaptive navigation
                val windowSize = calculateWindowSizeClass(this)

                Surface {
                    BookReaderNavigation(windowSize = windowSize.widthSizeClass)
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
            BookReaderNavigation()
        }
    }
}
