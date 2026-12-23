package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.RegistrationRequest
import com.storecart.android.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(request: RegistrationRequest) = repository.register(request)
}
