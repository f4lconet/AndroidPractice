package com.example.androidpractice.domain.usecase

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.domain.repository.FilmsRepository

class GetFilmByIdUseCase(private val repository: FilmsRepository) {
    suspend operator fun invoke(id: Int): Result<Film?> {
        return runCatching {
            repository.getFilmById(id)
        }
    }
}