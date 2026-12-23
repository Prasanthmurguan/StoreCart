package com.storecart.android.data.repository

import com.storecart.android.data.local.SecureSessionStore
import com.storecart.android.data.local.LocalUserDao
import com.storecart.android.data.local.LocalUserEntity
import com.storecart.android.data.local.OrderDao
import com.storecart.android.data.remote.AuthApiService
import com.storecart.android.data.remote.AuthResponseDto
import com.storecart.android.data.remote.LoginRequestDto
import com.storecart.android.data.remote.RegisterRequestDto
import com.storecart.android.domain.model.AuthSession
import com.storecart.android.domain.model.EmailAlreadyRegisteredException
import com.storecart.android.domain.model.UsernameAlreadyRegisteredException
import com.storecart.android.domain.model.InvalidCredentialsException
import com.storecart.android.domain.model.RegistrationRequest
import com.storecart.android.domain.repository.AuthRepository
import javax.inject.Inject
import java.io.IOException
import retrofit2.HttpException
import kotlinx.coroutines.CancellationException
import java.security.MessageDigest
import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApiService,
    private val sessionStore: SecureSessionStore,
    private val users: LocalUserDao,
    private val orders: OrderDao,
    @ApplicationContext private val context: Context
) : AuthRepository {
    override suspend fun continueAsGuest(name: String): AuthSession {
        val session = AuthSession(
            userId = 0,
            username = name,
            email = "",
            displayName = name,
            accessToken = "",
            refreshToken = "",
            isGuest = true
        )
        sessionStore.save(session)
        return session
    }

    override suspend fun login(identifier: String, password: String): AuthSession {
        val local = users.find(identifier.trim()) ?: throw InvalidCredentialsException()
        if (local.passwordHash != password.sha256()) throw InvalidCredentialsException()
        val localSession = AuthSession(local.username.hashCode(), local.username, local.email,
            local.fullName.ifBlank { local.username }, "", "", phone = local.phone, imagePath = local.imagePath)
        sessionStore.save(localSession)
        return localSession
        /* Remote demo authentication is retained for existing integrations.
        val username = if (identifier.contains('@')) {
            api.searchUsers(identifier).users.firstOrNull { it.email.equals(identifier, ignoreCase = true) }?.username
                ?: identifier
        } else {
            identifier
        }
        val session = api.login(LoginRequestDto(username, password)).toSession()
        sessionStore.save(session)
        return session
        */
    }

    override suspend fun register(request: RegistrationRequest) {
        if (users.find(request.username) != null) throw UsernameAlreadyRegisteredException()
        users.insert(LocalUserEntity(request.username.trim(), request.password.sha256(), request.email.trim(), request.phone.trim(), request.fullName.trim(), saveImage(request.imagePath)))
        return
        /* Remote demo registration retained for compatibility.
        val existing = api.searchUsers(request.email).users.any {
            it.email.equals(request.email, ignoreCase = true)
        }
        if (existing) throw EmailAlreadyRegisteredException()

        val names = request.fullName.trim().split(Regex("\\s+"), limit = 2)
        val firstName = names.first()
        val lastName = names.getOrElse(1) { "" }
        val username = request.email.substringBefore('@')
        api.register(
            RegisterRequestDto(
                firstName = firstName,
                lastName = lastName,
                email = request.email,
                username = username,
                password = request.password,
                phone = request.phone
            )
        )
        */
    }

    override suspend fun restoreSession(): AuthSession? {
        val session = sessionStore.read() ?: return null
        if (session.isGuest || session.accessToken.isBlank()) return session
        return try {
            val currentUser = api.getCurrentUser("Bearer ${session.accessToken}")
            val refreshedSession = currentUser.toSession()
            sessionStore.save(refreshedSession)
            refreshedSession
        } catch (exception: HttpException) {
            if (exception.code() == 401 || exception.code() == 403) {
                sessionStore.clear()
                null
            } else {
                session
            }
        } catch (_: IOException) {
            session
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            session
        }
    }

    override suspend fun logout() = sessionStore.clear()

    override suspend fun updateProfile(currentUsername: String, update: com.storecart.android.domain.model.ProfileUpdate): AuthSession {
        val current = sessionStore.read() ?: throw InvalidCredentialsException()
        val newUsername = update.username.trim()
        require(newUsername.isNotBlank())
        val image = if (update.imagePath.startsWith("content://")) saveImage(update.imagePath) else update.imagePath
        if (!current.isGuest) {
            val previousImage = users.find(currentUsername)?.imagePath.orEmpty()
            users.updateProfile(currentUsername, newUsername, update.email.trim(), update.phone.trim(), image)
            if (newUsername != currentUsername) orders.renameOwner(currentUsername, newUsername)
            if (previousImage.isNotBlank() && previousImage != image && previousImage.startsWith(context.filesDir.absolutePath)) File(previousImage).delete()
        }
        val updated = current.copy(userId = newUsername.hashCode(), username = newUsername, displayName = newUsername,
            email = update.email.trim(), phone = update.phone.trim(), imagePath = image)
        sessionStore.save(updated)
        return updated
    }

    private fun saveImage(path: String): String {
        if (path.isBlank() || !path.startsWith("content://")) return path
        val uri = Uri.parse(path)
        val imageDirectory = File(context.filesDir, "profile_images").apply { mkdirs() }
        val destination = File.createTempFile("profile_", ".jpg", imageDirectory)
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Unable to read selected profile image")
            input.use { source -> destination.outputStream().use { output -> source.copyTo(output) } }
        } catch (exception: Exception) {
            destination.delete()
            throw exception
        }
        if (uri.authority == "${context.packageName}.fileprovider") {
            context.contentResolver.delete(uri, null, null)
        }
        return destination.absolutePath
    }

    private fun AuthResponseDto.toSession() = AuthSession(
        userId = id,
        username = username,
        email = email,
        displayName = listOf(firstName, lastName).filter(String::isNotBlank).joinToString(" "),
        accessToken = accessToken,
        refreshToken = refreshToken
    )
}

private fun String.sha256(): String = MessageDigest.getInstance("SHA-256")
    .digest(toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
