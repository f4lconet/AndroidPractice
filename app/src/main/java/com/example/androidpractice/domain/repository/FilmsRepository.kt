package com.example.androidpractice.domain.repository

import com.example.androidpractice.data.model.Film
import com.example.androidpractice.data.model.FilmFilter

interface FilmsRepository {
    suspend fun getFilms(filter: FilmFilter = FilmFilter()): List<Film>
    suspend fun getFilmById(id: Int): Film?
}