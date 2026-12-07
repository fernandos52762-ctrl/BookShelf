package com.example.bookshelf.data

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?
)

fun BookDocDto.toBook(): Book = Book(
    id = key,
    title = title,
    author = authorName.joinToString(", ").ifBlank { "Unknown author" },
    coverUrl = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    coverUrl = coverUrl
)