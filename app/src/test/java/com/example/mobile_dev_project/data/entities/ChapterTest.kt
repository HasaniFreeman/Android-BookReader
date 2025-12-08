package com.example.mobile_dev_project.data.entities

import org.junit.Assert.*
import org.junit.Test

class ChapterTest {

    @Test
    fun `chapter creation with all fields should work correctly`() {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 10,
            chapterNumber = 5,
            chapterTitle = "Chapter Five",
            htmlFilePath = "/path/to/chapter5.html"
        )

        assertEquals(1, chapter.chapterId)
        assertEquals(10, chapter.bookId)
        assertEquals(5, chapter.chapterNumber)
        assertEquals("Chapter Five", chapter.chapterTitle)
        assertEquals("/path/to/chapter5.html", chapter.htmlFilePath)
    }

    @Test
    fun `chapter creation with auto-generated ID should work correctly`() {
        val chapter = Chapter(
            bookId = 20,
            chapterNumber = 1,
            chapterTitle = "Introduction",
            htmlFilePath = "/path/to/intro.html"
        )

        assertEquals(0, chapter.chapterId)
        assertEquals(20, chapter.bookId)
        assertEquals(1, chapter.chapterNumber)
        assertEquals("Introduction", chapter.chapterTitle)
        assertEquals("/path/to/intro.html", chapter.htmlFilePath)
    }

    @Test
    fun `chapter with first chapter number should work correctly`() {
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/chapter1.html"
        )

        assertEquals(1, chapter.chapterNumber)
        assertTrue(chapter.chapterNumber > 0)
    }

    @Test
    fun `chapter with high chapter number should work correctly`() {
        val chapter = Chapter(
            chapterId = 100,
            bookId = 5,
            chapterNumber = 999,
            chapterTitle = "Chapter 999",
            htmlFilePath = "/path/chapter999.html"
        )

        assertEquals(999, chapter.chapterNumber)
    }

    @Test
    fun `chapter copy should create new instance with updated fields`() {
        val originalChapter = Chapter(
            chapterId = 1,
            bookId = 10,
            chapterNumber = 1,
            chapterTitle = "Original Title",
            htmlFilePath = "/original/path.html"
        )

        val updatedChapter = originalChapter.copy(
            chapterTitle = "Updated Title",
            htmlFilePath = "/updated/path.html"
        )

        assertEquals(1, updatedChapter.chapterId)
        assertEquals(10, updatedChapter.bookId)
        assertEquals(1, updatedChapter.chapterNumber)
        assertEquals("Updated Title", updatedChapter.chapterTitle)
        assertEquals("/updated/path.html", updatedChapter.htmlFilePath)
    }

    @Test
    fun `two chapters with same data should be equal`() {
        val chapter1 = Chapter(
            chapterId = 1,
            bookId = 10,
            chapterNumber = 1,
            chapterTitle = "Same Chapter",
            htmlFilePath = "/same/path.html"
        )

        val chapter2 = Chapter(
            chapterId = 1,
            bookId = 10,
            chapterNumber = 1,
            chapterTitle = "Same Chapter",
            htmlFilePath = "/same/path.html"
        )

        assertEquals(chapter1, chapter2)
        assertEquals(chapter1.hashCode(), chapter2.hashCode())
    }

    @Test
    fun `two chapters with different IDs should not be equal`() {
        val chapter1 = Chapter(
            chapterId = 1,
            bookId = 10,
            chapterNumber = 1,
            chapterTitle = "Chapter One",
            htmlFilePath = "/path/chapter1.html"
        )

        val chapter2 = Chapter(
            chapterId = 2,
            bookId = 10,
            chapterNumber = 1,
            chapterTitle = "Chapter One",
            htmlFilePath = "/path/chapter1.html"
        )

        assertNotEquals(chapter1, chapter2)
    }

    @Test
    fun `chapters from different books should not be equal`() {
        val chapter1 = Chapter(
            chapterId = 1,
            bookId = 1,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/chapter1.html"
        )

        val chapter2 = Chapter(
            chapterId = 1,
            bookId = 2,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/chapter1.html"
        )

        assertNotEquals(chapter1, chapter2)
    }

    @Test
    fun `chapters can belong to same book with different chapter numbers`() {
        val chapter1 = Chapter(
            chapterId = 1,
            bookId = 10,
            chapterNumber = 1,
            chapterTitle = "Chapter 1",
            htmlFilePath = "/path/chapter1.html"
        )

        val chapter2 = Chapter(
            chapterId = 2,
            bookId = 10,
            chapterNumber = 2,
            chapterTitle = "Chapter 2",
            htmlFilePath = "/path/chapter2.html"
        )

        assertEquals(chapter1.bookId, chapter2.bookId)
        assertNotEquals(chapter1.chapterNumber, chapter2.chapterNumber)
        assertNotEquals(chapter1, chapter2)
    }
}