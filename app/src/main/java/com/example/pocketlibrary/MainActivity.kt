package com.example.pocketlibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketlibrary.ui.AppNavHost
import com.example.pocketlibrary.ui.SplashScreen
import com.example.pocketlibrary.ui.theme.PocketLibraryTheme
import com.example.pocketlibrary.viewmodel.LibraryViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PocketLibraryTheme {
                //  Initialize LibraryViewModel
                val libraryViewModel: LibraryViewModel = viewModel()

                //  Show splash first
                var showSplash by remember { mutableStateOf(true) }

                // ⏳ Wait for 2 seconds, then show main app
                LaunchedEffect(Unit) {
                    delay(2000) // 2 seconds splash duration
                    showSplash = false
                    // Sync after splash
                    libraryViewModel.syncFromFirebase()
                }

                // 🪄 Decide which screen to show
                if (showSplash) {
                    SplashScreen()
                } else {
                    AppNavHost()
                }
            }
        }
    }
}
