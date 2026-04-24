package com.example.androidpractice.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.TypeConverters

// @Database — список всех Entity и версия схемы.
@Database(entities = [FavoriteFilmEntity::class], version = 1, exportSchema = false)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : androidx.room.RoomDatabase() {
    abstract fun favoriteFilmDao(): FavoriteFilmDao

    companion object {
        // @Volatile — значение всегда читается из основной памяти, не из кеша потока
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // synchronized — только один поток может войти в блок одновременно
            // Предотвращает создание двух экземпляров базы при одновременном обращении
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "films_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
