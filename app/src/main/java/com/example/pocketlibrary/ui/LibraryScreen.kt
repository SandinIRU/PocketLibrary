package com.example.pocketlibrary.ui

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pocketlibrary.data.DataStoreManager
import com.example.pocketlibrary.viewmodel.LibraryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(navController: NavController, viewModel: LibraryViewModel = viewModel()) {
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager(context) }
    val scope = rememberCoroutineScope()

    val books by viewModel.books.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }

    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }

    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp
    val isWideScreen = screenWidthDp >= 600

    // --- Restore scroll position ---
    LaunchedEffect(Unit) {
        val index = dataStore.scrollIndex.first()
        val offset = dataStore.scrollOffset.first()
        listState.scrollToItem(index, offset)
        viewModel.syncFromFirebase()
    }

    // --- Save scroll position ---
    DisposableEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        onDispose {
            scope.launch {
                dataStore.saveScrollPosition(
                    listState.firstVisibleItemIndex,
                    listState.firstVisibleItemScrollOffset
                )
            }
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("My Library") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    if (it.isNotBlank()) viewModel.searchBooks(it)
                    else viewModel.searchBooks("")
                },
                label = { Text("Search My Books") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            if (books.isEmpty()) {
                Text("No books saved yet. Add some from Search or Manual Entry.")
            } else {
                if (isWideScreen) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(books.size) { index ->
                            BookCardLibrary(books[index], navController, viewModel)
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(books.size) { index ->
                            BookCardLibrary(books[index], navController, viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookCardLibrary(
    book: com.example.pocketlibrary.data.LibraryBook,
    navController: NavController,
    viewModel: LibraryViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable {
                val safeTitle = Uri.encode(book.title ?: "Unknown")
                val safeAuthor = Uri.encode(book.author ?: "Unknown")
                val safeYear = Uri.encode(book.year?.toString() ?: "Unknown Year")
                val coverUrl = when {
                    !book.imageUri.isNullOrBlank() -> Uri.encode(book.imageUri)
                    book.coverId != null -> Uri.encode("https://covers.openlibrary.org/b/id/${book.coverId}-L.jpg")
                    else -> Uri.encode("https://via.placeholder.com/200x300.png?text=No+Image")
                }
                navController.navigate("detail/$safeTitle/$safeAuthor/$coverUrl/$safeYear")
            },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = when {
                    !book.imageUri.isNullOrBlank() -> book.imageUri
                    book.coverId != null -> "https://covers.openlibrary.org/b/id/${book.coverId}-M.jpg"
                    else -> "https://via.placeholder.com/100x150.png?text=No+Image"
                },
                contentDescription = book.title,
                modifier = Modifier.size(80.dp)
            )
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(book.title ?: "Unknown Title", style = MaterialTheme.typography.titleMedium)
                Text(book.author ?: "Unknown Author", style = MaterialTheme.typography.bodySmall)
                Text(book.year?.toString() ?: "Year N/A", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Button(onClick = { viewModel.deleteBook(book) }) { Text("Remove") }
            }
        }
    }
}
