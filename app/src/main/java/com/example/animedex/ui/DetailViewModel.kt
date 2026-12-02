package com.example.animedex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animedex.data.AnimeDao
import com.example.animedex.data.AnimeWithGenres
import com.example.animedex.data.CharacterWithVoice
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DetailViewModel(
    animeId: Int,
    dao: AnimeDao
) : ViewModel() {

    val detail: StateFlow<AnimeWithGenres?> = dao.detail(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val studio: StateFlow<String?> = dao.getStudio(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val characters: StateFlow<List<CharacterWithVoice>> = dao.getMainCharacters(animeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}