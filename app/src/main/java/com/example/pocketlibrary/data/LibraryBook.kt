package com.example.pocketlibrary.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//  Entity for local Room database table
@Entity(tableName = "library_books")
data class LibraryBook(
    @PrimaryKey val id: String,        // unique key (e.g., title + year)
    val title: String?,
    val author: String?,
    val year: Int?,
    val coverId: Int?,
    val imageUri: String? = null       //  new field for local photo URI
)
