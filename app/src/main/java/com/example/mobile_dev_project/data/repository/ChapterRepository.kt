package com.example.mobile_dev_project.data.repository

import com.example.mobile_dev_project.data.dao.ChapterDao
import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
//repo for chapter
open class ChapterRepository @Inject constructor(
    private val chapterDao: ChapterDao
) {

    //insert chapter using dao
    open suspend fun insert(chapter: Chapter) {
        chapterDao.insert(chapter)
    }

    //insert list of chapters using dao
    open suspend fun insertAll(chapters: List<Chapter>) {
        chapterDao.insertAll(chapters)
    }

    //update chapter through dao
    open suspend fun update(chapter: Chapter) {
        chapterDao.update(chapter)
    }

    //delete chapter using dao
    open suspend fun delete(chapter: Chapter) {
        chapterDao.delete(chapter)
    }

    //delete all chapters of a book through dao
    open suspend fun deleteChaptersByBookId(bookId: Int) {
        chapterDao.deleteChaptersByBookId(bookId)
    }

    //get chapters for a book using dao
    open fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> {
        return chapterDao.getChaptersForBook(bookId)
    }

    //get chapter by id with dao
    open fun getChapterById(chapterId: Int): Flow<Chapter?> {
        return chapterDao.getChapterById(chapterId)
    }

    //get chapter by book and chapter number with dao
    open fun getChapterByNumber(bookId: Int, chapterNumber: Int): Flow<Chapter?> {
        return chapterDao.getChapterByNumber(bookId, chapterNumber)
    }

    //get total chapters in a book using dao
    open fun getChapterCount(bookId: Int): Flow<Int> {
        return chapterDao.getChapterCount(bookId)
    }


    //get first chapter of a book uisng dao
    open fun getFirstChapter(bookId: Int): Flow<Chapter?> {
        return chapterDao.getFirstChapter(bookId)
    }

    //get last chapter of a book from dao
    open fun getLastChapter(bookId: Int): Flow<Chapter?> {
        return chapterDao.getLastChapter(bookId)
    }
}
