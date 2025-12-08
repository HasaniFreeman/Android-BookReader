package com.example.mobile_dev_project.data.dao

import com.example.mobile_dev_project.data.entities.ReadingProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeReadingProgressDao : ReadingProgressDao {
    private val progressList = mutableListOf<ReadingProgress>()
    private val progressFlow = MutableStateFlow<List<ReadingProgress>>(emptyList())
    private var nextId = 1

    override suspend fun insert(progress: ReadingProgress) {
        val progressWithId = if (progress.progressId == 0) {
            progress.copy(progressId = nextId++)
        } else {
            progress
        }
        progressList.removeIf { it.progressId == progressWithId.progressId }
        progressList.add(progressWithId)
        progressFlow.value = progressList.toList()
    }

    override suspend fun update(progress: ReadingProgress) {
        val index = progressList.indexOfFirst { it.progressId == progress.progressId }
        if (index != -1) {
            progressList[index] = progress
            progressFlow.value = progressList.toList()
        }
    }

    override suspend fun delete(progress: ReadingProgress) {
        progressList.removeIf { it.progressId == progress.progressId }
        progressFlow.value = progressList.toList()
    }

    override suspend fun deleteByBookId(bookId: Int) {
        progressList.removeIf { it.bookId == bookId }
        progressFlow.value = progressList.toList()
    }

    override fun getProgressForBook(bookId: Int): Flow<ReadingProgress?> {
        return progressFlow.map { list -> list.find { it.bookId == bookId } }
    }

    override fun getAllProgress(): Flow<List<ReadingProgress>> {
        return progressFlow
    }

    override suspend fun updateScrollPosition(bookId: Int, scrollPosition: Int, lastUpdated: String) {
        val index = progressList.indexOfFirst { it.bookId == bookId }
        if (index != -1) {
            progressList[index] = progressList[index].copy(
                scrollPosition = scrollPosition,
                lastUpdated = lastUpdated
            )
            progressFlow.value = progressList.toList()
        }
    }

    override suspend fun updateCurrentChapter(bookId: Int, chapterId: Int, scrollPosition: Int, lastUpdated: String) {
        val index = progressList.indexOfFirst { it.bookId == bookId }
        if (index != -1) {
            progressList[index] = progressList[index].copy(
                chapterId = chapterId,
                scrollPosition = scrollPosition,
                lastUpdated = lastUpdated
            )
            progressFlow.value = progressList.toList()
        }
    }

    override fun getBooksInProgress(limit: Int): Flow<List<ReadingProgress>> {
        return progressFlow.map { list ->
            list.sortedByDescending { it.lastUpdated }
                .take(limit)
        }
    }

    fun clear() {
        progressList.clear()
        progressFlow.value = emptyList()
        nextId = 1
    }
}