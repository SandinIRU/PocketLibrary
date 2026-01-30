package com.example.pocketlibrary.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


val Context.dataStore by preferencesDataStore(name = "user_prefs")

class DataStoreManager(private val context: Context) {

    companion object {
        private val KEY_LAST_QUERY = stringPreferencesKey("last_query")
        private val KEY_SCROLL_INDEX = intPreferencesKey("scroll_index")
        private val KEY_SCROLL_OFFSET = intPreferencesKey("scroll_offset")
    }

    // --- Save ---
    suspend fun saveLastQuery(query: String) {
        context.dataStore.edit { it[KEY_LAST_QUERY] = query }
    }

    suspend fun saveScrollPosition(index: Int, offset: Int) {
        context.dataStore.edit {
            it[KEY_SCROLL_INDEX] = index
            it[KEY_SCROLL_OFFSET] = offset
        }
    }

    // --- Read ---
    val lastQuery: Flow<String> = context.dataStore.data.map { it[KEY_LAST_QUERY] ?: "" }
    val scrollIndex: Flow<Int> = context.dataStore.data.map { it[KEY_SCROLL_INDEX] ?: 0 }
    val scrollOffset: Flow<Int> = context.dataStore.data.map { it[KEY_SCROLL_OFFSET] ?: 0 }
}
