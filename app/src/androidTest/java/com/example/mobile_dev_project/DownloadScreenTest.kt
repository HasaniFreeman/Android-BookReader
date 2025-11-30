package com.example.mobile_dev_project

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.testutil.TestEnvironment
import com.example.mobile_dev_project.testutil.createTestEnvironment
import com.example.mobile_dev_project.ui.screens.download.DownloadScreen
import com.example.mobile_dev_project.ui.theme.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DownloadScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var env: TestEnvironment

    @Before
    fun setup() {
        env = createTestEnvironment(composeRule.activity)
    }

    private fun setContent(onNavigateBack: () -> Unit = {}) {
        composeRule.setContent {
            AppTheme {
                DownloadScreen(
                    viewModel = env.viewModel,
                    onNavigateBack = onNavigateBack
                )
            }
        }
    }

    @Test
    fun rendersInputAndButton() {
        setContent()
        composeRule.onNodeWithText("Download Book").assertIsDisplayed()
        composeRule.onNodeWithText("Enter Book ZIP URL").assertIsDisplayed()
        composeRule.onNodeWithText("Download").assertIsDisplayed()
    }

    @Test
    fun showsErrorMessageWhenPresent() {
        composeRule.runOnUiThread {
            env.viewModel.downloadMessage = "ERROR: Download failed"
        }
        setContent()
        composeRule.onNodeWithText("ERROR: Download failed").assertIsDisplayed()
    }

    @Test
    fun showsProgressWhileDownloading() {
        composeRule.runOnUiThread {
            env.viewModel.isDownloading = true
        }
        setContent()
        composeRule.onNodeWithText("Downloading...").assertIsDisplayed()
        composeRule.runOnUiThread { env.viewModel.isDownloading = false }
    }

    @Test
    fun showsUnzipStatusMessage() {
        composeRule.runOnUiThread {
            env.viewModel.unzipMessage = "Unzipping files..."
        }
        setContent()
        composeRule.onNodeWithText("Unzipping files...").assertIsDisplayed()
        composeRule.runOnUiThread { env.viewModel.unzipMessage = "" }
    }

    @Test
    fun backButtonDisabledDuringWork() {
        composeRule.runOnUiThread {
            env.viewModel.isDownloading = true
        }
        var backPressed = false
        setContent { backPressed = true }
        composeRule.onNodeWithText("Back").assertIsNotEnabled()
        composeRule.runOnUiThread {
            env.viewModel.isDownloading = false
            env.viewModel.isUnzipping = true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Back").assertIsNotEnabled()
        composeRule.runOnUiThread { env.viewModel.isUnzipping = false }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.waitForIdle()
        assertTrue(backPressed)
    }

    @Test
    fun successMessageDisplayed() {
        composeRule.runOnUiThread {
            env.viewModel.downloadMessage = "Step 4/4: ✓ Complete!"
        }
        setContent()
        composeRule.onNodeWithText("Step 4/4: ✓ Complete!").assertIsDisplayed()
    }
}
