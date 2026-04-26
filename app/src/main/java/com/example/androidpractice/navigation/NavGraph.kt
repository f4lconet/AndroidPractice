package com.example.androidpractice.navigation

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.androidpractice.AppModule
import com.example.androidpractice.domain.usecase.AddToFavoritesUseCase
import com.example.androidpractice.domain.usecase.GetFilmByIdUseCase
import com.example.androidpractice.domain.usecase.IsFilmFavoriteUseCase
import com.example.androidpractice.domain.usecase.RemoveFromFavoritesUseCase
import com.example.androidpractice.films.favorites.FavoritesScreen
import com.example.androidpractice.films.filter.FilterScreen
import com.example.androidpractice.films.info.FilmInfoScreen
import com.example.androidpractice.films.info.FilmInfoViewModel
import com.example.androidpractice.films.list.FilmsListScreen
import androidx.lifecycle.ViewModelProvider
import com.example.androidpractice.domain.usecase.ClearFiltersUseCase
import com.example.androidpractice.domain.usecase.GetFavoritesUseCase
import com.example.androidpractice.domain.usecase.GetFilmsUseCase
import com.example.androidpractice.domain.usecase.GetFiltersUseCase
import com.example.androidpractice.domain.usecase.SaveFiltersUseCase
import com.example.androidpractice.feature.profile.domain.usecase.GetProfileUseCase
import com.example.androidpractice.feature.profile.domain.usecase.SaveProfileUseCase
import com.example.androidpractice.feature.profile.profile.ProfileEditScreen
import com.example.androidpractice.feature.profile.profile.ProfileScreen
import com.example.androidpractice.feature.profile.profile.ProfileViewModel
import com.example.androidpractice.films.favorites.FavoritesViewModel
import com.example.androidpractice.films.filter.FilterViewModel
import com.example.androidpractice.films.list.FilmsListViewModel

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
                val viewModel: FilmsListViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return FilmsListViewModel(
                                getFilmsUseCase = GetFilmsUseCase(AppModule.filmsRepository),
                                getFiltersUseCase = GetFiltersUseCase(AppModule.filterPreferences),
                                badgeCache = AppModule.filterBadgeCache
                            ) as T
                        }
                    }
                )

                FilmsListScreen(
                    onFilmClick = { filmId ->
                        navController.navigate(Routes.filmInfo(filmId))
                    },
                    onFilterClick = {
                        navController.navigate(Routes.FILTER)
                    },
                    viewModel = viewModel
                )
            }

            composable(
                route = Routes.FILM_INFO,
                arguments = listOf(navArgument("filmId") { type = NavType.IntType })
            ) { backStackEntry ->
                val filmId = backStackEntry.arguments?.getInt("filmId") ?: 0

                val viewModel: FilmInfoViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return FilmInfoViewModel(
                                filmId = filmId,
                                getFilmByIdUseCase = GetFilmByIdUseCase(AppModule.filmsRepository),
                                addToFavoritesUseCase = AddToFavoritesUseCase(AppModule.favoritesRepository),
                                removeFromFavoritesUseCase = RemoveFromFavoritesUseCase(AppModule.favoritesRepository),
                                isFilmFavoriteUseCase = IsFilmFavoriteUseCase(AppModule.favoritesRepository)
                            ) as T
                        }
                    }
                )

                FilmInfoScreen(
                    filmId = filmId,
                    onBackClick = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable(route = Routes.FILTER) {
                val viewModel: FilterViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return FilterViewModel(
                                getFiltersUseCase = GetFiltersUseCase(AppModule.filterPreferences),
                                saveFiltersUseCase = SaveFiltersUseCase(AppModule.filterPreferences),
                                clearFiltersUseCase = ClearFiltersUseCase(AppModule.filterPreferences),
                                badgeCache = AppModule.filterBadgeCache
                            ) as T
                        }
                    }
                )

                FilterScreen(
                    onBack = { navController.popBackStack() },
                    onApply = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable(route = Routes.FAVORITES) {
                val viewModel: FavoritesViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return FavoritesViewModel(
                                getFavoritesUseCase = GetFavoritesUseCase(AppModule.favoritesRepository),
                                removeFromFavoritesUseCase = RemoveFromFavoritesUseCase(AppModule.favoritesRepository)
                            ) as T
                        }
                    }
                )

                FavoritesScreen(
                    onFilmClick = { filmId ->
                        navController.navigate(Routes.filmInfo(filmId))
                    },
                    viewModel = viewModel
                )
            }

            composable(route = Routes.PROFILE) {
                val viewModel: ProfileViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return ProfileViewModel(
                                getProfileUseCase = GetProfileUseCase(AppModule.profileRepository),
                                saveProfileUseCase = SaveProfileUseCase(AppModule.profileRepository),
                                reminderScheduler = AppModule.reminderScheduler
                            ) as T
                        }
                    }
                )

                ProfileScreen(
                    onEditClick = { navController.navigate(Routes.PROFILE_EDIT) },
                    viewModel = viewModel
                )
            }

            composable(route = Routes.PROFILE_EDIT) {
                val viewModel: ProfileViewModel = viewModel(
                    navController.getBackStackEntry(Routes.PROFILE)
                )

                ProfileEditScreen(
                    onBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
        }
    }
}