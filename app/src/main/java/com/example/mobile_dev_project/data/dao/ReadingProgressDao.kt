package com.example.mobile_dev_project.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.Flow

//dao for reading progress
@Dao
interface ReadingProgressDao {

    // insert reading progress time
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: ReadingProgress)

    //super important, how we'll update the reading progress, called a lot
    @Update
    suspend fun update(progress: ReadingProgress)

    //not sure exactly when well use this but its good to have
    @Delete
    suspend fun delete(progress: ReadingProgress)

    //might need this to clean up, delete book's readingprogress
    @Query("DELETE FROM reading_progress WHERE book_id = :bookId")
    suspend fun deleteByBookId(bookId: Int)

    //get reading progress, will be used to find the users spot in the chapter
    @Query("SELECT * FROM reading_progress WHERE book_id = :bookId")
    fun getProgressForBook(bookId: Int): Flow<ReadingProgress?>

    //get all reading progresses
    @Query("SELECT * FROM reading_progress")
    fun getAllProgress(): Flow<List<ReadingProgress>>

    //update the reading progress scroll position and last updated time for a specific book, will be used a lot
    @Query("UPDATE reading_progress SET scroll_position = :scrollPosition, last_updated = :lastUpdated WHERE book_id = :bookId")
    suspend fun updateScrollPosition(bookId: Int, scrollPosition: Int, lastUpdated: String)

    //update the chapters position when user moves to next chapter
    @Query("UPDATE reading_progress SET chapter_id = :chapterId, scroll_position = :scrollPosition, last_updated = :lastUpdated WHERE book_id = :bookId")
    suspend fun updateCurrentChapter(bookId: Int, chapterId: Int, scrollPosition: Int, lastUpdated: String)

    //get books that are currently being read, limit for if you want to grab the most recent read book or all or wtv
    @Query("SELECT * FROM reading_progress ORDER BY last_updated DESC LIMIT :limit")
    fun getBooksInProgress(limit: Int): Flow<List<ReadingProgress>>
}
