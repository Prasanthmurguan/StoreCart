package com.storecart.android.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @GET("auth/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): AuthResponseDto

    @GET("users/search")
    suspend fun searchUsers(@Query("q") query: String): UserSearchResponseDto

    @POST("users/add")
    suspend fun register(@Body request: RegisterRequestDto): RegisteredUserDto
}

data class LoginRequestDto(
    val username: String,
    val password: String,
    val expiresInMins: Int = 30
)

data class AuthResponseDto(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val accessToken: String,
    val refreshToken: String
)

data class UserSearchResponseDto(val users: List<UserLookupDto> = emptyList())

data class UserLookupDto(val id: Int, val username: String, val email: String)

data class RegisterRequestDto(
    val firstName: String,
    val lastName: String,
    val email: String,
    val username: String,
    val password: String,
    val phone: String
)

data class RegisteredUserDto(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String
)
