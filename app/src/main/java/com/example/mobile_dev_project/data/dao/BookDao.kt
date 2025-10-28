package com.example.mobile_dev_project.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mobile_dev_project.data.entities.Book
import kotlinx.coroutines.flow.Flow

// this is an interface that is automatically implemented with room
//every method is a different sql operation
@Dao
// @Dao annotation tells Room this is a Data Access Object interface
// Room will generate the implementation class automatically
// Without @Dao, Room won't recognize this as a database access interface
interface BookDao {
    // the insert function for the books
    // adds the books to the table
    // replace updates the book if theres like multiple ids
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    //suspend because i/o takes a long time so it makes it run in the background without blocking
    suspend fun insert(book: Book)

    // function for inserting a list of books
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<Book>)

    // room makes a function that takes in the book, locates it in the db with bookid and updates all fields of the book in the db with fields of passed in book
    @Update
    suspend fun update(book: Book)

    //deletes the matching book from the db
    @Delete
    suspend fun delete(book: Book)

    // this runs the query which deletes the all books with the passed in title
    @Query("DELETE FROM books WHERE title = :title")
    suspend fun deleteByTitle(title: String)

    //gets all books and returns it as a flow, flow is a reactive list that updates whenever a change is made
    @Query("SELECT * FROM books")
    fun getAllBooks(): Flow<List<Book>>

    // gets the book by id, returns a flow of the book so if its changed it updates, nullable if book doesnt exist
    @Query("SELECT * FROM books WHERE book_id = :bookId")
    fun getBookById(bookId: Int): Flow<Book?>

    // gets book by title
    @Query("SELECT * FROM books WHERE title LIKE '%' || :searchQuery || '%'")
    fun findBooksByTitle(searchQuery: String): Flow<List<Book>>

    //gets book by author
    @Query("SELECT * FROM books WHERE author = :author ORDER BY title ASC")
    fun getBooksByAuthor(author: String): Flow<List<Book>>

    //gets books ordered in recently accessed books
    @Query("SELECT * FROM books WHERE date_last_accessed IS NOT NULL ORDER BY date_last_accessed DESC LIMIT :limit")
    fun getRecentlyAccessedBooks(limit: Int): Flow<List<Book>>

    //gets books ordered by the date added
    @Query("SELECT * FROM books ORDER BY date_added DESC LIMIT :limit")
    fun getRecentlyAddedBooks(limit: Int): Flow<List<Book>>
}
