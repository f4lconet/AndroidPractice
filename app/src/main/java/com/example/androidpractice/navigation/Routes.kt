package com.example.androidpractice.navigation

object Routes {
    const val FILMS_LIST = "films_list"
    const val FILM_INFO = "film_info/{filmId}"
    const val FAVORITES = "favorites"
    const val FILTER = "filter"
    const val PROFILE = "profile"
    const val PROFILE_EDIT = "profile_edit"

    fun filmInfo(id: Int) = "film_info/$id"
}