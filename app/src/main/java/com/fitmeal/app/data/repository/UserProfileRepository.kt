package com.fitmeal.app.data.repository

import com.fitmeal.app.data.preferences.UserProfileDataStore
import com.fitmeal.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

class UserProfileRepository(
    private val dataStore: UserProfileDataStore
) {
    val userProfile: Flow<UserProfile> = dataStore.userProfile
    
    suspend fun updateProfile(profile: UserProfile) {
        dataStore.updateUserProfile(profile)
    }
}
