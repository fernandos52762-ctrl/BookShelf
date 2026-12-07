package com.example.bookshelf.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

interface BookRepository {
    val libraryBooks: Flow<List<BookEntity>>

    suspend fun searchBooks(query: String): List<Book>
    suspend fun addToLibrary(book: Book)
    suspend fun setCompleted(bookId: String, completed: Boolean)
    suspend fun removeFromLibrary(book: BookEntity)
}

class BookRepositoryImpl(
    private val bookDao: BookDao,
    private val apiService: BookApiService
) : BookRepository {

    override val libraryBooks: Flow<List<BookEntity>> = bookDao.getAllBooksFlow()

    override suspend fun searchBooks(query: String): List<Book> = withContext(Dispatchers.IO) {
        apiService.searchBooks(query)
            .docs
            .map { it.toBook() }
            .distinctBy { it.id }
    }

    override suspend fun addToLibrary(book: Book) = withContext(Dispatchers.IO) {
        bookDao.insertBook(book.toEntity())
        Unit
    }

    override suspend fun setCompleted(bookId: String, completed: Boolean) =
        withContext(Dispatchers.IO) {
            bookDao.updateCompleted(bookId, completed)
            Unit
        }

    override suspend fun removeFromLibrary(book: BookEntity) = withContext(Dispatchers.IO) {
        bookDao.deleteBook(book)
        Unit
    }
}