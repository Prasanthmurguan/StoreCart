package com.storecart.android.domain.model

data class AuthSession(
    val userId: Int,
    val username: String,
    val email: String,
    val displayName: String,
    val accessToken: String,
    val refreshToken: String,
    val isGuest: Boolean = false,
    val phone: String = "",
    val imagePath: String = ""
)

data class RegistrationRequest(
    val username: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String,
    val imagePath: String = ""
)

data class ProfileUpdate(val username: String, val email: String, val phone: String, val imagePath: String)

class EmailAlreadyRegisteredException : Exception("An account with this email already exists.")
class UsernameAlreadyRegisteredException : Exception("This username is already taken.")
class InvalidCredentialsException : Exception("Username or password is incorrect.")
