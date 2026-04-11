package com.example.androidpractice.data.model

data class FilmFilter(
    val genre: String? = null,
    val minRatingKp: Double? = null,
    val year: Int? = null
) {
    // Фильтр считается активным если хотя бы одно поле заполнено
    val isActive: Boolean
        get() = genre != null || minRatingKp != null || year != null
}
