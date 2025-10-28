package com.example.mobile_dev_project.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.Flow

//dao for chapters
@Dao
interface ChapterDao {

    //inserts a chapter provided as a parameter to the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chapter: Chapter)

    //inserts a group of chapters to the db
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<Chapter>)

    //finds chapter by chapter id and updates fields accordingly
    @Update
    suspend fun update(chapter: Chapter)

    //delete a chapter, rare but if something is corrupt we can use it
    @Delete
    suspend fun delete(chapter: Chapter)

    // delete all chapters of a book, param is book id
    @Query("DELETE FROM chapters WHERE book_id = :bookId")
    suspend fun deleteChaptersByBookId(bookId: Int)

    //retrieve all chapters of a book in order, useful for toc screen, flow incase it changes
    @Query("SELECT * FROM chapters WHERE book_id = :bookId ORDER BY chapter_number ASC")
    fun getChaptersForBook(bookId: Int): Flow<List<Chapter>>

    // get chapter by chapter id
    @Query("SELECT * FROM chapters WHERE chapter_id = :chapterId")
    fun getChapterById(chapterId: Int): Flow<Chapter?>

    //select specific chapter number from book
    @Query("SELECT * FROM chapters WHERE book_id = :bookId AND chapter_number = :chapterNumber")
    fun getChapterByNumber(bookId: Int, chapterNumber: Int): Flow<Chapter?>

    //get total amount of chapters from book, could use for like chapter 2 of 4
    @Query("SELECT COUNT(*) FROM chapters WHERE book_id = :bookId")
    fun getChapterCount(bookId: Int): Flow<Int>

    //get first chapter of book
    @Query("SELECT * FROM chapters WHERE book_id = :bookId ORDER BY chapter_number ASC LIMIT 1")
    fun getFirstChapter(bookId: Int): Flow<Chapter?>

    //get las chapter of book
    @Query("SELECT * FROM chapters WHERE book_id = :bookId ORDER BY chapter_number DESC LIMIT 1")
    fun getLastChapter(bookId: Int): Flow<Chapter?>
}
