package com.example.androidpractice.films.info

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.AppModule
import com.example.androidpractice.data.model.Film
import com.example.androidpractice.domain.usecase.AddToFavoritesUseCase
import com.example.androidpractice.domain.usecase.GetFilmByIdUseCase
import com.example.androidpractice.domain.usecase.IsFilmFavoriteUseCase
import com.example.androidpractice.domain.usecase.RemoveFromFavoritesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilmInfoUiState(
    val film: Film? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isFavorite: Boolean = false
)

class FilmInfoViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val filmId: Int = checkNotNull(savedStateHandle["filmId"])

    private val getFilmByIdUseCase = GetFilmByIdUseCase(AppModule.filmsRepository)
    private val addToFavoritesUseCase = AddToFavoritesUseCase(AppModule.favoritesRepository)
    private val removeFromFavoritesUseCase = RemoveFromFavoritesUseCase(AppModule.favoritesRepository)
    private val isFilmFavoriteUseCase = IsFilmFavoriteUseCase(AppModule.favoritesRepository)

    private val _uiState = MutableStateFlow(FilmInfoUiState())
    val uiState: StateFlow<FilmInfoUiState> = _uiState.asStateFlow()

    init {
        loadFilm()
    }

    private fun loadFilm() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            getFilmByIdUseCase(filmId)
                .onSuccess { film ->
                    val isFav = if (film != null) isFilmFavoriteUseCase(film.id) else false
                    _uiState.value = _uiState.value.copy(
                        film = film,
                        isLoading = false,
                        isFavorite = isFav,
                        error = if (film == null) "Фильм не найден" else null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Ошибка загрузки"
                    )
                }
        }
    }

    fun toggleFavorite() {
        val film = _uiState.value.film ?: return
        viewModelScope.launch {
            if (_uiState.value.isFavorite) {
                removeFromFavoritesUseCase(film)
                _uiState.value = _uiState.value.copy(isFavorite = false)
            } else {
                addToFavoritesUseCase(film)
                _uiState.value = _uiState.value.copy(isFavorite = true)
            }
        }
    }
}