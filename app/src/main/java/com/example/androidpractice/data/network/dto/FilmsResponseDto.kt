package com.example.androidpractice.data.network.dto

import com.google.gson.annotations.SerializedName

data class FilmsResponseDto(
    @SerializedName("docs") val docs: List<FilmDto>?,
    @SerializedName("total") val total: Int?,
    @SerializedName("page") val page: Int?,
    @SerializedName("pages") val pages: Int?,
    @SerializedName("limit") val limit: Int?
)