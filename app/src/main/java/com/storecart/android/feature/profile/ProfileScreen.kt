
package com.storecart.android.feature.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.storecart.android.domain.model.AuthSession
import com.storecart.android.feature.auth.AuthViewModel
import com.storecart.android.feature.auth.ProfileValidation
import com.storecart.android.ui.components.StoreCartScreenHeader
import java.io.File

private val Accent = Color(0xFFE53935)

// ----------------------------------------------------
// PROFILE SCREEN
// ----------------------------------------------------

@Composable
fun ProfileScreen(
    session: AuthSession?,
    onEdit: () -> Unit = {},
    onPrivacy: () -> Unit = {},
    onTerms: () -> Unit = {},
    onOrders: () -> Unit = {},
    onLogout: () -> Unit
) {
    var confirmLogout by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFD))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {

        Text(
            text = "My Profile",
            modifier = Modifier.padding(top = 22.dp, bottom = 16.dp),
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(5.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFFFFEFED),
                            Color.White
                        )
                    )
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE9E7)),
                contentAlignment = Alignment.Center
            ) {

                if (!session?.imagePath.isNullOrBlank()) {

                    AsyncImage(
                        model = session?.imagePath,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                } else {

                    Text(
                        text = session?.username
                            ?.firstOrNull()
                            ?.uppercase() ?: "S",
                        color = Accent,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = session?.username
                        ?.takeIf { it.isNotBlank() }
                        ?: session?.displayName
                        ?: "StoreCart shopper",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = session?.email
                        ?.takeIf { it.isNotBlank() }
                        ?: session?.phone
                            ?.takeIf { it.isNotBlank() }
                        ?: "",
                    color = Color(0xFF777777),
                    fontSize = 13.sp
                )

                Text(
                    text = "StoreCart shopper",
                    color = Accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            "YOUR ACCOUNT",
            color = Color(0xFF888888),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ProfileMenuRow("👤", "Edit Profile", onClick = onEdit)
        ProfileMenuRow("📦", "Your Orders", onClick = onOrders)

        Spacer(Modifier.height(18.dp))

        Text(
            "INFORMATION",
            color = Color(0xFF888888),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        ProfileMenuRow("🛡️", "Privacy Policy", onClick = onPrivacy)
        ProfileMenuRow("📄", "Terms and Conditions", onClick = onTerms)

        Spacer(Modifier.height(18.dp))

        ProfileMenuRow(
            "↪",
            "Logout",
            onClick = { confirmLogout = true },
            tint = Accent
        )

        Spacer(Modifier.height(28.dp))
    }

    if (confirmLogout) {

        AlertDialog(
            onDismissRequest = {
                confirmLogout = false
            },
            title = {
                Text("Logout")
            },
            text = {
                Text("Are you sure you want to logout?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmLogout = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = Accent)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmLogout = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ----------------------------------------------------
// EDIT PROFILE SCREEN
// ----------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    session: AuthSession?,
    viewModel: AuthViewModel,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    var username by remember(session?.username) {
        mutableStateOf(session?.username.orEmpty())
    }

    var email by remember(session?.email) {
        mutableStateOf(session?.email.orEmpty())
    }

    var phone by remember(session?.phone) {
        mutableStateOf(session?.phone.orEmpty())
    }

    var image by remember(session?.imagePath) {
        mutableStateOf(session?.imagePath.orEmpty())
    }

    var showImageOptions by remember {
        mutableStateOf(false)
    }

    var showPermissionDenied by remember {
        mutableStateOf(false)
    }

    var pendingCameraUri by remember {
        mutableStateOf<Uri?>(null)
    }

    // ------------------------------------------------
    // CAMERA CAPTURE
    // ------------------------------------------------

    val camera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->

        if (saved) {

            pendingCameraUri?.let { uri ->
                image = uri.toString()
            }

        } else {

            pendingCameraUri?.let { uri ->
                context.contentResolver.delete(uri, null, null)
            }
        }

        pendingCameraUri = null
    }

    // ------------------------------------------------
    // GALLERY PICKER
    // ------------------------------------------------

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        uri?.let {
            image = it.toString()
        }
    }

    // ------------------------------------------------
    // CAMERA PERMISSION
    // ------------------------------------------------

    val permission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {

            launchProfileCamera(
                context = context,
                camera = camera,
                onUriReady = {
                    pendingCameraUri = it
                }
            )

        } else {

            showPermissionDenied = true
        }
    }

    // ------------------------------------------------
    // CLEAR OLD MESSAGES
    // ------------------------------------------------

    LaunchedEffect(Unit) {
        viewModel.clearMessages()
    }

    // ------------------------------------------------
    // NAVIGATE BACK AFTER SUCCESSFUL UPDATE
    // ------------------------------------------------

    LaunchedEffect(state.successMessage) {

        if (state.successMessage != null) {
            onBack()
        }
    }

    // ------------------------------------------------
    // EDIT PROFILE UI
    // ------------------------------------------------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBFBFD))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        StoreCartScreenHeader("Edit Profile", onBack)

        // --------------------------------------------
        // PROFILE IMAGE
        // --------------------------------------------

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(106.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFE9E7))
                .clickable {
                    showImageOptions = true
                },
            contentAlignment = Alignment.Center
        ) {

            if (image.isNotBlank()) {

                AsyncImage(
                    model = image,
                    contentDescription = "Profile preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

            } else {

                Text(
                    text = username.firstOrNull()
                        ?.uppercase() ?: "?",
                    color = Accent,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedButton(
            onClick = {
                showImageOptions = true
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("📷  Change profile photo")
        }

        // --------------------------------------------
        // USERNAME
        // --------------------------------------------

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Username")
            },
            singleLine = true,
            isError = username.isBlank()
        )

        if (username.isBlank()) {

            Text(
                "Username is required",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        // --------------------------------------------
        // EMAIL
        // --------------------------------------------

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Email (optional)")
            },
            singleLine = true,
            isError = ProfileValidation.emailError(email) != null
        )

        ProfileValidation.emailError(email)?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        // --------------------------------------------
        // MOBILE NUMBER
        // --------------------------------------------

        OutlinedTextField(
            value = phone,
            onValueChange = { value ->

                if (value.length <= 10 && value.all { it.isDigit() }) {
                    phone = value
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Mobile number (optional)")
            },
            singleLine = true,
            isError = ProfileValidation.phoneError(phone) != null
        )

        ProfileValidation.phoneError(phone)?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        // --------------------------------------------
        // ERROR MESSAGE
        // --------------------------------------------

        state.errorMessage?.let {

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        // --------------------------------------------
        // UPDATE BUTTON
        // --------------------------------------------

        Button(
            onClick = {

                viewModel.updateProfile(
                    username,
                    email,
                    phone,
                    image
                )
            },
            enabled = username.isNotBlank() &&
                    ProfileValidation.emailError(email) == null &&
                    ProfileValidation.phoneError(phone) == null &&
                    !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent
            )
        ) {

            if (state.isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    "Update",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    // ------------------------------------------------
    // IMAGE OPTIONS BOTTOM SHEET
    // ------------------------------------------------

    if (showImageOptions) {

        ModalBottomSheet(
            onDismissRequest = {
                showImageOptions = false
            },
            shape = RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp
            ),
            containerColor = Color.White
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 24.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 20.dp
                    ),
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        "Profile Photo",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF171717)
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Choose how to upload your photo.",
                        color = Color(0xFF777777),
                        fontSize = 14.sp
                    )
                }

                IconButton(
                    onClick = {
                        showImageOptions = false
                    },
                    modifier = Modifier.size(36.dp)
                ) {

                    Text(
                        "×",
                        color = Color(0xFF666666),
                        fontSize = 26.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // CAMERA OPTION

                ImageSourceOption(
                    icon = "📷",
                    title = "Camera",
                    description = "Take a photo",
                    modifier = Modifier.weight(1f)
                ) {

                    showImageOptions = false

                    if (
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {

                        launchProfileCamera(
                            context = context,
                            camera = camera,
                            onUriReady = {
                                pendingCameraUri = it
                            }
                        )

                    } else {

                        permission.launch(Manifest.permission.CAMERA)
                    }
                }

                // GALLERY OPTION

                ImageSourceOption(
                    icon = "🖼️",
                    title = "Gallery",
                    description = "Choose a photo",
                    modifier = Modifier.weight(1f)
                ) {

                    showImageOptions = false

                    picker.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            }
        }
    }

    // ------------------------------------------------
    // CAMERA PERMISSION DENIED DIALOG
    // ------------------------------------------------

    if (showPermissionDenied) {

        AlertDialog(
            onDismissRequest = {
                showPermissionDenied = false
            },
            title = {
                Text("Camera permission needed")
            },
            text = {
                Text(
                    "Allow camera access to take a profile photo. " +
                            "You can also choose an image from your gallery."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showPermissionDenied = false

                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }
                ) {
                    Text("Open settings", color = Accent)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showPermissionDenied = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ----------------------------------------------------
// CAMERA LAUNCH HELPER
// ----------------------------------------------------

private fun launchProfileCamera(
    context: Context,
    camera: ManagedActivityResultLauncher<Uri, Boolean>,
    onUriReady: (Uri) -> Unit
) {

    try {

        val profileDir = File(
            context.cacheDir,
            "profile_images"
        )

        if (!profileDir.exists()) {
            profileDir.mkdirs()
        }

        val imageFile = File(
            profileDir,
            "profile_${System.currentTimeMillis()}.jpg"
        )

        imageFile.createNewFile()

        val imageUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )

        // Set URI before launching camera
        onUriReady(imageUri)

        // Launch device camera
        camera.launch(imageUri)

    } catch (e: Exception) {

        e.printStackTrace()

        Toast.makeText(
            context,
            "Unable to open camera. Please try again.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

// ----------------------------------------------------
// IMAGE SOURCE OPTION
// ----------------------------------------------------

@Composable
private fun ImageSourceOption(
    icon: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFFF3F2)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 18.dp,
                    horizontal = 10.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                icon,
                fontSize = 27.sp
            )

            Text(
                title,
                color = Color(0xFF222222),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                description,
                color = Color(0xFF777777),
                fontSize = 12.sp
            )
        }
    }
}

// ----------------------------------------------------
// REUSABLE PROFILE MENU ROW
// ----------------------------------------------------

@Composable
private fun ProfileMenuRow(
    icon: String,
    title: String,
    onClick: () -> Unit,
    tint: Color = Accent
) {

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(2.dp, RoundedCornerShape(13.dp)),
        shape = RoundedCornerShape(13.dp),
        color = Color.White
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 15.dp,
                    vertical = 15.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                icon,
                color = tint,
                fontSize = 19.sp,
                modifier = Modifier.width(34.dp)
            )

            Text(
                title,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                "›",
                color = Color(0xFF999999),
                fontSize = 22.sp
            )
        }
    }
}
