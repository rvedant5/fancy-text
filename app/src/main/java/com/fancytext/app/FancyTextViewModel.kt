package com.fancytext.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FancyTextViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritesStore = FavoritesStore(application.applicationContext)
    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text.asStateFlow()

    val favorites: StateFlow<Set<String>> = favoritesStore.favorites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

    fun setText(value: String) {
        _text.value = value.take(5_000)
    }

    fun toggleFavorite(styleId: String) {
        viewModelScope.launch {
            favoritesStore.toggle(styleId)
        }
    }
}
