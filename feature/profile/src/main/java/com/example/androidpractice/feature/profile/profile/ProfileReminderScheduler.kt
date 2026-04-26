package com.example.androidpractice.profile

import android.content.Context

interface ProfileReminderScheduler {
    fun schedule(context: Context, hour: Int, minute: Int, name: String)
    fun cancel(context: Context)
}
