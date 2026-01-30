package com.example.pocketlibrary.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pocketlibrary.data.LibraryBook
import com.example.pocketlibrary.viewmodel.LibraryViewModel
import java.io.File
import java.io.IOException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    title: String,
    author: String,
    imageUrl: String,
    year: String,
    libraryViewModel: LibraryViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val decodedUrl = URLDecoder.decode(imageUrl, StandardCharsets.UTF_8.toString())

    var localImageUri by remember { mutableStateOf<String?>(null) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    // 📸 Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            localImageUri = photoUri.toString()
            Toast.makeText(context, "📸 Photo captured!", Toast.LENGTH_SHORT).show()
        }
    }

    // 🔐 Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createImageFile(context)
            if (uri != null) {
                photoUri = uri
                cameraLauncher.launch(uri)
            } else {
                Toast.makeText(context, "Could not create image file", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    // 🖼️ Gallery picker
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            localImageUri = it.toString()
            Toast.makeText(context, "🖼 Image selected!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Book Details") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                //  Make scrollable so content isn’t cut off
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 📘 Cover Image
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(localImageUri ?: decodedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray)
            )

            Spacer(Modifier.height(16.dp))

            // 📚 Title / Author / Year
            Text(
                text = title.replace("+", " "),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "by ${author.replace("+", " ")}",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Text(
                text = year.replace("+", " "),
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // 📸 Add, Remove, and Share Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Add Photo
                Button(
                    onClick = { showPhotoDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
                ) { Text("Add Photo", color = Color.White) }

                // Remove Cover
                Button(
                    onClick = {
                        localImageUri = null
                        Toast.makeText(context, "🗑 Cover removed", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
                ) { Text("Remove", color = Color.White) }

                // Share
                Button(
                    onClick = {
                        val shareMessage = """
                            📘 *${title.replace("+", " ")}*
                            👤 ${author.replace("+", " ")}
                            📅 ${year.replace("+", " ")}

                            Check out this book in Pocket Library!
                        """.trimIndent()

                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, title)
                            putExtra(Intent.EXTRA_TEXT, shareMessage)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
                ) { Text("Share", color = Color.White) }
            }

            Spacer(Modifier.height(16.dp))

            //  Save button
            Button(
                onClick = {
                    val id = "${title.trim()}_${year.trim()}"
                    val newBook = LibraryBook(
                        id = id,
                        title = title.replace("+", " "),
                        author = author.replace("+", " "),
                        year = year.toIntOrNull(),
                        coverId = null,
                        imageUri = localImageUri ?: decodedUrl
                    )
                    libraryViewModel.addBook(newBook)
                    Toast.makeText(context, "✅ Saved to Library", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
            ) { Text("Save to Library", color = Color.White) }
        }

        // 📸 Photo picker dialog
        if (showPhotoDialog) {
            AlertDialog(
                onDismissRequest = { showPhotoDialog = false },
                title = { Text("Add Photo") },
                text = { Text("Choose how to add a photo for this book:") },
                confirmButton = {
                    TextButton(onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            val uri = createImageFile(context)
                            if (uri != null) {
                                photoUri = uri
                                cameraLauncher.launch(uri)
                            }
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                        showPhotoDialog = false
                    }) { Text("Take Photo") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                        showPhotoDialog = false
                    }) { Text("Choose from Gallery") }
                }
            )
        }
    }
}

/** Helper to create an image file for camera capture */
private fun createImageFile(context: android.content.Context): Uri? {
    return try {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir: File? = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    } catch (e: IOException) {
        e.printStackTrace()
        null
    }
}
