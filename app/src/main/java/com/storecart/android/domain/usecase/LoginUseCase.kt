package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.AuthSession
import com.storecart.android.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(identifier: String, password: String): AuthSession =
        repository.login(identifier.trim(), password)
}
