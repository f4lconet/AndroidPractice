package com.example.androidpractice.data.repository

import com.example.androidpractice.data.local.room.FavoriteFilmDao
import com.example.androidpractice.data.local.room.FavoriteFilmEntity
import com.example.androidpractice.data.model.Film
import com.example.androidpractice.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepositoryImpl(
    private val dao: FavoriteFilmDao
) : FavoritesRepository {
    // map преобразует Flow<List<Entity>> в Flow<List<Film>>
    override fun getFavorites(): Flow<List<Film>> {
        return dao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addToFavorites(film: Film) {
        dao.addToFavorites(film.toEntity())
    }

    override suspend fun removeFromFavorites(film: Film) {
        dao.removeFromFavorites(film.toEntity())
    }

    override suspend fun isFavorite(filmId: Int): Boolean {
        return dao.isFavorite(filmId) > 0
    }
}

// Entity -> доменная модель
private fun FavoriteFilmEntity.toDomain() = Film(
    id = id,
    name = name,
    alternativeName = alternativeName,
    description = description,
    year = year,
    movieLength = movieLength,
    ratingKp = ratingKp,
    ratingImdb = ratingImdb,
    genres = genres.split(",").filter { it.isNotEmpty() },
    countries = countries.split(",").filter { it.isNotEmpty() },
    posterUrl = posterUrl
)

// Доменная модель -> Entity для сохранения в Room
private fun Film.toEntity() = FavoriteFilmEntity(
    id = id,
    name = name,
    alternativeName = alternativeName,
    description = description,
    year = year,
    movieLength = movieLength,
    ratingKp = ratingKp,
    ratingImdb = ratingImdb,
    genres = genres.joinToString(","),
    countries = countries.joinToString(","),
    posterUrl = posterUrl
)
