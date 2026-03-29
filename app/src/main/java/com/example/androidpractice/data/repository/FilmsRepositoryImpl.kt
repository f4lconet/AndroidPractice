package com.example.androidpractice.data.repository

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.network.KinopoiskApi
import com.example.androidpractice.data.network.dto.FilmDto
import com.example.androidpractice.domain.repository.FilmsRepository

// Реализация репозитория — знает про API, умеет маппить DTO → доменную модель
// Живет в data-слое, а не в domain
class FilmsRepositoryImpl(
    private val api: KinopoiskApi
) : FilmsRepository {

    override suspend fun getFilms(genre: String?): List<Film> {
        val response = api.getFilms(genre = genre)
        return response.docs?.mapNotNull { it.toDomain() } ?: emptyList()
    }

    override suspend fun getFilmById(id: Int): Film? {
        return api.getFilmById(id).toDomain()
    }
}

// Extension-функция: преобразует FilmDto -> Film (доменная модель)
// Живет рядом с репозиторием, не загрязняет доменный слой знанием о DTO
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