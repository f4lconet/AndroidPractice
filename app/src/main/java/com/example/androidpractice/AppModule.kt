package com.example.androidpractice

import android.content.Context
import com.example.androidpractice.cache.FilterBadgeCache
import com.example.androidpractice.data.local.datastore.FilterPreferences
import com.example.androidpractice.data.local.room.AppDatabase
import com.example.androidpractice.data.network.NetworkClient
import com.example.androidpractice.data.repository.FavoritesRepositoryImpl
import com.example.androidpractice.data.repository.FilmsRepositoryImpl
import com.example.androidpractice.domain.repository.FavoritesRepository
import com.example.androidpractice.domain.repository.FilmsRepository
import com.example.androidpractice.feature.profile.data.local.datastore.ProfilePreferences
import com.example.androidpractice.feature.profile.data.repository.ProfileRepositoryImpl
import com.example.androidpractice.feature.profile.domain.repository.ProfileRepository
import com.example.androidpractice.notifications.ReminderScheduler

// Ручной DI-контейнер — создает и хранит все зависимости.
// Создается один раз в Application и живет все время работы приложения.
object AppModule {

    // Лениво создается при первом обращении, используем lazy
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // База данных
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    // DataStore для фильтров
    val filterPreferences: FilterPreferences by lazy {
        FilterPreferences(appContext)
    }

    //DataStore для профиля
    val profilePreferences: ProfilePreferences by lazy {
        ProfilePreferences(appContext)
    }

    // Бейдж-кеш — единственный экземпляр на все приложение
    val filterBadgeCache: FilterBadgeCache by lazy {
        FilterBadgeCache()
    }

    // Репозитории
    val filmsRepository: FilmsRepository by lazy {
        FilmsRepositoryImpl(NetworkClient.kinopoiskApi)
    }

    val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepositoryImpl(database.favoriteFilmDao())
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(profilePreferences)
    }

    val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler
    }
}