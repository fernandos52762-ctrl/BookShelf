package com.example.bookshelf.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookSearchResponse(
    val docs: List<BookDocDto>  = emptyList()

)
@Serializable
data class BookDocDto(
    val key: String,
    val title: String = "Untitled",
    @SerialName("author_name") val authorName: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null
)