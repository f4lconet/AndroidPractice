package com.example.androidpractice.data.network.dto

import com.google.gson.annotations.SerializedName

data class FilmDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("alternativeName") val alternativeName: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("year") val year: Int?,
    @SerializedName("movieLength") val movieLength: Int?,
    @SerializedName("rating") val rating: RatingDto?,
    @SerializedName("genres") val genres: List<ItemNameDto>?,
    @SerializedName("countries") val countries: List<ItemNameDto>?,
    @SerializedName("poster") val poster: PosterDto?
)

data class RatingDto(
    @SerializedName("kp") val kp: Double?,
    @SerializedName("imdb") val imdb: Double?
)

data class ItemNameDto(
    @SerializedName("name") val name: String?
)

data class PosterDto(
    @SerializedName("url") val url: String?,
    @SerializedName("previewUrl") val previewUrl: String?
)