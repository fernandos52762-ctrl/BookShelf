package com.example.bookshelf.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.Book
import com.example.bookshelf.data.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class SearchViewModel(private val repository: BookRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState

    val savedIds: StateFlow<Set<String>> = repository.libraryBooks
        .map { books -> books.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    private var lastQuery: String = ""

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        lastQuery = trimmed

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            try {
                val results = repository.searchBooks(trimmed)
                _uiState.value = SearchUiState.Success(results)
            } catch (e: IOException) {
                _uiState.value = SearchUiState.Error(
                    "No connection. Check your internet and try again."
                )
            } catch (e: HttpException) {
                _uiState.value = SearchUiState.Error(
                    "Server error (${e.code()}). Please try again."
                )
            } catch (e: Exception) {
                _uiState.value = SearchUiState.Error(
                    "Unexpected error occurred: ${e.localizedMessage}"
                )
            }
        }
    }

    fun retry() = search(lastQuery)

    fun addToLibrary(book: Book) {
        viewModelScope.launch { repository.addToLibrary(book) }
    }
}