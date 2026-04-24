package com.example.androidpractice.data.mapper

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.network.dto.FilmDto

object FilmMapper {
    fun toDomain(dto: FilmDto): Film? {
        val safeId = dto.id ?: return null
        return Film(
            id = safeId,
            name = dto.name,
            alternativeName = dto.alternativeName,
            description = dto.description,
            year = dto.year,
            movieLength = dto.movieLength,
            ratingKp = dto.rating?.kp,
            ratingImdb = dto.rating?.imdb,
            genres = dto.genres?.mapNotNull { it.name } ?: emptyList(),
            countries = dto.countries?.mapNotNull { it.name } ?: emptyList(),
            posterUrl = dto.poster?.url
        )
    }
}