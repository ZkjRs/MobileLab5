package com.example.flightsearch.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flight_search_preferences",
)

class UserPreferencesDataSource(context: Context) {

    private val dataStore = context.dataStore

    val searchQuery: Flow<String> = dataStore.data.map { preferences ->
        preferences[SEARCH_QUERY_KEY].orEmpty()
    }

    suspend fun saveSearchQuery(query: String) {
        dataStore.edit { preferences ->
            if (query.isBlank()) {
                preferences.remove(SEARCH_QUERY_KEY)
            } else {
                preferences[SEARCH_QUERY_KEY] = query
            }
        }
    }

    private companion object {
        val SEARCH_QUERY_KEY = stringPreferencesKey("search_query")
    }
}
