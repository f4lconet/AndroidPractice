package com.example.androidpractice.films.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.AppModule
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

class FilmsListViewModel : ViewModel() {

    private val getFilmsUseCase = GetFilmsUseCase(AppModule.filmsRepository)
    private val getFiltersUseCase = GetFiltersUseCase(AppModule.filterPreferences)
    private val badgeCache = AppModule.filterBadgeCache

    private val _uiState = MutableStateFlow(FilmsListUiState())
    val uiState: StateFlow<FilmsListUiState> = _uiState.asStateFlow()

    init {
        // следим за изменениями фильтров в реальном времени
        viewModelScope.launch {
            getFiltersUseCase().collect { filter ->
                val isActive = filter.isActive

                // Обновляем бейдж сразу
                badgeCache.setFilterActive(isActive)

                // Обновляем состояние UI (бейдж виден сразу, даже пока грузится список)
                _uiState.value = _uiState.value.copy(hasActiveFilter = isActive)

                // Перезагружаем фильмы с новыми фильтрами
                loadFilms(filter)
            }
        }
    }

    fun loadFilms(filter: FilmFilter = FilmFilter()) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            getFilmsUseCase(filter)
                .onSuccess { films ->
                    _uiState.value = _uiState.value.copy(
                        films = films,
                        isLoading = false,
                        hasActiveFilter = filter.isActive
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