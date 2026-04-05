package com.example.androidpractice.domain.usecase

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritesUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(): Flow<List<Film>> = repository.getFavorites()
}

class AddToFavoritesUseCase(private val repository: FavoritesRepository) {
    suspend operator fun invoke(film: Film) = repository.addToFavorites(film)
}

class RemoveFromFavoritesUseCase(private val repository: FavoritesRepository) {
    suspend operator fun invoke(film: Film) = repository.removeFromFavorites(film)
}

class IsFilmFavoriteUseCase(private val repository: FavoritesRepository) {
    suspend operator fun invoke(filmId: Int): Boolean = repository.isFavorite(filmId)
}
