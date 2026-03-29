package com.example.androidpractice.data.network

import com.example.androidpractice.data.network.dto.FilmDto
import com.example.androidpractice.data.network.dto.FilmsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface KinopoiskApi {
    @GET("v1.4/movie")
    suspend fun getFilms(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("genres.name") genre: String? = null,
        @Query("year") year: Int? = null,
        @Query("rating.kp") minRating: String? = null,
        @Query("sortField") sortField: String = "rating.kp",
        @Query("sortType") sortType: Int = -1
    ): FilmsResponseDto

    @GET("v1.4/movie/{id}")
    suspend fun getFilmById(
        @Path("id") id: Int
    ): FilmDto
}