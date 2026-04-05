package com.example.androidpractice.domain.usecase

import com.example.androidpractice.data.local.datastore.FilterPreferences
import com.example.androidpractice.data.model.FilmFilter
import kotlinx.coroutines.flow.Flow

class GetFiltersUseCase(private val prefs: FilterPreferences) {
    operator fun invoke(): Flow<FilmFilter> = prefs.filterFlow
}

class SaveFiltersUseCase(private val prefs: FilterPreferences) {
    suspend operator fun invoke(filter: FilmFilter) = prefs.saveFilter(filter)
}

class ClearFiltersUseCase(private val prefs: FilterPreferences) {
    suspend operator fun invoke() = prefs.clearFilter()
}
