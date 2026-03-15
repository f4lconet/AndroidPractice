package com.example.androidpractice.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavigationItems(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Films: BottomNavigationItems(
        route = Routes.FILMS_LIST,
        title = "Фильмы",
        icon = Icons.Default.Menu
    )

    object Favorites : BottomNavigationItems(
        route = Routes.FAVORITES,
        title = "Избранное",
        icon = Icons.Default.Favorite
    )

    object Profile : BottomNavigationItems(
        route = Routes.PROFILE,
        title = "Профиль",
        icon = Icons.Default.Person
    )

    companion object {
        val all = listOf(Films, Favorites, Profile)
    }
}