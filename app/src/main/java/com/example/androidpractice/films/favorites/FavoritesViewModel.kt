package com.example.androidpractice.films.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.AppModule
import com.example.androidpractice.data.model.Film
import com.example.androidpractice.domain.usecase.GetFavoritesUseCase
import com.example.androidpractice.domain.usecase.RemoveFromFavoritesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val films: List<Film> = emptyList(),
    val isEmpty: Boolean = false
)

class FavoritesViewModel : ViewModel() {

    private val getFavoritesUseCase = GetFavoritesUseCase(AppModule.favoritesRepository)
    private val removeFromFavoritesUseCase = RemoveFromFavoritesUseCase(AppModule.favoritesRepository)

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        // Flow из Room — обновляется автоматически при любом изменении в БД
        viewModelScope.launch {
            getFavoritesUseCase().collect { films ->
                _uiState.value = FavoritesUiState(
                    films = films,
                    isEmpty = films.isEmpty()
                )
            }
        }
    }

    fun removeFromFavorites(film: Film) {
        viewModelScope.launch {
            removeFromFavoritesUseCase(film)
        }
    }
}
