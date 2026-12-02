package com.example.animedex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animedex.data.AnimeDao
import com.example.animedex.data.AnimeEntity
import com.example.animedex.data.SettingsRepository
import com.example.animedex.data.SortOrder
import com.example.animedex.data.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val dao: AnimeDao,
    private val repo: SettingsRepository
) : ViewModel() {

    val query = MutableStateFlow("")

    val settings: StateFlow<UserSettings> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    val animes: StateFlow<List<AnimeEntity>> = combine(
        query.debounce(300),
        settings
    ) { text, prefs ->
        Triple(text, prefs.minScore.toDouble(), prefs.sort.name)
    }.flatMapLatest { (text, minScore, sort) ->
        dao.searchFiltered(text, minScore, sort)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteAnimes: StateFlow<List<AnimeEntity>> = settings
        .flatMapLatest { prefs ->
            if (prefs.favorites.isEmpty()) flowOf(emptyList())
            else dao.getFavorites(prefs.favorites.toList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setSort(sort: SortOrder) = viewModelScope.launch { repo.setSort(sort) }
    fun setMinScore(score: Float) = viewModelScope.launch { repo.setMinScore(score) }
    fun setDarkTheme(dark: Boolean) = viewModelScope.launch { repo.setDarkTheme(dark) }
    fun toggleFavorite(id: Int) = viewModelScope.launch { repo.toggleFavorite(id) }
}