package com.storecart.android.feature.auth

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val AuthGreen = androidx.compose.ui.graphics.Color(0xFFE53935)
private val AuthInk = androidx.compose.ui.graphics.Color(0xFF171717)
private val AuthMuted = androidx.compose.ui.graphics.Color(0xFF858585)

@Composable
fun LoginScreen(viewModel: AuthViewModel, onRegister: () -> Unit, onLoginSuccess: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(state.session?.userId) {
        if (state.session != null) onLoginSuccess()
    }

    AuthFormContainer {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(com.storecart.android.R.drawable.ic_store_bag), contentDescription = null, modifier = Modifier.size(30.dp))
            Text("StoreCart", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AuthGreen)
        }
        Text("Welcome back to StoreCart", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = AuthInk)
        Text("Sign in with your account", color = AuthMuted)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Username or Email") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = state.loginPassword,
            onValueChange = viewModel::onLoginPasswordChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") }, singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Text(if (passwordVisible) "\u25C9" else "\u25CE", color = AuthGreen, fontSize = 19.sp) } },
            shape = RoundedCornerShape(14.dp)
        )
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = viewModel::login,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (state.isLoading) CircularProgressIndicator(Modifier.height(22.dp), strokeWidth = 2.dp)
            else Text("Sign in")
        }
        TextButton(onClick = onRegister) { Text("New to StoreCart? Create an account", color = AuthGreen) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: AuthViewModel, onBackToLogin: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var passwordVisible by remember { mutableStateOf(false) }
    var showImageOptions by remember { mutableStateOf(false) }
    var showCameraPermissionMessage by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var registrationRequested by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(Unit) {
        viewModel.clearMessages()
    }
    LaunchedEffect(state.successMessage, registrationRequested) {
        if (registrationRequested && state.successMessage != null) onBackToLogin()
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { viewModel.onProfileImageChanged(it.toString()) } }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) pendingCameraUri?.let { viewModel.onProfileImageChanged(it.toString()) }
        else pendingCameraUri?.let { context.contentResolver.delete(it, null, null) }
        pendingCameraUri = null
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchRegisterCamera(context, camera) { pendingCameraUri = it }
        else showCameraPermissionMessage = true
    }
    val password = state.registrationPassword
    val strengthLabel = when {
        password.length >= 8 && password.any(Char::isUpperCase) && password.any(Char::isLowerCase) && password.any(Char::isDigit) -> "Strong password"
        password.length >= 8 -> "Add uppercase, lowercase and a number"
        password.isNotEmpty() -> "At least 8 characters"
        else -> "Use 8+ characters, upper/lowercase and a number"
    }

    AuthFormContainer {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(com.storecart.android.R.drawable.ic_store_bag), contentDescription = null, modifier = Modifier.size(30.dp))
            Text("StoreCart", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AuthGreen)
        }
        Text("Create account", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = AuthInk)
        Text("Join StoreCart and find something you love", color = AuthMuted)
        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(onClick = { showImageOptions = true }, shape = CircleShape, color = androidx.compose.ui.graphics.Color(0xFFF2F2F5)) {
                Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                    if (state.profileImagePath.isNotBlank()) AsyncImage(state.profileImagePath, contentDescription = "Selected profile image", contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                    else Text("\uD83D\uDCF7", fontSize = 30.sp)
                }
            }
            Text(if (state.profileImagePath.isBlank()) "Add profile photo (optional)" else "Change profile photo", color = AuthGreen, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.username,
            onValueChange = viewModel::onUsernameChanged,
            modifier = Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            modifier = Modifier.fillMaxWidth(), label = { Text("Email (optional)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(14.dp), isError = ProfileValidation.emailError(state.email) != null
        )
        if (submitted) ProfileValidation.emailError(state.email)?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        OutlinedTextField(
            value = state.phone,
            onValueChange = viewModel::onPhoneChanged,
            modifier = Modifier.fillMaxWidth(), label = { Text("Mobile number (optional)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp), isError = ProfileValidation.phoneError(state.phone) != null
        )
        if (submitted) ProfileValidation.phoneError(state.phone)?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        OutlinedTextField(
            value = password,
            onValueChange = viewModel::onRegistrationPasswordChanged,
            modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Text(if (passwordVisible) "\u25C9" else "\u25CE", color = AuthGreen, fontSize = 19.sp) } },
            shape = RoundedCornerShape(14.dp)
        )
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.successMessage?.let { Text(it, color = AuthGreen, fontSize = 13.sp) }
        Button(
            onClick = {
                submitted = true
                viewModel.clearMessages()
                registrationRequested = true
                viewModel.register()
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (state.isLoading) CircularProgressIndicator(Modifier.height(22.dp), strokeWidth = 2.dp)
            else Text("Create account")
        }
        TextButton(onClick = onBackToLogin) { Text("Already have an account? Sign in", color = AuthGreen) }
    }

    if (showImageOptions) {
        ModalBottomSheet(onDismissRequest = { showImageOptions = false }, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), containerColor = androidx.compose.ui.graphics.Color.White) {
            Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, top = 8.dp, bottom = 20.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("Profile Photo", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = AuthInk)
                    Text("Choose how to upload your photo.", color = AuthMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                }
                IconButton(onClick = { showImageOptions = false }, modifier = Modifier.size(36.dp)) { Text("\u00D7", color = AuthMuted, fontSize = 26.sp) }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RegisterImageOption("\uD83D\uDCF7", "Camera", "Take a photo", Modifier.weight(1f)) {
                    showImageOptions = false
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        launchRegisterCamera(context, camera) { pendingCameraUri = it }
                    } else cameraPermission.launch(Manifest.permission.CAMERA)
                }
                RegisterImageOption("\uD83D\uDDBC\uFE0F", "Gallery", "Choose a photo", Modifier.weight(1f)) {
                    showImageOptions = false
                    imagePicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
        }
    }
    if (showCameraPermissionMessage) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCameraPermissionMessage = false },
            title = { Text("Camera permission needed") },
            text = { Text("Allow camera access to take a profile photo. You can also choose a photo from Gallery.") },
            confirmButton = { TextButton(onClick = { showCameraPermissionMessage = false; context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }) { Text("Open settings", color = AuthGreen) } },
            dismissButton = { TextButton(onClick = { showCameraPermissionMessage = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun RegisterImageOption(icon: String, title: String, description: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(18.dp), color = androidx.compose.ui.graphics.Color(0xFFFFF3F2)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(icon, fontSize = 27.sp)
            Text(title, color = AuthInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = AuthMuted, fontSize = 12.sp)
        }
    }
}

private fun launchRegisterCamera(
    context: android.content.Context,
    camera: ManagedActivityResultLauncher<Uri, Boolean>,
    onUriReady: (Uri) -> Unit
) {
    val imageCacheDirectory = File(context.cacheDir, "profile_images").apply { mkdirs() }
    val file = File.createTempFile(
        "register_profile_${System.currentTimeMillis()}_",
        ".jpg",
        imageCacheDirectory
    )

    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        camera.launch(uri)
        onUriReady(uri)

    } catch (e: Exception) {
        file.delete()

        Toast.makeText(
            context,
            "Couldn't open the camera. Please try again.",
            Toast.LENGTH_LONG
        ).show()
    }
}

@Composable
private fun AuthFormContainer(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFFFAFAFA)), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp).verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
