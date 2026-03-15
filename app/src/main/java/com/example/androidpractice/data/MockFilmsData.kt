package com.example.androidpractice.data

import com.example.androidpractice.data.model.Film
import kotlin.Int

object MockFilmsData {
    private val films = listOf(
        Film(
            id = 1,
            name = "Джентльмены",
            alternativeName = "The Gentlemen",
            description = "Талантливый выпускник Оксфорда, применив свой уникальный ум и невиданную дерзость, придумал нелегальную схему обогащения с использованием поместья обедневшей английской аристократии. Однако когда он решает продать свой бизнес влиятельному клану миллиардеров из США, на его пути встают не менее обаятельные, но жесткие джентльмены. Намечается обмен любезностями, который точно не обойдется без перестрелок и парочки несчастных случаев.",
            year = 2019,
            movieLength = 113,
            ratingKp = 8.7,
            ratingImdb = 7.8,
            genres = listOf("Комедия","Криминал","Боевик"),
            countries = listOf("США","Великобритания"),
            posterUrl = "https://12-kanal.ru/upload/iblock/608/4.jpg"
        ),
        Film(
            id = 2,
            name = "1+1",
            alternativeName = "The Intouchables",
            description = "Аристократ на коляске нанимает в сиделки бывшего заключенного. Искрометная французская комедия с Омаром Си",
            year = 2011,
            movieLength = 112,
            ratingKp = 8.9,
            ratingImdb = 8.5,
            genres = listOf("Комедия", "Драма"),
            countries = listOf("Франция"),
            posterUrl = "https://static.okko.tv/images/v4/ceb0560c-2fd8-469d-99da-47f164c49e2f?scale=1&quality=80"
        )
    )

    fun getAllFilms(): List<Film> = films

    fun getFilmById(id: Int): Film? = films.find { it.id == id }
}