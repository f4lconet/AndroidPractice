package com.example.androidpractice.films.info

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class FilmInfoViewModel(
    private val filmId: Int,
    private val getFilmByIdUseCase: GetFilmByIdUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val isFilmFavoriteUseCase: IsFilmFavoriteUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilmInfoUiState())
    val uiState: StateFlow<FilmInfoUiState> = _uiState.asStateFlow()

    init {
        loadFilm()
    }

    private fun loadFilm() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val film = getFilmByIdUseCase(filmId)
                val isFav = if (film != null) isFilmFavoriteUseCase(film.id) else false

                _uiState.value = _uiState.value.copy(
                    film = film,
                    isLoading = false,
                    isFavorite = isFav,
                    error = if (film == null) "Фильм не найден" else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Ошибка загрузки фильма"
                )
            }
        }
    }

    fun toggleFavorite() {
        val film = _uiState.value.film ?: return
        viewModelScope.launch {
            try {
                if (_uiState.value.isFavorite) {
                    removeFromFavoritesUseCase(film)
                    _uiState.value = _uiState.value.copy(isFavorite = false)
                } else {
                    addToFavoritesUseCase(film)
                    _uiState.value = _uiState.value.copy(isFavorite = true)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}