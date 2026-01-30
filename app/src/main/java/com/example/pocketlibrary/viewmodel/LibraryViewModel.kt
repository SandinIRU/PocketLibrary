package com.example.pocketlibrary.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.pocketlibrary.data.LibraryBook
import com.example.pocketlibrary.data.LibraryDatabase
import com.example.pocketlibrary.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Room.databaseBuilder(
        app,
        LibraryDatabase::class.java,
        "library.db"
    ).build()

    private val dao = db.libraryDao()

    //  Connect Firestore
    private val firebaseRepo = FirebaseRepository()

    private val _books = MutableStateFlow<List<LibraryBook>>(emptyList())
    val books: StateFlow<List<LibraryBook>> = _books.asStateFlow()

    init {
        //  Observe local Room data
        viewModelScope.launch {
            dao.getAllBooks().collect { _books.value = it }
        }

        //  Fetch cloud data on startup
        syncFromFirebase()
    }

    //  Add or update a book, avoiding duplicates
    fun addBook(book: LibraryBook) {
        viewModelScope.launch {
            val exists = dao.bookExists(book.id) > 0

            dao.insertBook(book)              // REPLACE → updates existing
            firebaseRepo.uploadBook(book)     // Uploads or updates in Firestore
            refreshBooks()

            if (exists) {
                Log.d("LibraryViewModel", "📝 Updated existing book: ${book.title}")
            } else {
                Log.d("LibraryViewModel", "📘 Added new book: ${book.title}")
            }
        }
    }

    //  Delete from both local DB and Firestore
    fun deleteBook(book: LibraryBook) {
        viewModelScope.launch {
            dao.deleteBook(book)
            firebaseRepo.deleteBook(book.id!!)  // 🔹 Remove from Firestore
            refreshBooks()
        }
    }

    //  Search locally in Room
    fun searchBooks(query: String) {
        viewModelScope.launch {
            dao.searchBooks(query).collect { _books.value = it }
        }
    }

    //  Re-fetch from Room to refresh the Live Flow
    private fun refreshBooks() {
        viewModelScope.launch {
            dao.getAllBooks().collect { _books.value = it }
        }
    }

    //  Sync books from Firestore → local Room
    fun syncFromFirebase() {
        viewModelScope.launch {
            val cloudBooks = firebaseRepo.fetchAllBooks()
            cloudBooks.forEach { dao.insertBook(it) } // merge into local DB
            refreshBooks()
        }
    }
}
