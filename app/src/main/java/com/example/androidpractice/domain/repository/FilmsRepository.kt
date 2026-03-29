package com.example.androidpractice.domain.repository

import com.example.androidpractice.data.model.Film

interface FilmsRepository {
    suspend fun getFilms(genre: String? = null): List<Film>
    suspend fun getFilmById(id: Int): Film?
}