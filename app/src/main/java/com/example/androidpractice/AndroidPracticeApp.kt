package com.example.androidpractice

import android.app.Application

// место для инициализации зависимостей
class AndroidPracticeApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
    }
}