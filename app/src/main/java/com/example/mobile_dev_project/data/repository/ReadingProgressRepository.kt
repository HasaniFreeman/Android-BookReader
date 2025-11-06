package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.BookDao
import com.example.mobile_dev_project.data.dao.ReadingProgressDao
import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

//repo for reading progress
open class ReadingProgressRepository @Inject constructor(
    private val readingProgressDao: ReadingProgressDao
) {

    // insert reading progress using dao
    suspend fun insert(progress: ReadingProgress) {
        readingProgressDao.insert(progress)
    }

    //update reading progress using dao
    suspend fun update(progress: ReadingProgress) {
        readingProgressDao.update(progress)
    }

    //delete reading progress using dao
    suspend fun delete(progress: ReadingProgress) {
        readingProgressDao.delete(progress)
    }

    //delete reading progress by book id using dao
    suspend fun deleteByBookId(bookId: Int) {
        readingProgressDao.deleteByBookId(bookId)
    }

    //get reading progress for a book using dao
    fun getProgressForBook(bookId: Int): Flow<ReadingProgress?> {
        return readingProgressDao.getProgressForBook(bookId)
    }

    //get all reading progresses using dao
    fun getAllProgress(): Flow<List<ReadingProgress>> {
        return readingProgressDao.getAllProgress()
    }

    //update only scrolling position of a reading progress using dao
    suspend fun updateScrollPosition(bookId: Int, scrollPosition: Int, lastUpdated: String) {
        readingProgressDao.updateScrollPosition(bookId, scrollPosition, lastUpdated)
    }

    //update the current chapter using dao
    suspend fun updateCurrentChapter(bookId: Int, chapterId: Int, scrollPosition: Int, lastUpdated: String) {
        readingProgressDao.updateCurrentChapter(bookId, chapterId, scrollPosition, lastUpdated)
    }

    //get the books in progress, books being read, using dao
    fun getBooksInProgress(limit: Int): Flow<List<ReadingProgress>> {
        return readingProgressDao.getBooksInProgress(limit)
    }
}
