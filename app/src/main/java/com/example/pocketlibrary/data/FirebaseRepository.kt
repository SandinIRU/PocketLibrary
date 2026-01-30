package com.example.pocketlibrary.repository

import android.net.Uri
import android.util.Log
import com.example.pocketlibrary.data.LibraryBook
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val collection = db.collection("books")

    // 🔹 Upload image to Firebase Storage and get its URL
    suspend fun uploadImageAndGetUrl(imageUri: String): String? {
        return try {
            val uri = Uri.parse(imageUri)
            val ref = storage.reference.child(
                "book_covers/${uri.lastPathSegment ?: System.currentTimeMillis()}.jpg"
            )
            ref.putFile(uri).await()
            ref.downloadUrl.await().toString()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("Firebase", "🔥 uploadImageAndGetUrl() error: ${e.message}")
            null
        }
    }

    //  Updated: upload or update a book in Firestore (with imageUrl)
    suspend fun uploadBook(book: LibraryBook) {
        try {
            var finalBook = book

            // 🔹 If imageUri points to local content (e.g., gallery or camera), upload it first
            if (!book.imageUri.isNullOrBlank() && book.imageUri.startsWith("content://")) {
                val downloadUrl = uploadImageAndGetUrl(book.imageUri)
                if (downloadUrl != null) {
                    finalBook = book.copy(imageUri = downloadUrl)
                }
            }

            val safeId = book.id.ifBlank {
                "${book.title}_${System.currentTimeMillis()}"
            }

            collection.document(safeId)
                .set(finalBook)
                .addOnSuccessListener {
                    Log.d(
                        "Firebase",
                        " Saved '${finalBook.title}' with imageUri=${finalBook.imageUri}"
                    )
                }
                .addOnFailureListener { e ->
                    Log.e("Firebase", "❌ Failed to save book '${finalBook.title}'", e)
                }
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("Firebase", "🔥 uploadBook() error: ${e.message}")
        }
    }

    //  Delete a book from Firestore
    suspend fun deleteBook(id: String) {
        try {
            collection.document(id).delete().await()
            Log.d("Firebase", "🗑️ Deleted book ID=$id")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("Firebase", "🔥 deleteBook() error: ${e.message}")
        }
    }

    //  Fetch all books (including those with remote image URLs)
    suspend fun fetchAllBooks(): List<LibraryBook> {
        return try {
            val snapshot = collection.get().await()
            val books = snapshot.toObjects(LibraryBook::class.java)
            Log.d("Firebase", "📚 Fetched ${books.size} books from Firestore")
            books
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("Firebase", "🔥 fetchAllBooks() error: ${e.message}")
            emptyList()
        }
    }

    //  Optional: Simple addBook() for non-suspend callers (UI threads)
    fun addBook(book: LibraryBook) {
        val safeId = book.id.ifBlank {
            "${book.title}_${System.currentTimeMillis()}"
        }

        collection.document(safeId)
            .set(book)
            .addOnSuccessListener {
                Log.d("Firebase", "✅ Book saved with imageUri: ${book.imageUri}")
            }
            .addOnFailureListener {
                Log.e("Firebase", "❌ Failed to save book", it)
            }
    }
}
