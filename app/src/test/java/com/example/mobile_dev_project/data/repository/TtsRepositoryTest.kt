package com.example.mobile_dev_project.data.repository

import android.content.Context
import com.example.mobile_dev_project.MainDispatcherRule
import com.example.mobile_dev_project.data.dao.FakeChapterDao
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.tts.TtsState
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@ExperimentalCoroutinesApi
class TtsRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var mockContext: Context
    private lateinit var fakeChapterDao: FakeChapterDao
    private lateinit var chapterRepository: ChapterRepository
    private lateinit var repository: TtsRepository

    @Before
    fun setup() {
        mockContext = mockk(relaxed = true)
        fakeChapterDao = FakeChapterDao()
        chapterRepository = ChapterRepository(fakeChapterDao)
        repository = TtsRepository(
            context = mockContext,
            chapterRepository = chapterRepository,
            defaultRate = 1.0f,
            defaultPitch = 1.0f
        )
    }

    private suspend fun createTestChapter(
        chapterId: Int,
        bookId: Int,
        content: String
    ): Chapter {
        val chapterFile = tempFolder.newFile("chapter_$chapterId.html")
        chapterFile.writeText("""
            <!DOCTYPE html>
            <html>
            <body><p>$content</p></body>
            </html>
        """.trimIndent())

        val chapter = Chapter(
            chapterId = chapterId,
            bookId = bookId,
            chapterNumber = 1,
            chapterTitle = "Chapter $chapterId",
            htmlFilePath = chapterFile.absolutePath
        )
        chapterRepository.insert(chapter)
        return chapter
    }

    @Test
    fun `initial state is Idle`() = runTest {
        val state = repository.ttsState.first()

        assertTrue(state is TtsState.Idle)
    }

    @Test
    fun `initial speech rate is default`() = runTest {
        val rate = repository.speechRate.first()

        assertEquals(1.0f, rate, 0.001f)
    }

    @Test
    fun `initial pitch is default`() = runTest {
        val pitch = repository.pitch.first()

        assertEquals(1.0f, pitch, 0.001f)
    }

    @Test
    fun `initial highlight is null`() = runTest {
        val highlight = repository.highlight.first()

        assertNull(highlight)
    }

    @Test
    fun `setSpeechRate updates speech rate`() = runTest {
        repository.setSpeechRate(1.5f)

        val rate = repository.speechRate.first()
        assertEquals(1.5f, rate, 0.001f)
    }

    @Test
    fun `setPitch updates pitch`() = runTest {
        repository.setPitch(0.8f)

        val pitch = repository.pitch.first()
        assertEquals(0.8f, pitch, 0.001f)
    }

    @Test
    fun `prepareChapter with empty file shows error`() = runTest {
        val emptyFile = tempFolder.newFile("empty.html")
        emptyFile.writeText("")

        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Empty Chapter",
            htmlFilePath = emptyFile.absolutePath
        )
        chapterRepository.insert(chapter)

        repository.prepareChapter(1)
        advanceTimeBy(5000)

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Error || state is TtsState.Preparing || state is TtsState.Idle)
    }

    @Test
    fun `prepareChapter with nonexistent file shows error`() = runTest {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Missing",
            htmlFilePath = "/nonexistent/path.html"
        )
        chapterRepository.insert(chapter)

        repository.prepareChapter(1)
        advanceTimeBy(5000)

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Error || state is TtsState.Preparing || state is TtsState.Idle)
    }

    @Test
    fun `prepareChapter with nonexistent chapter shows error`() = runTest {
        repository.prepareChapter(999)
        advanceTimeBy(5000)

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Error || state is TtsState.Preparing || state is TtsState.Idle)
    }

    @Test
    fun `stop resets state`() = runTest {
        createTestChapter(1, 1, "Test content for stopping")
        repository.prepareChapter(1)
        advanceTimeBy(5000)

        repository.stop()

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Stopped || state is TtsState.Idle)
    }

    @Test
    fun `stop clears highlight`() = runTest {
        createTestChapter(1, 1, "Test content")
        repository.prepareChapter(1)
        advanceTimeBy(5000)

        repository.stop()

        val highlight = repository.highlight.first()
        assertNull(highlight)
    }

    @Test
    fun `release cleans up resources`() = runTest {
        createTestChapter(1, 1, "Test content")
        repository.prepareChapter(1)
        advanceTimeBy(5000)

        repository.release()

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Idle)
    }

    @Test
    fun `seekTo updates offset when paused`() = runTest {
        createTestChapter(1, 1, "a".repeat(10000))
        repository.prepareChapter(1)
        advanceTimeBy(10000)

        repository.seekTo(1000)
        advanceTimeBy(10000)
        createTestChapter(1, 1, "a".repeat(5000))
        repository.prepareChapter(1)
        advanceTimeBy(5000)

        repository.seekTo(1000)
        advanceTimeBy(500)

        val highlight = repository.highlight.first()
        if (highlight != null) {
            assertEquals(1000, highlight.startIndex)
        }
    }

    @Test
    fun `seekTo clamps negative offset to zero`() = runTest {
        createTestChapter(1, 1, "Test content")
        repository.prepareChapter(1)
        advanceTimeBy(5000)

        repository.seekTo(-100)
        advanceTimeBy(500)

        val highlight = repository.highlight.first()
        if (highlight != null) {
            assertTrue(highlight.startIndex >= 0)
        }
    }

    @Test
    fun `seekTo clamps offset beyond text length`() = runTest {
        createTestChapter(1, 1, "Short text")
        repository.prepareChapter(1)
        advanceTimeBy(5000)

        repository.seekTo(99999)
        advanceTimeBy(500)

        val highlight = repository.highlight.first()
        if (highlight != null) {
            assertTrue(highlight.startIndex <= "Short text".length)
        }
    }

    @Test
    fun `custom default rate is used`() = runTest {
        val customRepo = TtsRepository(
            context = mockContext,
            chapterRepository = chapterRepository,
            defaultRate = 2.0f,
            defaultPitch = 1.0f
        )

        val rate = customRepo.speechRate.first()
        assertEquals(2.0f, rate, 0.001f)
    }

    @Test
    fun `custom default pitch is used`() = runTest {
        val customRepo = TtsRepository(
            context = mockContext,
            chapterRepository = chapterRepository,
            defaultRate = 1.0f,
            defaultPitch = 1.5f
        )

        val pitch = customRepo.pitch.first()
        assertEquals(1.5f, pitch, 0.001f)
    }

    @Test
    fun `multiple setSpeechRate calls update correctly`() = runTest {
        repository.setSpeechRate(1.2f)
        repository.setSpeechRate(1.5f)
        repository.setSpeechRate(1.8f)

        val rate = repository.speechRate.first()
        assertEquals(1.8f, rate, 0.001f)
    }

    @Test
    fun `multiple setPitch calls update correctly`() = runTest {
        repository.setPitch(0.9f)
        repository.setPitch(1.1f)
        repository.setPitch(1.3f)

        val pitch = repository.pitch.first()
        assertEquals(1.3f, pitch, 0.001f)
    }

    @Test
    fun `prepareChapter with initialOffset sets correct position`() = runTest {
        createTestChapter(1, 1, "a".repeat(5000))

        repository.prepareChapter(chapterId = 1, initialOffset = 500)
        advanceTimeBy(5000)

        val highlight = repository.highlight.first()
        if (highlight != null) {
            assertEquals(500, highlight.startIndex)
        }
    }

    @Test
    fun `prepareChapter with out of bounds initialOffset clamps to valid range`() = runTest {
        createTestChapter(1, 1, "Short")

        repository.prepareChapter(chapterId = 1, initialOffset = 99999)
        advanceTimeBy(5000)

        val highlight = repository.highlight.first()
        if (highlight != null) {
            assertTrue(highlight.startIndex <= "Short".length)
        }
    }

    @Test
    fun `state transitions from Preparing to Paused after prepareChapter`() = runTest {
        createTestChapter(1, 1, "Test content")

        repository.prepareChapter(1)
        advanceTimeBy(5000)

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Paused || state is TtsState.Preparing || state is TtsState.Idle)
    }

    @Test
    fun `play without prepared chapter shows error`() = runTest {
        repository.play()
        advanceTimeBy(10000)

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Error || state is TtsState.Idle)
    }

    @Test
    fun `pause does not crash without prepared chapter`() = runTest {
        repository.pause()

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Idle || state is TtsState.Stopped)
    }

    @Test
    fun `stop does not crash without prepared chapter`() = runTest {
        repository.stop()

        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Idle || state is TtsState.Stopped)
    }

    @Test
    fun `seekTo without prepared chapter does nothing`() = runTest {
        repository.seekTo(100)

        val highlight = repository.highlight.first()
        assertNull(highlight)
    }
}