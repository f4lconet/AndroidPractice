package com.example.androidpractice.films.info

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.data.MockFilmsData
import com.example.androidpractice.data.model.Film
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilmInfoUiState (
    val film: Film? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class FilmInfoViewModel(savedStateHandle: SavedStateHandle): ViewModel() {
    private val filmId: Int = checkNotNull(savedStateHandle["filmId"])

    private val _uiState = MutableStateFlow(FilmInfoUiState())
    val uiState: StateFlow<FilmInfoUiState> = _uiState.asStateFlow()

    init {
        loadFilm()
    }

    private fun loadFilm() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val film = MockFilmsData.getFilmById(filmId)

            _uiState.value = _uiState.value.copy(
                film = film,
                isLoading = false,
                error = if (film == null) "Фильм не найден" else null
            )
        }
    }
}