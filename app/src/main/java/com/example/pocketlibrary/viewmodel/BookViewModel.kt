package com.example.pocketlibrary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketlibrary.data.BookItem
import com.example.pocketlibrary.network.OpenLibraryApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.UnknownHostException
import java.net.SocketTimeoutException

class BookViewModel : ViewModel() {

    private val _books = MutableStateFlow<List<BookItem>>(emptyList())
    val books: StateFlow<List<BookItem>> = _books

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val api: OpenLibraryApi = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(OpenLibraryApi::class.java)

    // 🔹 Search Books — Phase 1 / Phase 5 enhanced
    fun searchBooks(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) return@launch
            _isLoading.value = true
            _error.value = null
            try {
                val response = api.searchBooks(query.trim())
                val docs = response.docs ?: emptyList()   //  Safe null handling
                println("✅ Found ${docs.size} results for '$query'")
                _books.value = docs
            } catch (e: Exception) {
                e.printStackTrace()
                _books.value = emptyList()

                //  Improved error handling for offline/timeout
                _error.value = when (e) {
                    is UnknownHostException -> "No network connection. Try entering a manual book."
                    is SocketTimeoutException -> "Network timeout. Please check your internet."
                    else -> "An unexpected error occurred. Please try again."
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🔹 Fetch Description — Phase 3 / 4
    fun fetchDescription(workKey: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val response = api.getBookDetails(workKey)
                val descText = when (response.description) {
                    is String -> response.description
                    is Map<*, *> -> response.description["value"] as? String
                    else -> null
                }
                onResult(descText)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(null)
            }
        }
    }
}
