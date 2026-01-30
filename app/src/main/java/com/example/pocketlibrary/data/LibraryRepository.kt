package com.example.pocketlibrary.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository layer for managing library data operations.
 * Handles all communication between ViewModel and the Room database.
 */
class LibraryRepository(private val dao: LibraryDao) {

    // 🔹 Get all saved books (reactive Flow)
    fun getAllBooks(): Flow<List<LibraryBook>> = dao.getAllBooks()

    // 🔹 Insert or update a book
    suspend fun insertBook(book: LibraryBook) {
        dao.insertBook(book)
    }

    // 🔹 Delete a specific book
    suspend fun deleteBook(book: LibraryBook) {
        dao.deleteBook(book)
    }

    // 🔹 Search books by title or author (case-insensitive)
    fun searchBooks(query: String): Flow<List<LibraryBook>> = dao.searchBooks(query)
}
