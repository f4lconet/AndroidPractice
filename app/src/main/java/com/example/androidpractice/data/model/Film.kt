package com.example.androidpractice.data.model

data class Film (
    val id: Int,
    val name: String?,
    val alternativeName: String?,
    val description: String?,
    val year: Int?,
    val movieLength: Int?,
    val ratingKp: Double?,
    val ratingImdb: Double?,
    val genres: List<String>,
    val countries: List<String>,
    val posterUrl: String?
)