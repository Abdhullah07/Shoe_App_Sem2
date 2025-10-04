package com.example.shoeapp.screens

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.shoeapp.R
import com.example.shoeapp.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File

@Composable
fun ProfileScreen(navController: NavController, toggleTheme: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("profile_prefs", Context.MODE_PRIVATE) }

    var username by remember {
        mutableStateOf(sharedPrefs.getString("username", "User") ?: "User")
    }

    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val uid = auth.currentUser?.uid ?: ""

    var profileImageUri by remember {
        mutableStateOf<Uri?>(
            sharedPrefs.getString("profile_image_uri_$uid", null)?.let { Uri.parse(it) }
        )
    }

    var showPasswordField by remember { mutableStateOf(false) }
    var showEmailField by remember { mutableStateOf(false) }

    LaunchedEffect(auth.currentUser?.uid) {
        auth.currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    val fetchedUsername = doc.getString("username") ?: "User"
                    username = fetchedUsername
                    sharedPrefs.edit().putString("username", fetchedUsername).apply()
                }
        }
    }

    fun saveProfileImageUri(uri: Uri?) {
        val editor = sharedPrefs.edit()
        if (uri != null) {
            editor.putString("profile_image_uri_$uid", uri.toString())
        } else {
            editor.remove("profile_image_uri_$uid")
        }
        editor.apply()
    }

    // Camera support
    val cameraImageUri = remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        profileImageUri = uri
        saveProfileImageUri(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            profileImageUri = cameraImageUri.value
            saveProfileImageUri(cameraImageUri.value)
        } else {
            Toast.makeText(context, "Failed to capture image", Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[android.Manifest.permission.CAMERA] != true ||
            permissions[android.Manifest.permission.WRITE_EXTERNAL_STORAGE] != true) {
            Toast.makeText(context, "Camera and Storage permissions are required", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE,
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        ))
    }

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        val cardModifier = if (screenWidth < 600.dp) {
            Modifier.fillMaxWidth()
        } else {
            Modifier.width(400.dp)
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = cardModifier.heightIn(max = 800.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (profileImageUri != null) {
                        AsyncImage(
                            model = profileImageUri,
                            contentDescription = "Profile Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default Profile Image",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color.Gray.copy(alpha = 0.3f)),
                            tint = Color.White
                        )
                    }

                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3E5A9E),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Change Profile Picture")
                    }

                    // Camera button
                    Button(
                        onClick = {
                            val photoFile = createImageFile(context)
                            cameraImageUri.value = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                photoFile
                            )
                            cameraImageUri.value?.let { cameraLauncher.launch(it) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3E5A9E),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Take Photo")
                    }

                    if (profileImageUri != null) {
                        Button(
                            onClick = {
                                profileImageUri = null
                                saveProfileImageUri(null)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Remove Profile Picture")
                        }
                    }
                    Text(
                        text = "Welcome, $username!",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Account Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { showPasswordField = !showPasswordField },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3E5A9E),
                            contentColor = Color.White
                        )
                    ) {
                        Text(if (showPasswordField) "Hide Password Change" else "Change Password")
                    }

                    if (showPasswordField) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("New Password") },
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = PasswordVisualTransformation()
                        )

                        Button(
                            onClick = {
                                auth.currentUser?.updatePassword(password)
                                    ?.addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            Toast.makeText(context, "Password updated", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Failed to update password", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3E5A9E),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Update Password")
                        }
                    }

                    Button(
                        onClick = { showEmailField = !showEmailField },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3E5A9E),
                            contentColor = Color.White
                        )
                    ) {
                        Text(if (showEmailField) "Hide Email Update" else "Update Email Address")
                    }

                    if (showEmailField) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("New Email Address") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                auth.currentUser?.updateEmail(email)
                                    ?.addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            sharedPrefs.edit().putString("email_$uid", email).apply()
                                            Toast.makeText(context, "Email updated", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Failed to update email", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3E5A9E),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Update Email")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "Dark Mode",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Switch(
                            checked = isSystemInDarkTheme(),
                            onCheckedChange = { toggleTheme() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                uncheckedThumbColor = Color.White
                            )
                        )
                    }

                    Button(
                        onClick = {
                            sharedPrefs.edit().remove("username").apply()
                            auth.signOut()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3E5A9E),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}

// Helper function for camera
fun createImageFile(context: Context): File {
    val timestamp = System.currentTimeMillis()
    val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    return File.createTempFile("camera_$timestamp", ".jpg", storageDir)
}