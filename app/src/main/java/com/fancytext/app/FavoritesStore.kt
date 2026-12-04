package com.fancytext.app

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoriteDataStore: DataStore<Preferences> by preferencesDataStore(name = "fancy_text_favorites")

class FavoritesStore(private val context: Context) {

    val favorites: Flow<Set<String>> = context.favoriteDataStore.data.map { preferences ->
        FancyStyles.all
            .map { it.id }
            .filter { id -> preferences[booleanPreferencesKey("favorite_$id")] == true }
            .toSet()
    }

    suspend fun toggle(styleId: String) {
        context.favoriteDataStore.edit { preferences ->
            val key = booleanPreferencesKey("favorite_$styleId")
            if (preferences[key] == true) {
                preferences.remove(key)
            } else {
                preferences[key] = true
            }
        }
    }
}
