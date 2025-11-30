package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BookRepositoryTest {

    private lateinit var fakeBookDao: FakeBookDao
    private lateinit var repository: BookRepository

    @Before
    fun setUp() {
        fakeBookDao = FakeBookDao()
        repository = BookRepository(fakeBookDao)
    }

    @Test
    fun insert_and_allBooks_emitInsertedItems() = runTest {
        repository.insert(testBook(title = "Book 1"))
        repository.insert(testBook(title = "Book 2"))

        val books = repository.allBooks.first()

        assertEquals(2, books.size)
        assertEquals("Book 1", books[0].title)
        assertEquals("Book 2", books[1].title)
    }

    @Test
    fun insertAll_replacesExistingEntries() = runTest {
        val original = testBook(title = "Original")
        repository.insert(original)

        val persisted = repository.allBooks.first().first()
        val replacement = persisted.copy(title = "Replacement")
        repository.insertAll(listOf(replacement))

        val updatedList = repository.allBooks.first()
        assertEquals(1, updatedList.size)
        assertEquals("Replacement", updatedList.first().title)
    }

    @Test
    fun update_modifiesStoredBook() = runTest {
        val inserted = testBook(title = "Before")
        repository.insert(inserted)
        val stored = repository.allBooks.first().first()

        repository.update(stored.copy(title = "After"))

        val updated = repository.getBookById(stored.bookId).first()
        assertNotNull(updated)
        assertEquals("After", updated?.title)
    }

    @Test
    fun deleteByTitle_removesMatchingBooks() = runTest {
        repository.insert(testBook(title = "Keep"))
        repository.insert(testBook(title = "Remove"))

        repository.deleteByTitle("Remove")

        val titles = repository.allBooks.first().map { it.title }
        assertEquals(listOf("Keep"), titles)
    }

    @Test
    fun getBookById_emitsNullWhenMissing() = runTest {
        val result = repository.getBookById(999).first()
        assertNull(result)
    }

    @Test
    fun getRecentlyAccessedBooks_returnsSortedByLastAccessed() = runTest {
        repository.insert(testBook(title = "Old", dateLastAccessed = "2024-01-01"))
        repository.insert(testBook(title = "Newest", dateLastAccessed = "2024-02-01"))
        repository.insert(testBook(title = "NoAccess", dateLastAccessed = null))

        val recent = repository.getRecentlyAccessedBooks(limit = 2).first()

        assertEquals(2, recent.size)
        assertEquals("Newest", recent.first().title)
        assertEquals("Old", recent.last().title)
    }

    @Test
    fun getBooksByAuthor_returnsAlphabeticalTitles() = runTest {
        repository.insert(testBook(title = "Zeta", author = "Jane Austen"))
        repository.insert(testBook(title = "Alpha", author = "Jane Austen"))
        repository.insert(testBook(title = "Other", author = "Charles Dickens"))

        val austen = repository.getBooksByAuthor("Jane Austen").first()

        assertEquals(2, austen.size)
        assertEquals(listOf("Alpha", "Zeta"), austen.map { it.title })
    }

    @Test
    fun delete_removesStoredEntry() = runTest {
        repository.insert(testBook(title = "To Remove"))
        val stored = repository.allBooks.first().first()

        repository.delete(stored)

        val all = repository.allBooks.first()
        assertTrue(all.isEmpty())
    }

    private fun testBook(
        title: String,
        author: String = "Author",
        folderPath: String = "/path/$title",
        sourceUrl: String = "https://example.com/$title",
        dateAdded: String = "2024-01-01",
        dateLastAccessed: String? = "2024-01-02"
    ): Book = Book(
        title = title,
        author = author,
        folderPath = folderPath,
        sourceUrl = sourceUrl,
        dateAdded = dateAdded,
        dateLastAccessed = dateLastAccessed
    )

    private class FakeBookDao : BookDao {
        private val items = mutableListOf<Book>()
        private val booksFlow = MutableStateFlow<List<Book>>(emptyList())
        private var nextId = 1

        override suspend fun insert(book: Book) {
            val entity = ensureId(book)
            replace(entity)
        }

        override suspend fun insertAll(books: List<Book>) {
            books.forEach { insert(it) }
        }

        override suspend fun update(book: Book) {
            replace(book)
        }

        override suspend fun delete(book: Book) {
            items.removeAll { it.bookId == book.bookId }
            emit()
        }

        override suspend fun deleteByTitle(title: String) {
            items.removeAll { it.title == title }
            emit()
        }

        override fun getAllBooks(): Flow<List<Book>> = booksFlow

        override fun getBookById(bookId: Int): Flow<Book?> = booksFlow.map { list ->
            list.firstOrNull { it.bookId == bookId }
        }

        override fun findBooksByTitle(searchQuery: String): Flow<List<Book>> = booksFlow.map { list ->
            list.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }

        override fun getBooksByAuthor(author: String): Flow<List<Book>> = booksFlow.map { list ->
            list.filter { it.author == author }.sortedBy { it.title }
        }

        override fun getRecentlyAccessedBooks(limit: Int): Flow<List<Book>> = booksFlow.map { list ->
            list.filter { it.dateLastAccessed != null }
                .sortedByDescending { it.dateLastAccessed }
                .take(limit)
        }

        override fun getRecentlyAddedBooks(limit: Int): Flow<List<Book>> = booksFlow.map { list ->
            list.sortedByDescending { it.dateAdded }
                .take(limit)
        }

        private fun ensureId(book: Book): Book {
            if (book.bookId != 0) return book
            val newId = nextId++
            return book.copy(bookId = newId)
        }

        private fun replace(entity: Book) {
            items.removeAll { it.bookId == entity.bookId }
            items.add(entity)
            emit()
        }

        private fun emit() {
            booksFlow.value = items.sortedBy { it.bookId }
        }
    }
}

