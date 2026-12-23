package com.storecart.android.domain.repository

import com.storecart.android.domain.model.AuthSession
import com.storecart.android.domain.model.RegistrationRequest
import com.storecart.android.domain.model.ProfileUpdate

interface AuthRepository {
    suspend fun login(identifier: String, password: String): AuthSession
    suspend fun continueAsGuest(name: String): AuthSession
    suspend fun register(request: RegistrationRequest)
    suspend fun restoreSession(): AuthSession?
    suspend fun logout()
    suspend fun updateProfile(currentUsername: String, update: ProfileUpdate): AuthSession
}
