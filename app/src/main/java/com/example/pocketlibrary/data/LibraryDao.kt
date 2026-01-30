package com.example.pocketlibrary.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    //  Get all saved books sorted by year (newest → oldest), null years last
    @Query("SELECT * FROM library_books ORDER BY (year IS NULL), year DESC")
    fun getAllBooks(): Flow<List<LibraryBook>>

    //  Insert or update existing (REPLACE strategy)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: LibraryBook)

    //  Delete a book
    @Delete
    suspend fun deleteBook(book: LibraryBook)

    //  Local search by title or author
    @Query("SELECT * FROM library_books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchBooks(query: String): Flow<List<LibraryBook>>

    //  Check if a book already exists by ID
    @Query("SELECT COUNT(*) FROM library_books WHERE id = :id")
    suspend fun bookExists(id: String): Int
}
