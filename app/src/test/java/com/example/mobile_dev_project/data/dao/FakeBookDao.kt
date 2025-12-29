package com.example.mobile_dev_project.data.dao

import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeBookDao : BookDao {
    private val books = mutableListOf<Book>()
    private val booksFlow = MutableStateFlow<List<Book>>(emptyList())
    private var nextId = 1

    override suspend fun insert(book: Book) {
        val bookWithId = if (book.bookId == 0) {
            book.copy(bookId = nextId++)
        } else {
            book
        }
        books.removeIf { it.bookId == bookWithId.bookId }
        books.add(bookWithId)
        booksFlow.value = books.toList()
    }

    override suspend fun insertAll(books: List<Book>) {
        books.forEach { insert(it) }
    }

    override suspend fun update(book: Book) {
        val index = books.indexOfFirst { it.bookId == book.bookId }
        if (index != -1) {
            books[index] = book
            booksFlow.value = books.toList()
        }
    }

    override suspend fun delete(book: Book) {
        books.removeIf { it.bookId == book.bookId }
        booksFlow.value = books.toList()
    }

    override suspend fun deleteByTitle(title: String) {
        books.removeIf { it.title == title }
        booksFlow.value = books.toList()
    }

    override fun getAllBooks(): Flow<List<Book>> {
        return booksFlow
    }

    override fun getBookById(bookId: Int): Flow<Book?> {
        return booksFlow.map { list -> list.find { it.bookId == bookId } }
    }

    override fun findBooksByTitle(searchQuery: String): Flow<List<Book>> {
        return booksFlow.map { list ->
            list.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }
    }

    override fun getBooksByAuthor(author: String): Flow<List<Book>> {
        return booksFlow.map { list ->
            list.filter { it.author == author }
                .sortedBy { it.title }
        }
    }

    override fun getRecentlyAccessedBooks(limit: Int): Flow<List<Book>> {
        return booksFlow.map { list ->
            list.filter { it.dateLastAccessed != null }
                .sortedByDescending { it.dateLastAccessed }
                .take(limit)
        }
    }

    override fun getRecentlyAddedBooks(limit: Int): Flow<List<Book>> {
        return booksFlow.map { list ->
            list.sortedByDescending { it.dateAdded }
                .take(limit)
        }
    }

    fun clear() {
        books.clear()
        booksFlow.value = emptyList()
        nextId = 1
    }
}