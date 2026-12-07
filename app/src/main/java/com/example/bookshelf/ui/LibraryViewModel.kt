package com.example.bookshelf.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.BookEntity
import com.example.bookshelf.data.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class LibraryViewModel(private val repository: BookRepository) : ViewModel() {


    val books: StateFlow<List<BookEntity>> = repository.libraryBooks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setCompleted(book: BookEntity, completed: Boolean) {
        viewModelScope.launch { repository.setCompleted(book.id, completed) }
    }

    fun delete(book: BookEntity) {
        viewModelScope.launch { repository.removeFromLibrary(book) }
    }
}