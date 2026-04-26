package com.example.androidpractice.feature.profile.domain.repository

import com.example.androidpractice.feature.profile.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun getProfile(): Flow<UserProfile>
    suspend fun saveProfile(profile: UserProfile)
}