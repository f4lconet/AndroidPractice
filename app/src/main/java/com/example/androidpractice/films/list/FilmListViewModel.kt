package com.example.androidpractice.films.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.network.NetworkClient
import com.example.androidpractice.data.repository.FilmsRepositoryImpl
import com.example.androidpractice.domain.usecase.GetFilmsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilmsListUiState(
    val films: List<Film> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class FilmsListViewModel : ViewModel() {
    private val getFilmsUseCase = GetFilmsUseCase(
        FilmsRepositoryImpl(NetworkClient.kinopoiskApi)
    )

    private val _uiState = MutableStateFlow(FilmsListUiState())
    val uiState: StateFlow<FilmsListUiState> = _uiState.asStateFlow()

    init {
        loadFilms()
    }

    fun loadFilms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            getFilmsUseCase()
                .onSuccess { films ->
                    _uiState.value = _uiState.value.copy(films = films, isLoading = false)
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