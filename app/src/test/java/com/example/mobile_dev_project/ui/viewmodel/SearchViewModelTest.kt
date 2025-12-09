package com.example.mobile_dev_project.ui.viewmodel

import com.example.mobile_dev_project.MainDispatcherRule
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var mockSearchRepository: SearchRepository
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setup() {
        mockSearchRepository = mockk(relaxed = true)
        viewModel = SearchViewModel(mockSearchRepository)
    }

    @After
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `initial searchQuery is empty`() {
        assertEquals("", viewModel.searchQuery)
    }

    @Test
    fun `initial searchResults is empty list`() {
        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun `initial isSearching is false`() {
        assertFalse(viewModel.isSearching)
    }

    @Test
    fun `initial selectedBookId is null`() {
        assertNull(viewModel.selectedBookId)
    }

    @Test
    fun `initial hasSearched is false`() {
        assertFalse(viewModel.hasSearched)
    }

    @Test
    fun `updateSearchQuery updates query state`() {
        viewModel.updateSearchQuery("test query")

        assertEquals("test query", viewModel.searchQuery)
    }

    @Test
    fun `updateSearchQuery with empty string`() {
        viewModel.searchQuery = "previous"

        viewModel.updateSearchQuery("")

        assertEquals("", viewModel.searchQuery)
    }

    @Test
    fun `setSelectedBook updates selectedBookId`() {
        viewModel.setSelectedBook(42)

        assertEquals(42, viewModel.selectedBookId)
    }

    @Test
    fun `setSelectedBook to null`() {
        viewModel.selectedBookId = 10

        viewModel.setSelectedBook(null)

        assertNull(viewModel.selectedBookId)
    }

    @Test
    fun `setSelectedBook clears previous search`() {
        viewModel.searchQuery = "test"
        viewModel.hasSearched = true

        viewModel.setSelectedBook(42)

        assertEquals("", viewModel.searchQuery)
        assertFalse(viewModel.hasSearched)
    }

    @Test
    fun `clearSearch resets all search state`() {
        viewModel.searchQuery = "test query"
        viewModel.searchResults = listOf(
            SearchResult(1, "Chapter 1", "snippet", 0)
        )
        viewModel.hasSearched = true

        viewModel.clearSearch()

        assertEquals("", viewModel.searchQuery)
        assertTrue(viewModel.searchResults.isEmpty())
        assertFalse(viewModel.hasSearched)
    }

    @Test
    fun `performSearch with blank query returns empty results`() {
        viewModel.searchQuery = ""
        viewModel.selectedBookId = 1

        viewModel.performSearch()

        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun `performSearch with whitespace only query returns empty results`() {
        viewModel.searchQuery = "   "
        viewModel.selectedBookId = 1

        viewModel.performSearch()

        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun `performSearch with null selectedBookId returns empty results`() {
        viewModel.searchQuery = "test"
        viewModel.selectedBookId = null

        viewModel.performSearch()

        assertTrue(viewModel.searchResults.isEmpty())
    }

    @Test
    fun `performSearch sets hasSearched to true`() = runTest {
        viewModel.searchQuery = "test"
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(any(), any()) } returns emptyList()

        viewModel.performSearch()
        advanceUntilIdle()

        assertTrue(viewModel.hasSearched)
    }

    @Test
    fun `performSearch sets isSearching to true then false`() = runTest {
        viewModel.searchQuery = "test"
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(any(), any()) } returns emptyList()

        viewModel.performSearch()
        advanceUntilIdle()

        assertFalse(viewModel.isSearching)
    }

    @Test
    fun `performSearch calls repository with correct parameters`() = runTest {
        viewModel.searchQuery = "test query"
        viewModel.selectedBookId = 42
        coEvery { mockSearchRepository.searchInBook(42, "test query") } returns emptyList()

        viewModel.performSearch()
        advanceUntilIdle()

        coVerify { mockSearchRepository.searchInBook(42, "test query") }
    }

    @Test
    fun `performSearch updates searchResults with repository results`() = runTest {
        val mockResults = listOf(
            SearchResult(1, "Chapter 1", "test snippet", 0),
            SearchResult(2, "Chapter 2", "another test", 100)
        )
        viewModel.searchQuery = "test"
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(1, "test") } returns mockResults

        viewModel.performSearch()
        advanceUntilIdle()

        assertEquals(2, viewModel.searchResults.size)
        assertEquals("Chapter 1", viewModel.searchResults[0].chapterTitle)
        assertEquals("Chapter 2", viewModel.searchResults[1].chapterTitle)
    }

    @Test
    fun `performSearch handles repository exception gracefully`() = runTest {
        viewModel.searchQuery = "test"
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(any(), any()) } throws RuntimeException("Search error")

        viewModel.performSearch()
        advanceUntilIdle()

        assertTrue(viewModel.searchResults.isEmpty())
        assertFalse(viewModel.isSearching)
    }

    @Test
    fun `performSearch trims query before searching`() = runTest {
        viewModel.searchQuery = "  test query  "
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(any(), any()) } returns emptyList()

        viewModel.performSearch()
        advanceUntilIdle()

        coVerify { mockSearchRepository.searchInBook(1, "test query") }
    }

    @Test
    fun `multiple searches update results correctly`() = runTest {
        viewModel.selectedBookId = 1

        viewModel.searchQuery = "first"
        coEvery { mockSearchRepository.searchInBook(1, "first") } returns listOf(
            SearchResult(1, "Ch1", "first result", 0)
        )
        viewModel.performSearch()
        advanceUntilIdle()
        assertEquals(1, viewModel.searchResults.size)

        viewModel.searchQuery = "second"
        coEvery { mockSearchRepository.searchInBook(1, "second") } returns listOf(
            SearchResult(2, "Ch2", "second result", 0),
            SearchResult(3, "Ch3", "another second", 100)
        )
        viewModel.performSearch()
        advanceUntilIdle()
        assertEquals(2, viewModel.searchResults.size)
    }

    @Test
    fun `clearSearch can be called multiple times safely`() {
        viewModel.searchQuery = "test"
        viewModel.hasSearched = true

        viewModel.clearSearch()
        viewModel.clearSearch()
        viewModel.clearSearch()

        assertEquals("", viewModel.searchQuery)
        assertFalse(viewModel.hasSearched)
    }

    @Test
    fun `performSearch does not crash with very long query`() = runTest {
        viewModel.searchQuery = "a".repeat(10000)
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(any(), any()) } returns emptyList()

        viewModel.performSearch()
        advanceUntilIdle()

        assertTrue(viewModel.hasSearched)
    }

    @Test
    fun `performSearch handles special characters in query`() = runTest {
        viewModel.searchQuery = "test @#$% query"
        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(any(), any()) } returns emptyList()

        viewModel.performSearch()
        advanceUntilIdle()

        coVerify { mockSearchRepository.searchInBook(1, "test @#$% query") }
    }

    @Test
    fun `changing selectedBookId between searches works correctly`() = runTest {
        viewModel.searchQuery = "test"

        viewModel.selectedBookId = 1
        coEvery { mockSearchRepository.searchInBook(1, "test") } returns listOf(
            SearchResult(1, "Book1 Ch1", "result", 0)
        )
        viewModel.performSearch()
        advanceUntilIdle()
        assertEquals(1, viewModel.searchResults.size)

        viewModel.selectedBookId = 2
        coEvery { mockSearchRepository.searchInBook(2, "test") } returns listOf(
            SearchResult(2, "Book2 Ch1", "result", 0),
            SearchResult(3, "Book2 Ch2", "result", 100)
        )
        viewModel.performSearch()
        advanceUntilIdle()
        assertEquals(2, viewModel.searchResults.size)
    }
}