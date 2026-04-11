package com.example.androidpractice.data.repository

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.model.FilmFilter
import com.example.androidpractice.data.network.KinopoiskApi
import com.example.androidpractice.data.network.dto.FilmDto
import com.example.androidpractice.domain.repository.FilmsRepository

class FilmsRepositoryImpl(
    private val api: KinopoiskApi
) : FilmsRepository {

    override suspend fun getFilms(filter: FilmFilter): List<Film> {
        // Если minRatingKp задан — формируем строку диапазона "7.5-10"
        val ratingParam = filter.minRatingKp?.let { "${it}-10" }

        val response = api.getFilms(
            genre = filter.genre,
            year = filter.year,
            minRating = ratingParam
        )
        return response.docs?.mapNotNull { it.toDomain() } ?: emptyList()
    }

    override suspend fun getFilmById(id: Int): Film? {
        return api.getFilmById(id).toDomain()
    }
}

private fun FilmDto.toDomain(): Film? {
    val safeId = id ?: return null
    return Film(
        id = safeId,
        name = name,
        alternativeName = alternativeName,
        description = description,
        year = year,
        movieLength = movieLength,
        ratingKp = rating?.kp,
        ratingImdb = rating?.imdb,
        genres = genres?.mapNotNull { it.name } ?: emptyList(),
        countries = countries?.mapNotNull { it.name } ?: emptyList(),
        posterUrl = poster?.url
    )
}