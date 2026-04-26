package com.example.androidpractice.domain.repository

import com.example.androidpractice.data.model.Film
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getFavorites(): Flow<List<Film>>
    suspend fun addToFavorites(film: Film)
    suspend fun removeFromFavorites(film: Film)
    suspend fun isFavorite(filmId: Int): Boolean
}
