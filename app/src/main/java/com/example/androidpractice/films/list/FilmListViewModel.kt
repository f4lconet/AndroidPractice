package com.example.androidpractice.films.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.AppModule
import com.example.androidpractice.cache.FilterBadgeCache
import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.model.FilmFilter
import com.example.androidpractice.domain.usecase.GetFilmsUseCase
import com.example.androidpractice.domain.usecase.GetFiltersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class FilmsListUiState(
    val films: List<Film> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasActiveFilter: Boolean = false
)

class FilmsListViewModel(
    private val getFilmsUseCase: GetFilmsUseCase,
    private val getFiltersUseCase: GetFiltersUseCase,
    private val badgeCache: FilterBadgeCache
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilmsListUiState())
    val uiState: StateFlow<FilmsListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getFiltersUseCase().collect { filter ->
                val isActive = filter.isActive
                badgeCache.setFilterActive(isActive)
                _uiState.value = _uiState.value.copy(hasActiveFilter = isActive)
                loadFilms(filter)
            }
        }
    }

    fun loadFilms(filter: FilmFilter = FilmFilter()) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val films = getFilmsUseCase(filter)
                _uiState.value = _uiState.value.copy(
                    films = films,
                    isLoading = false,
                    hasActiveFilter = filter.isActive
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Ошибка загрузки фильмов"
                )
            }
        }
    }
}