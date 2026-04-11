package com.example.androidpractice.navigation

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.androidpractice.films.favorites.FavoritesScreen
import com.example.androidpractice.films.filter.FilterScreen
import com.example.androidpractice.films.info.FilmInfoScreen
import com.example.androidpractice.films.list.FilmsListScreen
import com.example.androidpractice.profile.ProfileEditScreen
import com.example.androidpractice.profile.ProfileScreen
import com.example.androidpractice.profile.ProfileViewModel

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnrememberedGetBackStackEntry")
@Composable
fun NavGraph() {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // BottomBar скрываем на экранах деталей и фильтра
    val showBottomBar = BottomNavigationItems.all.any {
        it.route == currentDestination?.route
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomNavigationItems.all.forEach { item ->
                        NavigationBarItem(
                            icon = {
                                Icon(imageVector = item.icon, contentDescription = item.title)
                            },
                            label = { Text(item.title) },
                            selected = currentDestination?.hierarchy?.any {
                                it.route == item.route
                            } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.FILMS_LIST,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = Routes.FILMS_LIST) {
                FilmsListScreen(
                    onFilmClick = { filmId ->
                        navController.navigate(Routes.filmInfo(filmId))
                    },
                    onFilterClick = {
                        navController.navigate(Routes.FILTER)
                    }
                )
            }

            composable(
                route = Routes.FILM_INFO,
                arguments = listOf(navArgument("filmId") { type = NavType.IntType })
            ) {
                FilmInfoScreen(onBackClick = { navController.popBackStack() })
            }

            composable(route = Routes.FILTER) {
                FilterScreen(
                    onBack = { navController.popBackStack() },
                    // После применения — возвращаемся и список сам перечитает DataStore
                    onApply = { navController.popBackStack() }
                )
            }

            composable(route = Routes.FAVORITES) {
                FavoritesScreen(
                    onFilmClick = { filmId ->
                        navController.navigate(Routes.filmInfo(filmId))
                    }
                )
            }

            composable(route = Routes.PROFILE) {
                val profileEntry = navController.getBackStackEntry(Routes.PROFILE)
                val profileViewModel: ProfileViewModel = viewModel(profileEntry)

                ProfileScreen(
                    onEditClick = { navController.navigate(Routes.PROFILE_EDIT) },
                    viewModel = profileViewModel
                )
            }

            composable(route = Routes.PROFILE_EDIT) {
                val profileEntry = navController.getBackStackEntry(Routes.PROFILE)
                val profileViewModel: ProfileViewModel = viewModel(profileEntry)

                ProfileEditScreen(
                    onBack = { navController.popBackStack() },
                    viewModel = profileViewModel
                )
            }
        }
    }
}