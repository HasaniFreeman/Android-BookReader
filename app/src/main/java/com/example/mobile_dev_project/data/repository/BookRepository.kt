package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

//repository for book, adds a layer between vm and db
open class BookRepository @Inject constructor(
    private val bookDao: BookDao
) {

    //calls get all books from the dao
    open val allBooks: Flow<List<Book>> = bookDao.getAllBooks()

    //inserts book through dao
    suspend fun insert(book: Book) {
        // Delegate to DAO - DAO handles the actual SQL execution
        bookDao.insert(book)
    }

    //inserts multiple books through dao
    suspend fun insertAll(books: List<Book>) {
        bookDao.insertAll(books)
    }

    //updates book through dao
    suspend fun update(book: Book) {
        bookDao.update(book)
    }

    //deletes book thruogh dao
    suspend fun delete(book: Book) {
        bookDao.delete(book)
    }

    //deletes book from title through dao
    suspend fun deleteByTitle(title: String) {
        bookDao.deleteByTitle(title)
    }

    //gets book by id through doa
    fun getBookById(bookId: Int): Flow<Book?> {
        return bookDao.getBookById(bookId)
    }

    //gets book by title through dao
    fun findBooksByTitle(searchQuery: String): Flow<List<Book>> {
        return bookDao.findBooksByTitle(searchQuery)
    }

    //gets books by author through dao
    fun getBooksByAuthor(author: String): Flow<List<Book>> {
        return bookDao.getBooksByAuthor(author)
    }

    //gets recently accessed books from dao
    fun getRecentlyAccessedBooks(limit: Int): Flow<List<Book>> {
        return bookDao.getRecentlyAccessedBooks(limit)
    }

    //gets recently added books from dao
    fun getRecentlyAddedBooks(limit: Int): Flow<List<Book>> {
        return bookDao.getRecentlyAddedBooks(limit)
    }
}
