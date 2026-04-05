package com.example.androidpractice.cache

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Класс (не object) — создаётся один раз в AppModule и передаётся через DI.
// Хранит информацию о бейдже только в памяти — сбрасывается при закрытии приложения.
class FilterBadgeCache {
    private val _hasActiveFilter = MutableStateFlow(false)
    val hasActiveFilter: StateFlow<Boolean> = _hasActiveFilter.asStateFlow()

    fun setFilterActive(isActive: Boolean) {
        _hasActiveFilter.value = isActive
    }
}
