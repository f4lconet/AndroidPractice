package com.example.androidpractice.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// @Dao — Data Access Object. Room генерирует реализацию этого интерфейса автоматически.
@Dao
interface FavoriteFilmDao {
    // Flow<List> — список автоматически обновляется при любом изменении таблицы.
    @Query("SELECT * FROM favorite_films ORDER BY name ASC")
    fun getAllFavorites(): Flow<List<FavoriteFilmEntity>>

    // OnConflictStrategy.REPLACE — если фильм уже есть, перезаписать
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToFavorites(film: FavoriteFilmEntity)

    @Delete
    suspend fun removeFromFavorites(film: FavoriteFilmEntity)

    // Проверка одним запросом — возвращает 1 если есть, 0 если нет
    @Query("SELECT COUNT(*) FROM favorite_films WHERE id = :filmId")
    suspend fun isFavorite(filmId: Int): Int
}
