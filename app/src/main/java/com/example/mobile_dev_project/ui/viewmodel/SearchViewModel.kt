package com.example.mobile_dev_project.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_dev_project.data.repository.SearchRepository
import com.example.mobile_dev_project.ui.data_classes.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SearchViewModel manages search state and operations
 * Maintains separation of concerns from BookReaderViewModel
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    // Search query entered by user
    var searchQuery by mutableStateOf("")

    // Search results list
    var searchResults by mutableStateOf<List<SearchResult>>(emptyList())


    // Search in progress flag
    var isSearching by mutableStateOf(false)


    // Currently selected book ID to search within
    var selectedBookId by mutableStateOf<Int?>(null)


    // Track whether a search has been performed
    var hasSearched by mutableStateOf(false)


    /**
     * Update the search query
     */
    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    /**
     * Set the book to search within
     */
    fun setSelectedBook(bookId: Int?) {
        selectedBookId = bookId
        clearSearch()
    }

    /**
     * Perform search in the selected book
     * Uses SearchRepository to find all occurrences
     */
    fun performSearch() {
        val query = searchQuery.trim()
        if (query.isBlank()) {
            searchResults = emptyList()
            return
        }

        val bookId = selectedBookId
        if (bookId == null) {
            searchResults = emptyList()
            return
        }

        isSearching = true
        hasSearched = true

        viewModelScope.launch {
            try {
                val results = searchRepository.searchInBook(bookId, query)
                searchResults = results
            } catch (e: Exception) {
                searchResults = emptyList()
            } finally {
                isSearching = false
            }
        }
    }

    /**
     * Clear search query and results
     */
    fun clearSearch() {
        searchQuery = ""
        searchResults = emptyList()
        hasSearched = false
    }
}

/*
Sources:
- Kotlin State management in ViewModel: https://developer.android.com/topic/libraries/architecture/viewmodel
- StateFlow, MutableState: https://developer.android.com/kotlin/flow/stateflow-and-sharedflow
- Kotlin property delegates: https://kotlinlang.org/docs/delegated-properties.html
*/
