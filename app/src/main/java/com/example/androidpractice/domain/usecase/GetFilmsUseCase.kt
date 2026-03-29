package com.example.androidpractice.domain.usecase

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.domain.repository.FilmsRepository

// UseCase — один класс, одна задача
// operator fun invoke позволяет вызывать как функцию: getFilmsUseCase()
// Result оборачивает и успех и ошибку в один тип — ViewModel не крашится
class GetFilmsUseCase(private val repository: FilmsRepository) {
    suspend operator fun invoke(genre: String? = null): Result<List<Film>> {
        return runCatching {
            repository.getFilms(genre)
        }
    }
}