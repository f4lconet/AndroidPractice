package com.example.androidpractice.films.info

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.network.NetworkClient
import com.example.androidpractice.data.repository.FilmsRepositoryImpl
import com.example.androidpractice.domain.usecase.GetFilmByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilmInfoUiState(
    val film: Film? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class FilmInfoViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val filmId: Int = checkNotNull(savedStateHandle["filmId"])

    private val getFilmByIdUseCase = GetFilmByIdUseCase(
        FilmsRepositoryImpl(NetworkClient.kinopoiskApi)
    )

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
                    _uiState.value = _uiState.value.copy(
                        film = film,
                        isLoading = false,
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
}