package com.example.androidpractice.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.androidpractice.data.model.FilmFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Расширение для Context — создаёт единственный экземпляр DataStore на всё приложение
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "film_filters")

class FilterPreferences(private val context: Context) {
    // Ключи для хранения значений в DataStore
    companion object {
        val KEY_GENRE = stringPreferencesKey("genre")
        val KEY_MIN_RATING = doublePreferencesKey("min_rating")
        val KEY_YEAR = intPreferencesKey("year")
    }

    // Flow — при каждом изменении DataStore все подписчики получат новые данные
    val filterFlow: Flow<FilmFilter> = context.dataStore.data.map { prefs ->
        FilmFilter(
            genre = prefs[KEY_GENRE],
            minRatingKp = prefs[KEY_MIN_RATING],
            year = prefs[KEY_YEAR]
        )
    }

    suspend fun saveFilter(filter: FilmFilter) {
        context.dataStore.edit { prefs ->
            // Если значение null — удаляем ключ (иначе DataStore хранит старое значение)
            if (filter.genre != null) prefs[KEY_GENRE] = filter.genre
            else prefs.remove(KEY_GENRE)

            if (filter.minRatingKp != null) prefs[KEY_MIN_RATING] = filter.minRatingKp
            else prefs.remove(KEY_MIN_RATING)

            if (filter.year != null) prefs[KEY_YEAR] = filter.year
            else prefs.remove(KEY_YEAR)
        }
    }

    suspend fun clearFilter() {
        context.dataStore.edit { it.clear() }
    }
}
