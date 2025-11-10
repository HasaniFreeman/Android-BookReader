package com.example.mobile_dev_project.testutil

import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.entities.Book
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Simple in-memory implementation of [BookDao] for instrumentation tests.
 */
class FakeBookDao(initialBooks: List<Book> = emptyList()) : BookDao {
    private val books = MutableStateFlow(initialBooks.sortedBy { it.bookId })

    private fun update(list: List<Book>) {
        books.value = list.sortedBy { it.bookId }
    }

    override suspend fun insert(book: Book) {
        val current = books.value.filterNot { it.bookId == book.bookId }
        update(current + book)
    }

    override suspend fun insertAll(books: List<Book>) {
        update(books)
    }

    override suspend fun update(book: Book) {
        insert(book)
    }

    override suspend fun delete(book: Book) {
        update(books.value.filterNot { it.bookId == book.bookId })
    }

    override suspend fun deleteByTitle(title: String) {
        update(books.value.filterNot { it.title == title })
    }

    override fun getAllBooks(): Flow<List<Book>> = books

    override fun getBookById(bookId: Int): Flow<Book?> = books.map { list ->
        list.firstOrNull { it.bookId == bookId }
    }

    override fun findBooksByTitle(searchQuery: String): Flow<List<Book>> = books.map { list ->
        val lower = searchQuery.lowercase()
        list.filter { it.title.lowercase().contains(lower) }
    }

    override fun getBooksByAuthor(author: String): Flow<List<Book>> = books.map { list ->
        list.filter { it.author == author }.sortedBy { it.title }
    }

    override fun getRecentlyAccessedBooks(limit: Int): Flow<List<Book>> = books.map { list ->
        list.filter { it.dateLastAccessed != null }
            .sortedByDescending { it.dateLastAccessed }
            .take(limit)
    }

    override fun getRecentlyAddedBooks(limit: Int): Flow<List<Book>> = books.map { list ->
        list.sortedByDescending { it.dateAdded }
            .take(limit)
    }
}

/**
 * Simple in-memory implementation of [ChapterDao] for instrumentation tests.
 */
class FakeChapterDao(initialChapters: List<Chapter> = emptyList()) : ChapterDao {
    private val chapters = MutableStateFlow(initialChapters.sortedBy { it.chapterId })

    private fun update(list: List<Chapter>) {
        chapters.value = list.sortedBy { it.chapterId }
    }

    override suspend fun insert(chapter: Chapter) {
        val current = chapters.value.filterNot { it.chapterId == chapter.chapterId }
        update(current + chapter)
    }

    override suspend fun insertAll(chapters: List<Chapter>) {
        update(chapters)
    }

    override suspend fun update(chapter: Chapter) {
        insert(chapter)
    }

    override suspend fun delete(chapter: Chapter) {
        update(chapters.value.filterNot { it.chapterId == chapter.chapterId })
    }

    override suspend fun deleteChaptersByBookId(bookId: Int) {
        update(chapters.value.filterNot { it.bookId == bookId })
    }

    override fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> = chapters.map { list ->
        list.filter { it.bookId == bookId }.sortedBy { it.chapterNumber }
    }

    override fun getChapterById(chapterId: Int): Flow<Chapter?> = chapters.map { list ->
        list.firstOrNull { it.chapterId == chapterId }
    }

    override fun getChapterByNumber(bookId: Int, chapterNumber: Int): Flow<Chapter?> = chapters.map { list ->
        list.firstOrNull { it.bookId == bookId && it.chapterNumber == chapterNumber }
    }

    override fun getChapterCount(bookId: Int): Flow<Int> = chapters.map { list ->
        list.count { it.bookId == bookId }
    }

    override fun getFirstChapter(bookId: Int): Flow<Chapter?> = chapters.map { list ->
        list.filter { it.bookId == bookId }.minByOrNull { it.chapterNumber }
    }

    override fun getLastChapter(bookId: Int): Flow<Chapter?> = chapters.map { list ->
        list.filter { it.bookId == bookId }.maxByOrNull { it.chapterNumber }
    }
}
