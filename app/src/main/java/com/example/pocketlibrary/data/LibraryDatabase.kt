package com.example.pocketlibrary.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [LibraryBook::class], version = 1)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
}
