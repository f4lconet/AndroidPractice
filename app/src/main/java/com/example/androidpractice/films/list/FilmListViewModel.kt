package com.example.androidpractice.films.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.data.MockFilmsData
import com.example.androidpractice.data.model.Film
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilmsListUiState(
    val films: List<Film> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class FilmsListViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(FilmsListUiState())

    val uiState: StateFlow<FilmsListUiState> = _uiState.asStateFlow()

    init {
        loadFilms()
    }

    private fun loadFilms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            delay(500) //задержка, потом поменять на api запрос

            val films = MockFilmsData.getAllFilms()

            _uiState.value = _uiState.value.copy(
                films = films,
                isLoading = false
            )
        }
    }
}

