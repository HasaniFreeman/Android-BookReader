package com.example.mobile_dev_project.ui.tts

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.data.tts.TtsState
import com.example.mobile_dev_project.ui.theme.AppTheme
import com.example.mobile_dev_project.ui.viewmodel.TtsViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TtsControlBarTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var ttsRepository: TtsRepository
    private lateinit var ttsViewModel: TtsViewModel

    @Before
    fun setup() {
        ttsRepository = mockk<TtsRepository>(relaxed = true)
        every { ttsRepository.ttsState } returns MutableStateFlow(TtsState.Idle)
        every { ttsRepository.speechRate } returns MutableStateFlow(1.0f)
        every { ttsRepository.pitch } returns MutableStateFlow(1.0f)
        every { ttsRepository.highlight } returns MutableStateFlow(null)
        
        ttsViewModel = TtsViewModel(ttsRepository)
    }

    private fun setContent() {
        composeTestRule.setContent {
            AppTheme {
                TtsControlBar(viewModel = ttsViewModel)
            }
        }
    }

    @Test
    fun testTtsControlBarIsDisplayed() {
        setContent()
        composeTestRule.onNodeWithTag("tts_control_bar").assertIsDisplayed()
    }

    @Test
    fun testPlayButtonIsDisplayed() {
        setContent()
        composeTestRule.onNodeWithTag("tts_play_button").assertIsDisplayed()
    }

    @Test
    fun testPauseButtonIsDisplayed() {
        setContent()
        composeTestRule.onNodeWithTag("tts_pause_button").assertIsDisplayed()
    }

    @Test
    fun testStopButtonIsDisplayed() {
        setContent()
        composeTestRule.onNodeWithTag("tts_stop_button").assertIsDisplayed()
    }

    @Test
    fun testPlayButtonCallsViewModel() {
        setContent()
        composeTestRule.onNodeWithTag("tts_play_button").performClick()
        verify { ttsRepository.play() }
    }

    @Test
    fun testPauseButtonCallsViewModel() {
        setContent()
        composeTestRule.onNodeWithTag("tts_pause_button").performClick()
        verify { ttsRepository.pause() }
    }

    @Test
    fun testStopButtonCallsViewModel() {
        setContent()
        composeTestRule.onNodeWithTag("tts_stop_button").performClick()
        verify { ttsRepository.stop() }
    }

    @Test
    fun testRateSliderIsDisplayed() {
        setContent()
        composeTestRule.onNodeWithTag("tts_rate_slider").assertIsDisplayed()
    }

    @Test
    fun testPitchSliderIsDisplayed() {
        setContent()
        composeTestRule.onNodeWithTag("tts_pitch_slider").assertIsDisplayed()
    }

    @Test
    fun testStateLabelShowsIdle() {
        setContent()
        composeTestRule.onNodeWithText("Idle").assertIsDisplayed()
    }

    @Test
    fun testStateLabelShowsPlaying() {
        every { ttsRepository.ttsState } returns MutableStateFlow(TtsState.Playing(1, 0))
        ttsViewModel = TtsViewModel(ttsRepository)
        setContent()
        composeTestRule.onNodeWithText("Playing").assertIsDisplayed()
    }
}




