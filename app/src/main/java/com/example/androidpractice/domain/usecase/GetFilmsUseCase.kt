package com.example.androidpractice.domain.usecase

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.model.FilmFilter
import com.example.androidpractice.domain.repository.FilmsRepository

class GetFilmsUseCase(private val repository: FilmsRepository) {
    suspend operator fun invoke(filter: FilmFilter = FilmFilter()): Result<List<Film>> {
        return runCatching {
            repository.getFilms(filter)
        }
    }
}