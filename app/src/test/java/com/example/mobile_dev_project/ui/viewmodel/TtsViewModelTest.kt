package com.example.mobile_dev_project.ui.viewmodel

import com.example.mobile_dev_project.data.repository.TtsRepository
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Before
import org.junit.Test
import com.example.mobile_dev_project.data.tts.TtsState

class TtsViewModelTest {
    private lateinit var ttsRepository: TtsRepository
    private lateinit var ttsViewModel: TtsViewModel

    @Before
    fun setup() {
        ttsRepository = mockk<TtsRepository>(relaxed = true)
        
        // Mock StateFlows
        every { ttsRepository.ttsState } returns MutableStateFlow(TtsState.Idle)
        every { ttsRepository.speechRate } returns MutableStateFlow(1.0f)
        every { ttsRepository.pitch } returns MutableStateFlow(1.0f)
        every { ttsRepository.highlight } returns MutableStateFlow(null)
        
        ttsViewModel = TtsViewModel(ttsRepository)
    }

    @Test
    fun `play calls repository play`() {
        ttsViewModel.play()
        verify { ttsRepository.play() }
    }

    @Test
    fun `pause calls repository pause`() {
        ttsViewModel.pause()
        verify { ttsRepository.pause() }
    }

    @Test
    fun `stop calls repository stop`() {
        ttsViewModel.stop()
        verify { ttsRepository.stop() }
    }

    @Test
    fun `setRate calls repository setSpeechRate`() {
        ttsViewModel.setRate(1.5f)
        verify { ttsRepository.setSpeechRate(1.5f) }
    }

    @Test
    fun `setPitch calls repository setPitch`() {
        ttsViewModel.setPitch(1.2f)
        verify { ttsRepository.setPitch(1.2f) }
    }

    @Test
    fun `prepare calls repository prepareChapter`() {
        ttsViewModel.prepare(1, 0)
        verify { ttsRepository.prepareChapter(1, 0) }
    }

    @Test
    fun `seek calls repository seekTo`() {
        ttsViewModel.seek(100)
        verify { ttsRepository.seekTo(100) }
    }
}




