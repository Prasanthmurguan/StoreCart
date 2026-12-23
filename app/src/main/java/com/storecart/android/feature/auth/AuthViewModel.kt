package com.storecart.android.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storecart.android.domain.model.AuthSession
import com.storecart.android.domain.model.EmailAlreadyRegisteredException
import com.storecart.android.domain.model.UsernameAlreadyRegisteredException
import com.storecart.android.domain.model.InvalidCredentialsException
import com.storecart.android.domain.model.RegistrationRequest
import com.storecart.android.domain.model.ProfileUpdate
import com.storecart.android.domain.repository.AuthRepository
import com.storecart.android.domain.usecase.ContinueAsGuestUseCase
import com.storecart.android.domain.usecase.LogoutUseCase
import com.storecart.android.domain.usecase.LoginUseCase
import com.storecart.android.domain.usecase.RegisterUseCase
import com.storecart.android.domain.usecase.RestoreSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isLoading: Boolean = false,
    val session: AuthSession? = null,
    val name: String = "",
    val loginPassword: String = "",
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImagePath: String = "",
    val registrationPassword: String = "",
    val confirmPassword: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val continueAsGuest: ContinueAsGuestUseCase,
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val restoreSession: RestoreSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(session = restoreSession(), isCheckingSession = false) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update { it.copy(session = null, isCheckingSession = false) }
            }
        }
    }

    fun onNameChanged(value: String) = _uiState.update {
        it.copy(name = value, errorMessage = null)
    }
    fun onLoginPasswordChanged(value: String) = _uiState.update { it.copy(loginPassword = value, errorMessage = null) }
    fun onUsernameChanged(value: String) = _uiState.update { it.copy(username = value, errorMessage = null) }

    fun onFullNameChanged(value: String) = _uiState.update { it.copy(fullName = value, errorMessage = null) }
    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value, errorMessage = null) }
    fun onPhoneChanged(value: String) = _uiState.update { it.copy(phone = value, errorMessage = null) }
    fun onProfileImageChanged(value: String) = _uiState.update { it.copy(profileImagePath = value, errorMessage = null) }
    fun clearMessages() = _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    fun onRegistrationPasswordChanged(value: String) = _uiState.update {
        it.copy(registrationPassword = value, errorMessage = null)
    }
    fun onConfirmPasswordChanged(value: String) = _uiState.update {
        it.copy(confirmPassword = value, errorMessage = null)
    }

    fun login() {
        val state = _uiState.value
        if (state.name.isBlank() || state.loginPassword.isBlank()) return fail("Enter your username and password.")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val session = loginUseCase(state.name.trim(), state.loginPassword)
                _uiState.update { it.copy(session = session, isLoading = false, name = session.username) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: InvalidCredentialsException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Username or password is incorrect.") }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Couldn't sign in. Try again.") }
            }
        }
    }

    fun register() {
        val state = _uiState.value
        when {
            state.username.trim().isEmpty() -> return fail("Enter a username.")
            !isStrongPassword(state.registrationPassword) -> return fail("Use at least 8 characters with uppercase, lowercase, and a number.")
            ProfileValidation.emailError(state.email) != null -> return fail(ProfileValidation.emailError(state.email)!!)
            ProfileValidation.phoneError(state.phone) != null -> return fail(ProfileValidation.phoneError(state.phone)!!)
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                registerUseCase(
                    RegistrationRequest(
                        username = state.username.trim(),
                        fullName = state.fullName.trim().ifBlank { state.username.trim() },
                        email = state.email.trim(),
                        phone = state.phone.trim(),
                        password = state.registrationPassword,
                        imagePath = state.profileImagePath
                    )
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Registration successful. Please sign in.",
                        fullName = "",
                        username = "",
                        email = "",
                        phone = "",
                        profileImagePath = "",
                        registrationPassword = "",
                        confirmPassword = ""
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: EmailAlreadyRegisteredException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "An account with this email already exists.") }
            } catch (_: UsernameAlreadyRegisteredException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "That username is already taken.") }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Couldn't register. Check your connection.") }
            }
        }
    }

    fun logout() {
        // Clear in-memory auth state before navigation so LoginScreen cannot
        // observe the old session and immediately send the user back to Home.
        _uiState.update { it.copy(session = null, name = "") }
        viewModelScope.launch {
            try {
                logoutUseCase()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "Signed out, but the saved session could not be cleared.") }
            }
        }
    }

    fun updateProfile(username: String, email: String, phone: String, imagePath: String) {
        val current = _uiState.value.session ?: return fail("Sign in to update your profile.")
        if (username.isBlank()) return fail("Username is required.")
        ProfileValidation.emailError(email)?.let { return fail(it) }
        ProfileValidation.phoneError(phone)?.let { return fail(it) }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                val session = authRepository.updateProfile(current.username, ProfileUpdate(username.trim(), email, phone, imagePath))
                _uiState.update { it.copy(session = session, isLoading = false, successMessage = "Profile updated successfully.") }
            } catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { _uiState.update { it.copy(isLoading = false, errorMessage = "Couldn't update your profile.") } }
        }
    }

    private fun fail(message: String) = _uiState.update { it.copy(errorMessage = message) }

    private fun isStrongPassword(password: String): Boolean =
        password.length >= 8 && password.any(Char::isUpperCase) &&
            password.any(Char::isLowerCase) && password.any(Char::isDigit)

}
