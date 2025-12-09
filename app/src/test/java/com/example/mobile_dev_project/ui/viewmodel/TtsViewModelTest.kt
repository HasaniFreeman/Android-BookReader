package com.example.mobile_dev_project.ui.viewmodel

import com.example.mobile_dev_project.MainDispatcherRule
import com.example.mobile_dev_project.data.repository.TtsRepository
import com.example.mobile_dev_project.data.tts.TtsHighlight
import com.example.mobile_dev_project.data.tts.TtsState
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TtsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var mockTtsRepository: TtsRepository
    private lateinit var viewModel: TtsViewModel

    private lateinit var ttsStateFlow: MutableStateFlow<TtsState>
    private lateinit var speechRateFlow: MutableStateFlow<Float>
    private lateinit var pitchFlow: MutableStateFlow<Float>
    private lateinit var highlightFlow: MutableStateFlow<TtsHighlight?>

    @Before
    fun setup() {
        mockTtsRepository = mockk(relaxed = true)

        ttsStateFlow = MutableStateFlow<TtsState>(TtsState.Idle)
        speechRateFlow = MutableStateFlow(1.0f)
        pitchFlow = MutableStateFlow(1.0f)
        highlightFlow = MutableStateFlow<TtsHighlight?>(null)

        every { mockTtsRepository.ttsState } returns ttsStateFlow
        every { mockTtsRepository.speechRate } returns speechRateFlow
        every { mockTtsRepository.pitch } returns pitchFlow
        every { mockTtsRepository.highlight } returns highlightFlow

        viewModel = TtsViewModel(mockTtsRepository)
    }

    @After
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `ttsState exposes repository state flow`() = runTest {
        ttsStateFlow.value = TtsState.Playing(chapterId = 1, offset = 100)

        val state = viewModel.ttsState.value

        assertTrue(state is TtsState.Playing)
        assertEquals(1, (state as TtsState.Playing).chapterId)
        assertEquals(100, state.offset)
    }

    @Test
    fun `speechRate exposes repository speech rate flow`() = runTest {
        speechRateFlow.value = 1.5f

        val rate = viewModel.speechRate.value

        assertEquals(1.5f, rate, 0.001f)
    }

    @Test
    fun `pitch exposes repository pitch flow`() = runTest {
        pitchFlow.value = 0.8f

        val pitch = viewModel.pitch.value

        assertEquals(0.8f, pitch, 0.001f)
    }

    @Test
    fun `highlight exposes repository highlight flow`() = runTest {
        val testHighlight = TtsHighlight(chapterId = 1, startIndex = 0, endIndex = 100)
        highlightFlow.value = testHighlight

        val highlight = viewModel.highlight.value

        assertNotNull(highlight)
        assertEquals(1, highlight?.chapterId)
        assertEquals(0, highlight?.startIndex)
        assertEquals(100, highlight?.endIndex)
    }

    @Test
    fun `prepare calls repository prepareChapter with default offset`() {
        viewModel.prepare(chapterId = 5)

        verify { mockTtsRepository.prepareChapter(5, 0) }
    }

    @Test
    fun `prepare calls repository prepareChapter with custom offset`() {
        viewModel.prepare(chapterId = 10, initialOffset = 500)

        verify { mockTtsRepository.prepareChapter(10, 500) }
    }

    @Test
    fun `play calls repository play`() {
        viewModel.play()

        verify { mockTtsRepository.play() }
    }

    @Test
    fun `pause calls repository pause`() {
        viewModel.pause()

        verify { mockTtsRepository.pause() }
    }

    @Test
    fun `stop calls repository stop`() {
        viewModel.stop()

        verify { mockTtsRepository.stop() }
    }

    @Test
    fun `seek calls repository seekTo`() {
        viewModel.seek(1000)

        verify { mockTtsRepository.seekTo(1000) }
    }

    @Test
    fun `setRate calls repository setSpeechRate`() {
        viewModel.setRate(1.5f)

        verify { mockTtsRepository.setSpeechRate(1.5f) }
    }

    @Test
    fun `setPitch calls repository setPitch`() {
        viewModel.setPitch(0.9f)

        verify { mockTtsRepository.setPitch(0.9f) }
    }

    @Test
    fun `multiple prepare calls with different chapters`() {
        viewModel.prepare(1)
        viewModel.prepare(2)
        viewModel.prepare(3)

        verify { mockTtsRepository.prepareChapter(1, 0) }
        verify { mockTtsRepository.prepareChapter(2, 0) }
        verify { mockTtsRepository.prepareChapter(3, 0) }
    }

    @Test
    fun `multiple play calls`() {
        viewModel.play()
        viewModel.play()

        verify(exactly = 2) { mockTtsRepository.play() }
    }

    @Test
    fun `pause and play sequence`() {
        viewModel.play()
        viewModel.pause()
        viewModel.play()

        verify(exactly = 2) { mockTtsRepository.play() }
        verify { mockTtsRepository.pause() }
    }

    @Test
    fun `stop resets playback`() {
        viewModel.play()
        viewModel.stop()

        verify { mockTtsRepository.play() }
        verify { mockTtsRepository.stop() }
    }

    @Test
    fun `seek with zero offset`() {
        viewModel.seek(0)

        verify { mockTtsRepository.seekTo(0) }
    }

    @Test
    fun `seek with large offset`() {
        viewModel.seek(99999)

        verify { mockTtsRepository.seekTo(99999) }
    }

    @Test
    fun `setRate with minimum value`() {
        viewModel.setRate(0.1f)

        verify { mockTtsRepository.setSpeechRate(0.1f) }
    }

    @Test
    fun `setRate with maximum value`() {
        viewModel.setRate(3.0f)

        verify { mockTtsRepository.setSpeechRate(3.0f) }
    }

    @Test
    fun `setPitch with minimum value`() {
        viewModel.setPitch(0.1f)

        verify { mockTtsRepository.setPitch(0.1f) }
    }

    @Test
    fun `setPitch with maximum value`() {
        viewModel.setPitch(2.0f)

        verify { mockTtsRepository.setPitch(2.0f) }
    }

    @Test
    fun `state flow updates propagate to viewModel`() = runTest {
        assertEquals(TtsState.Idle, viewModel.ttsState.value)

        ttsStateFlow.value = TtsState.Preparing
        assertEquals(TtsState.Preparing, viewModel.ttsState.value)

        ttsStateFlow.value = TtsState.Playing(1, 0)
        assertTrue(viewModel.ttsState.value is TtsState.Playing)
    }

    @Test
    fun `speechRate flow updates propagate to viewModel`() = runTest {
        assertEquals(1.0f, viewModel.speechRate.value, 0.001f)

        speechRateFlow.value = 1.2f
        assertEquals(1.2f, viewModel.speechRate.value, 0.001f)

        speechRateFlow.value = 1.8f
        assertEquals(1.8f, viewModel.speechRate.value, 0.001f)
    }

    @Test
    fun `pitch flow updates propagate to viewModel`() = runTest {
        assertEquals(1.0f, viewModel.pitch.value, 0.001f)

        pitchFlow.value = 0.8f
        assertEquals(0.8f, viewModel.pitch.value, 0.001f)

        pitchFlow.value = 1.3f
        assertEquals(1.3f, viewModel.pitch.value, 0.001f)
    }

    @Test
    fun `highlight flow updates propagate to viewModel`() = runTest {
        assertNull(viewModel.highlight.value)

        val highlight1 = TtsHighlight(1, 0, 100)
        highlightFlow.value = highlight1
        assertEquals(highlight1, viewModel.highlight.value)

        val highlight2 = TtsHighlight(1, 100, 200)
        highlightFlow.value = highlight2
        assertEquals(highlight2, viewModel.highlight.value)

        highlightFlow.value = null
        assertNull(viewModel.highlight.value)
    }

    @Test
    fun `adjusting speech rate and pitch during playback`() {
        viewModel.prepare(1)
        viewModel.setRate(1.5f)
        viewModel.setPitch(0.9f)
        viewModel.play()

        verify { mockTtsRepository.prepareChapter(1, 0) }
        verify { mockTtsRepository.setSpeechRate(1.5f) }
        verify { mockTtsRepository.setPitch(0.9f) }
        verify { mockTtsRepository.play() }
    }

    @Test
    fun `seeking during playback`() {
        viewModel.prepare(1)
        viewModel.play()
        viewModel.seek(500)
        viewModel.seek(1000)

        verify { mockTtsRepository.seekTo(500) }
        verify { mockTtsRepository.seekTo(1000) }
    }

    @Test
    fun `preparing different chapters sequentially`() {
        viewModel.prepare(1)
        viewModel.play()
        viewModel.stop()

        viewModel.prepare(2)
        viewModel.play()
        viewModel.stop()

        verify { mockTtsRepository.prepareChapter(1, 0) }
        verify { mockTtsRepository.prepareChapter(2, 0) }
        verify(exactly = 2) { mockTtsRepository.play() }
        verify(exactly = 2) { mockTtsRepository.stop() }
    }
}