package com.example.androidpractice.feature.profile.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.androidpractice.feature.profile.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore: DataStore<Preferences>
        by preferencesDataStore(name = "user_profile")

class ProfilePreferences(private val context: Context) {
    companion object {
        val KEY_NAME = stringPreferencesKey("name")
        val KEY_POSITION = stringPreferencesKey("position")
        val KEY_PHOTO_URI = stringPreferencesKey("photo_uri")
        val KEY_RESUME_URL = stringPreferencesKey("resume_url")
        val KEY_CLASS_TIME = stringPreferencesKey("class_time")
    }

    // Flow — любое изменение профиля автоматически попадает в UI
    val profileFlow: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[KEY_NAME] ?: "",
            position = prefs[KEY_POSITION] ?: "",
            photoUri = prefs[KEY_PHOTO_URI] ?: "",
            resumeUrl = prefs[KEY_RESUME_URL] ?: "",
            classTime = prefs[KEY_CLASS_TIME] ?: ""
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[KEY_NAME] = profile.name
            prefs[KEY_POSITION] = profile.position
            prefs[KEY_PHOTO_URI] = profile.photoUri
            prefs[KEY_RESUME_URL] = profile.resumeUrl
            prefs[KEY_CLASS_TIME] = profile.classTime
        }
    }
}