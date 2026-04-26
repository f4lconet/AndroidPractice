package com.example.androidpractice.feature.profile.domain.usecase

import com.example.androidpractice.feature.profile.data.model.UserProfile
import com.example.androidpractice.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

class GetProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<UserProfile> = repository.getProfile()
}

class SaveProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(profile: UserProfile) = repository.saveProfile(profile)
}