package com.storecart.android.feature.auth

object ProfileValidation {
    private val emailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun emailError(value: String): String? = when {
        value.isBlank() -> null
        !emailPattern.matches(value.trim()) -> "Please enter valid email"
        else -> null
    }

    fun phoneError(value: String): String? = when {
        value.isBlank() -> null
        !value.matches(Regex("[0-9]{10}")) -> "Please enter valid mobile number"
        else -> null
    }
}
