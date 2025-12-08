package com.example.mobile_dev_project.data.repository

import android.content.Context
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.tts.TtsState
import com.example.mobile_dev_project.fake.FakeChapterRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class TtsRepositoryTest {

    private lateinit var mockContext: Context
    private lateinit var chapterRepository: FakeChapterRepository
    private lateinit var ttsRepository: TtsRepository
    private lateinit var testHtmlFile: File

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        chapterRepository = FakeChapterRepository()

        // Create test HTML file
        testHtmlFile = File.createTempFile("tts_test", ".html")
        testHtmlFile.writeText("""
            <html>
            <body>
                <p>This is a test chapter for text-to-speech functionality.</p>
                <p>It contains multiple paragraphs of text.</p>
            </body>
            </html>
        """.trimIndent())

        // Note: TtsRepository uses TextToSpeech which requires Android framework
        // For true unit testing, we'd need to mock TextToSpeech, but this demonstrates the structure
        ttsRepository = TtsRepository(
            context = mockContext,
            chapterRepository = chapterRepository,
            defaultRate = 1.0f,
            defaultPitch = 1.0f
        )
    }

    @Test
    fun initialState_isIdle() = runTest {
        // Assert
        assertTrue(ttsRepository.ttsState.value is TtsState.Idle)
    }

    @Test
    fun speechRate_defaultValue_isOne() = runTest {
        // Assert
        assertEquals(1.0f, ttsRepository.speechRate.value, 0.01f)
    }

    @Test
    fun pitch_defaultValue_isOne() = runTest {
        // Assert
        assertEquals(1.0f, ttsRepository.pitch.value, 0.01f)
    }

    @Test
    fun setSpeechRate_updatesStateFlow() = runTest {
        // Act
        ttsRepository.setSpeechRate(1.5f)

        // Assert
        assertEquals(1.5f, ttsRepository.speechRate.value, 0.01f)
    }

    @Test
    fun setPitch_updatesStateFlow() = runTest {
        // Act
        ttsRepository.setPitch(0.8f)

        // Assert
        assertEquals(0.8f, ttsRepository.pitch.value, 0.01f)
    }

    @Test
    fun prepareChapter_withValidChapter_updatesToPreparing() = runTest {
        // Arrange
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))

        // Act
        ttsRepository.prepareChapter(1, 0)
        advanceTimeBy(500) // Allow async operations to complete

        // Assert
        val state = ttsRepository.ttsState.value
        // Should be Preparing or Paused after preparation
        assertTrue(state is TtsState.Preparing || state is TtsState.Paused)
    }

    @Test
    fun prepareChapter_withNonExistentChapter_handlesGracefully() = runTest {
        // Act
        ttsRepository.prepareChapter(999, 0)
        advanceTimeBy(500)

        // Assert
        // Should handle missing chapter without crashing
        val state = ttsRepository.ttsState.value
        assertTrue(state is TtsState.Error || state is TtsState.Preparing || state is TtsState.Paused)
    }

    @Test
    fun stop_resetsHighlight() = runTest {
        // Arrange
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test",
            htmlFilePath = testHtmlFile.absolutePath
        )
        chapterRepository.addTestChapters(listOf(chapter))
        ttsRepository.prepareChapter(1, 0)
        advanceTimeBy(500)

        // Act
        ttsRepository.stop()

        // Assert
        assertNull(ttsRepository.highlight.value)
        assertTrue(ttsRepository.ttsState.value is TtsState.Stopped)
    }

    @Test
    fun release_cleansUpResources() = runTest {
        // Act
        ttsRepository.release()

        // Assert
        assertTrue(ttsRepository.ttsState.value is TtsState.Idle)
    }
}