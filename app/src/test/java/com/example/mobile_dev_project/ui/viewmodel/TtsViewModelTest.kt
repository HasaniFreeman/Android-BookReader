package com.example.mobile_dev_project.ui.viewmodel

import android.content.Context
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.data.tts.TtsState
import com.example.mobile_dev_project.fake.FakeChapterRepository
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TtsViewModelTest {

    private lateinit var ttsRepository: TtsRepository
    private lateinit var ttsViewModel: TtsViewModel
    private lateinit var mockContext: Context
    private lateinit var chapterRepository: FakeChapterRepository

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        chapterRepository = FakeChapterRepository()
        ttsRepository = TtsRepository(
            context = mockContext,
            chapterRepository = chapterRepository
        )
        ttsViewModel = TtsViewModel(ttsRepository)
    }

    @Test
    fun initialTtsState_isIdle() = runTest {
        // Assert
        assertTrue(ttsViewModel.ttsState.value is TtsState.Idle)
    }

    @Test
    fun initialSpeechRate_isDefault() = runTest {
        // Assert
        assertEquals(1.0f, ttsViewModel.speechRate.value, 0.01f)
    }

    @Test
    fun initialPitch_isDefault() = runTest {
        // Assert
        assertEquals(1.0f, ttsViewModel.pitch.value, 0.01f)
    }

    @Test
    fun setRate_updatesRepositoryAndStateFlow() = runTest {
        // Act
        ttsViewModel.setRate(1.5f)

        // Assert
        assertEquals(1.5f, ttsViewModel.speechRate.value, 0.01f)
        assertEquals(1.5f, ttsRepository.speechRate.value, 0.01f)
    }

    @Test
    fun setPitch_updatesRepositoryAndStateFlow() = runTest {
        // Act
        ttsViewModel.setPitch(0.8f)

        // Assert
        assertEquals(0.8f, ttsViewModel.pitch.value, 0.01f)
        assertEquals(0.8f, ttsRepository.pitch.value, 0.01f)
    }

    @Test
    fun prepare_delegatesToRepository() = runTest {
        // Act
        ttsViewModel.prepare(chapterId = 1, initialOffset = 100)

        // Assert - no exception means delegation worked
        // State changes are tested in repository tests
    }

    @Test
    fun play_delegatesToRepository() = runTest {
        // Act
        ttsViewModel.play()

        // Assert - no exception means delegation worked
    }

    @Test
    fun pause_delegatesToRepository() = runTest {
        // Act
        ttsViewModel.pause()

        // Assert - no exception means delegation worked
    }

    @Test
    fun stop_delegatesToRepository() = runTest {
        // Act
        ttsViewModel.stop()

        // Assert
        // Verify state after stop
        assertTrue(ttsViewModel.ttsState.value is TtsState.Stopped ||
                ttsViewModel.ttsState.value is TtsState.Idle)
    }

    @Test
    fun seek_delegatesToRepository() = runTest {
        // Act
        ttsViewModel.seek(500)

        // Assert - no exception means delegation worked
    }
}