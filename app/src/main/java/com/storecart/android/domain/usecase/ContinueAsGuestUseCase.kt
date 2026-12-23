package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.AuthSession
import com.storecart.android.domain.repository.AuthRepository
import javax.inject.Inject

class ContinueAsGuestUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String): AuthSession =
        repository.continueAsGuest(name.trim().ifBlank { "StoreCart Shopper" })
}
