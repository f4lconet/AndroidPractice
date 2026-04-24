package com.example.androidpractice.data.local.room

import androidx.room.TypeConverter

// Room не умеет хранить List<String> напрямую.
// TypeConverter объясняет Room как преобразовать тип в то, что можно хранить в SQLite.
class StringListConverter {

    @TypeConverter
    fun fromList(list: List<String>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun toList(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split(",")
    }
}
