package com.example.androidpractice.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity — Room создаст таблицу с именем "favorite_films"
// Каждое поле = колонка в таблице
@Entity(tableName = "favorite_films")
data class FavoriteFilmEntity(
    @PrimaryKey val id: Int, // @PrimaryKey — первичный ключ, Room не допустит дубликатов
    val name: String?,
    val alternativeName: String?,
    val description: String?,
    val year: Int?,
    val movieLength: Int?,
    val ratingKp: Double?,
    val ratingImdb: Double?,
    val genres: String, // List<String> хранится как JSON-строка через TypeConverter
    val countries: String,
    val posterUrl: String?
)
