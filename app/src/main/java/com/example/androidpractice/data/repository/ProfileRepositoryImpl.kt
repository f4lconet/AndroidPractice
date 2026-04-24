package com.example.androidpractice.data.repository

import com.example.androidpractice.data.local.datastore.ProfilePreferences
import com.example.androidpractice.data.model.UserProfile
import com.example.androidpractice.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

class ProfileRepositoryImpl(private val prefs: ProfilePreferences): ProfileRepository {
    override fun getProfile(): Flow<UserProfile> = prefs.profileFlow
    override suspend fun saveProfile(profile: UserProfile) = prefs.saveProfile(profile)
}