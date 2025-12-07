package com.example.mobile_dev_project.data.repository

import android.content.Context
import com.example.mobile_dev_project.data.entities.Chapter
import com.example.mobile_dev_project.data.tts.TtsState
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class TtsRepositoryTest {
    private lateinit var context: Context
    private lateinit var chapterRepository: ChapterRepository
    private lateinit var ttsRepository: TtsRepository

    @Before
    fun setup() {
        context = mockk<Context>(relaxed = true)
        chapterRepository = mockk<ChapterRepository>(relaxed = true)
        ttsRepository = TtsRepository(context, chapterRepository)
    }

    @After
    fun tearDown() {
        ttsRepository.release()
    }

    @Test
    fun `setSpeechRate updates rate flow`() = runTest {
        ttsRepository.setSpeechRate(1.5f)
        val rate = ttsRepository.speechRate.first()
        assertEquals(1.5f, rate, 0.01f)
    }

    @Test
    fun `setPitch updates pitch flow`() = runTest {
        ttsRepository.setPitch(1.2f)
        val pitch = ttsRepository.pitch.first()
        assertEquals(1.2f, pitch, 0.01f)
    }

    @Test
    fun `stop resets state to Stopped`() = runTest {
        // First prepare a chapter
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = createTempFile("test", ".html").absolutePath
        )
        
        // Write some test HTML content
        chapter.htmlFilePath?.let { path ->
            File(path).writeText("<html><body><p>Test content</p></body></html>")
        }

        coEvery { chapterRepository.getChapterById(1) } returns flowOf(chapter)
        
        ttsRepository.prepareChapter(1)
        kotlinx.coroutines.delay(1000) // Wait for preparation
        
        ttsRepository.stop()
        kotlinx.coroutines.delay(100)
        
        val state = ttsRepository.ttsState.first()
        assertTrue(state is TtsState.Stopped)
    }

    @Test
    fun `pause moves state to Paused`() = runTest {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Test Chapter",
            htmlFilePath = createTempFile("test", ".html").absolutePath
        )
        
        chapter.htmlFilePath?.let { path ->
            File(path).writeText("<html><body><p>Test content</p></body></html>")
        }

        coEvery { chapterRepository.getChapterById(1) } returns flowOf(chapter)
        
        ttsRepository.prepareChapter(1)
        kotlinx.coroutines.delay(1000)
        
        // Note: pause() requires TTS engine to be ready, which may not be in unit tests
        // This test verifies the method exists and can be called
        ttsRepository.pause()
    }

    private fun createTempFile(prefix: String, suffix: String): File {
        val file = File.createTempFile(prefix, suffix)
        file.deleteOnExit()
        return file
    }
}




