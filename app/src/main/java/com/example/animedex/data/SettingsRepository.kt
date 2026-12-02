package com.example.animedex.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

enum class SortOrder { RANK, SCORE, POPULARITY }

data class UserSettings(
    val sort: SortOrder = SortOrder.RANK,
    val minScore: Float = 0f,
    val darkTheme: Boolean = false,
    val favorites: Set<Int> = emptySet()
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val SORT = stringPreferencesKey("sort")
        val MIN_SCORE = floatPreferencesKey("min_score")
        val DARK = booleanPreferencesKey("dark_theme")
        val FAVORITES = stringSetPreferencesKey("favorites")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            sort = SortOrder.valueOf(p[Keys.SORT] ?: SortOrder.RANK.name),
            minScore = p[Keys.MIN_SCORE] ?: 0f,
            darkTheme = p[Keys.DARK] ?: false,
            favorites = p[Keys.FAVORITES].orEmpty().map { it.toInt() }.toSet()
        )
    }

    suspend fun setSort(sort: SortOrder) {
        context.dataStore.edit { it[Keys.SORT] = sort.name }
    }

    suspend fun setMinScore(score: Float) {
        context.dataStore.edit { it[Keys.MIN_SCORE] = score }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.DARK] = dark }
    }

    suspend fun toggleFavorite(id: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES].orEmpty()
            val idStr = id.toString()
            prefs[Keys.FAVORITES] = if (idStr in current) current - idStr else current + idStr
        }
    }
}