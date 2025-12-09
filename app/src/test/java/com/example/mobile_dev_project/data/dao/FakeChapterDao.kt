package com.example.mobile_dev_project.data.dao

import com.example.mobile_dev_project.data.entities.Chapter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeChapterDao : ChapterDao {
    private val chapters = mutableListOf<Chapter>()
    private val chaptersFlow = MutableStateFlow<List<Chapter>>(emptyList())
    private var nextId = 1

    override suspend fun insert(chapter: Chapter) {
        val chapterWithId = if (chapter.chapterId == 0) {
            chapter.copy(chapterId = nextId++)
        } else {
            chapter
        }
        chapters.removeIf { it.chapterId == chapterWithId.chapterId }
        chapters.add(chapterWithId)
        chaptersFlow.value = chapters.toList()
    }

    override suspend fun insertAll(chapters: List<Chapter>) {
        chapters.forEach { insert(it) }
    }

    override suspend fun update(chapter: Chapter) {
        val index = chapters.indexOfFirst { it.chapterId == chapter.chapterId }
        if (index != -1) {
            chapters[index] = chapter
            chaptersFlow.value = chapters.toList()
        }
    }

    override suspend fun delete(chapter: Chapter) {
        chapters.removeIf { it.chapterId == chapter.chapterId }
        chaptersFlow.value = chapters.toList()
    }

    override suspend fun deleteChaptersByBookId(bookId: Int) {
        chapters.removeIf { it.bookId == bookId }
        chaptersFlow.value = chapters.toList()
    }

    override fun getChaptersForBook(bookId: Int): Flow<List<Chapter>> {
        return chaptersFlow.map { list ->
            list.filter { it.bookId == bookId }
                .sortedBy { it.chapterNumber }
        }
    }

    override fun getChapterById(chapterId: Int): Flow<Chapter?> {
        return chaptersFlow.map { list -> list.find { it.chapterId == chapterId } }
    }

    override fun getChapterByNumber(bookId: Int, chapterNumber: Int): Flow<Chapter?> {
        return chaptersFlow.map { list ->
            list.find { it.bookId == bookId && it.chapterNumber == chapterNumber }
        }
    }

    override fun getChapterCount(bookId: Int): Flow<Int> {
        return chaptersFlow.map { list ->
            list.count { it.bookId == bookId }
        }
    }

    override fun getFirstChapter(bookId: Int): Flow<Chapter?> {
        return chaptersFlow.map { list ->
            list.filter { it.bookId == bookId }
                .minByOrNull { it.chapterNumber }
        }
    }

    override fun getLastChapter(bookId: Int): Flow<Chapter?> {
        return chaptersFlow.map { list ->
            list.filter { it.bookId == bookId }
                .maxByOrNull { it.chapterNumber }
        }
    }

    fun clear() {
        chapters.clear()
        chaptersFlow.value = emptyList()
        nextId = 1
    }
}