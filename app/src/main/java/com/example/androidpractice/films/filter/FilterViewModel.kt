package com.example.androidpractice.films.filter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.AppModule
import com.example.androidpractice.data.model.FilmFilter
import com.example.androidpractice.domain.usecase.ClearFiltersUseCase
import com.example.androidpractice.domain.usecase.GetFiltersUseCase
import com.example.androidpractice.domain.usecase.SaveFiltersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FilterUiState(
    val genre: String = "",
    val minRating: String = "", // String чтобы удобно вводить в TextField
    val year: String = ""
)

class FilterViewModel : ViewModel() {

    private val getFiltersUseCase = GetFiltersUseCase(AppModule.filterPreferences)
    private val saveFiltersUseCase = SaveFiltersUseCase(AppModule.filterPreferences)
    private val clearFiltersUseCase = ClearFiltersUseCase(AppModule.filterPreferences)
    private val badgeCache = AppModule.filterBadgeCache

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState: StateFlow<FilterUiState> = _uiState.asStateFlow()

    init {
        // Загружаем сохраненные фильтры при открытии экрана
        viewModelScope.launch {
            getFiltersUseCase().collect { filter ->
                _uiState.value = FilterUiState(
                    genre = filter.genre ?: "",
                    minRating = filter.minRatingKp?.toString() ?: "",
                    year = filter.year?.toString() ?: ""
                )
            }
        }
    }

    fun onGenreChange(value: String) {
        _uiState.value = _uiState.value.copy(genre = value)
    }

    fun onMinRatingChange(value: String) {
        // Разрешаем только цифры и точку
        if (value.isEmpty() || value.matches(Regex("^\\d{0,2}(\\.\\d?)?$"))) {
            _uiState.value = _uiState.value.copy(minRating = value)
        }
    }

    fun onYearChange(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d{0,4}$"))) {
            _uiState.value = _uiState.value.copy(year = value)
        }
    }

    // Вызывается при нажатии "Готово" — сохраняет фильтры и обновляет
    fun saveAndApply(onDone: () -> Unit) {
        viewModelScope.launch {
            val filter = FilmFilter(
                genre = _uiState.value.genre.trim().ifEmpty { null },
                minRatingKp = _uiState.value.minRating.toDoubleOrNull(),
                year = _uiState.value.year.toIntOrNull()
            )
            saveFiltersUseCase(filter)
            badgeCache.setFilterActive(filter.isActive)
            onDone()
        }
    }

    fun clearAll(onDone: () -> Unit) {
        viewModelScope.launch {
            clearFiltersUseCase()
            badgeCache.setFilterActive(false)
            onDone()
        }
    }
}
