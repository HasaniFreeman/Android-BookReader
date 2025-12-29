package com.example.mobile_dev_project.data.entities

import org.junit.Assert.*
import org.junit.Test

class ReadingProgressTest {

    @Test
    fun `reading progress creation with all fields should work correctly`() {
        val progress = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 5,
            scrollPosition = 1500,
            lastUpdated = "2024-01-01T10:30:00"
        )

        assertEquals(1, progress.progressId)
        assertEquals(10, progress.bookId)
        assertEquals(5, progress.chapterId)
        assertEquals(1500, progress.scrollPosition)
        assertEquals("2024-01-01T10:30:00", progress.lastUpdated)
    }

    @Test
    fun `reading progress creation with auto-generated ID should work correctly`() {
        val progress = ReadingProgress(
            bookId = 20,
            chapterId = 10,
            scrollPosition = 500,
            lastUpdated = "2024-01-02T14:20:00"
        )

        assertEquals(0, progress.progressId)
        assertEquals(20, progress.bookId)
        assertEquals(10, progress.chapterId)
        assertEquals(500, progress.scrollPosition)
        assertEquals("2024-01-02T14:20:00", progress.lastUpdated)
    }

    @Test
    fun `reading progress with zero scroll position should work correctly`() {
        val progress = ReadingProgress(
            progressId = 1,
            bookId = 5,
            chapterId = 1,
            scrollPosition = 0,
            lastUpdated = "2024-01-01T08:00:00"
        )

        assertEquals(0, progress.scrollPosition)
        assertTrue(progress.scrollPosition >= 0)
    }

    @Test
    fun `reading progress with default scroll position should be zero`() {
        val progress = ReadingProgress(
            bookId = 5,
            chapterId = 1,
            lastUpdated = "2024-01-01T08:00:00"
        )

        assertEquals(0, progress.scrollPosition)
    }

    @Test
    fun `reading progress with large scroll position should work correctly`() {
        val progress = ReadingProgress(
            progressId = 1,
            bookId = 1,
            chapterId = 50,
            scrollPosition = 99999,
            lastUpdated = "2024-01-01T23:59:59"
        )

        assertEquals(99999, progress.scrollPosition)
    }

    @Test
    fun `reading progress copy should create new instance with updated scroll position`() {
        val originalProgress = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 5,
            scrollPosition = 1000,
            lastUpdated = "2024-01-01T10:00:00"
        )

        val updatedProgress = originalProgress.copy(
            scrollPosition = 2500,
            lastUpdated = "2024-01-01T11:00:00"
        )

        assertEquals(1, updatedProgress.progressId)
        assertEquals(10, updatedProgress.bookId)
        assertEquals(5, updatedProgress.chapterId)
        assertEquals(2500, updatedProgress.scrollPosition)
        assertEquals("2024-01-01T11:00:00", updatedProgress.lastUpdated)
        assertNotEquals(originalProgress.scrollPosition, updatedProgress.scrollPosition)
    }

    @Test
    fun `reading progress copy should create new instance with updated chapter`() {
        val originalProgress = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 1,
            scrollPosition = 5000,
            lastUpdated = "2024-01-01T10:00:00"
        )

        val updatedProgress = originalProgress.copy(
            chapterId = 2,
            scrollPosition = 0,
            lastUpdated = "2024-01-01T10:30:00"
        )

        assertEquals(10, updatedProgress.bookId)
        assertEquals(2, updatedProgress.chapterId)
        assertEquals(0, updatedProgress.scrollPosition)
        assertNotEquals(originalProgress.chapterId, updatedProgress.chapterId)
    }

    @Test
    fun `two reading progress with same data should be equal`() {
        val progress1 = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 5,
            scrollPosition = 1500,
            lastUpdated = "2024-01-01T10:30:00"
        )

        val progress2 = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 5,
            scrollPosition = 1500,
            lastUpdated = "2024-01-01T10:30:00"
        )

        assertEquals(progress1, progress2)
        assertEquals(progress1.hashCode(), progress2.hashCode())
    }

    @Test
    fun `two reading progress with different scroll positions should not be equal`() {
        val progress1 = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 5,
            scrollPosition = 1000,
            lastUpdated = "2024-01-01T10:00:00"
        )

        val progress2 = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 5,
            scrollPosition = 2000,
            lastUpdated = "2024-01-01T11:00:00"
        )

        assertNotEquals(progress1, progress2)
    }

    @Test
    fun `reading progress for different books should not be equal`() {
        // Arrange
        val progress1 = ReadingProgress(
            progressId = 1,
            bookId = 1,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )

        val progress2 = ReadingProgress(
            progressId = 2,
            bookId = 2,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )

        assertNotEquals(progress1, progress2)
    }

    @Test
    fun `reading progress for different chapters should not be equal`() {
        val progress1 = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 1,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )

        val progress2 = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 2,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )

        assertNotEquals(progress1, progress2)
    }

    @Test
    fun `multiple reading progress entries can exist for same book different chapters`() {
        val chapter1Progress = ReadingProgress(
            progressId = 1,
            bookId = 10,
            chapterId = 1,
            scrollPosition = 5000,
            lastUpdated = "2024-01-01T09:00:00"
        )

        val chapter2Progress = ReadingProgress(
            progressId = 2,
            bookId = 10,
            chapterId = 2,
            scrollPosition = 100,
            lastUpdated = "2024-01-01T10:00:00"
        )

        assertEquals(chapter1Progress.bookId, chapter2Progress.bookId)
        assertNotEquals(chapter1Progress.chapterId, chapter2Progress.chapterId)
        assertNotEquals(chapter1Progress, chapter2Progress)
    }
}