package com.handylab.ruto.domain.profile

interface ProfileRepository {
    suspend fun loadProfile(): UserProfile
    suspend fun updateNickname(newNickname: String): UserProfile
    suspend fun updateAvatar(avatarUriString: String): UserProfile
}
