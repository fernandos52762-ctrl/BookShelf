package com.example.bookshelf.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooksFlow(): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBook(book: BookEntity): Long

    @Query("UPDATE books SET isCompleted = :completed WHERE id = :bookId")
    suspend fun updateCompleted(bookId: String, completed: Boolean): Int

    @Delete
    suspend fun deleteBook(book: BookEntity): Int
}