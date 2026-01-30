package com.example.pocketlibrary.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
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
import com.example.pocketlibrary.data.LibraryBook
import com.example.pocketlibrary.viewmodel.BookViewModel
import com.example.pocketlibrary.viewmodel.LibraryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: BookViewModel = viewModel(),
    libraryViewModel: LibraryViewModel = viewModel()
) {
    val context = LocalContext.current
    val dataStore = remember { DataStoreManager(context) }
    val scope = rememberCoroutineScope()

    val books by viewModel.books.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var query by rememberSaveable { mutableStateOf("") }

    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }

    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp
    val isWideScreen = screenWidthDp >= 600

    // --- Restore last query & scroll ---
    LaunchedEffect(Unit) {
        val lastQuery = dataStore.lastQuery.first()
        if (lastQuery.isNotBlank() && query.isBlank()) {
            query = lastQuery
            viewModel.searchBooks(lastQuery)
        }

        val index = dataStore.scrollIndex.first()
        val offset = dataStore.scrollOffset.first()
        listState.scrollToItem(index, offset)
    }

    // --- Save state when changed ---
    DisposableEffect(query) {
        onDispose { scope.launch { dataStore.saveLastQuery(query) } }
    }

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

    Scaffold(topBar = { TopAppBar(title = { Text("Pocket Library – Search") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search Books") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { viewModel.searchBooks(query) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Search") }

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }

            error?.let {
                Column {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { navController.navigate("manual") }) {
                        Text("Add Book Manually")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // --- Adaptive Layout ---
            if (isWideScreen) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(books.size) { index ->
                        val book = books[index]
                        BookCard(
                            title = book.title,
                            author = book.author?.firstOrNull(),
                            year = book.year,
                            coverId = book.coverId,
                            onClick = {
                                val coverUrl = if (book.coverId != null)
                                    "https://covers.openlibrary.org/b/id/${book.coverId}-L.jpg"
                                else
                                    "https://via.placeholder.com/200x300.png?text=No+Image"

                                val encodedUrl = URLEncoder.encode(
                                    coverUrl,
                                    StandardCharsets.UTF_8.toString()
                                )
                                val safeTitle = URLEncoder.encode(
                                    book.title ?: "Unknown",
                                    StandardCharsets.UTF_8.toString()
                                )
                                val safeAuthor = URLEncoder.encode(
                                    book.author?.firstOrNull() ?: "Unknown",
                                    StandardCharsets.UTF_8.toString()
                                )
                                val safeYear = URLEncoder.encode(
                                    book.year?.toString() ?: "Unknown Year",
                                    StandardCharsets.UTF_8.toString()
                                )
                                navController.navigate("detail/$safeTitle/$safeAuthor/$encodedUrl/$safeYear")
                            },
                            onSaveClick = {
                                val id = "${book.title}_${book.year}"
                                val libBook = LibraryBook(
                                    id, book.title, book.author?.firstOrNull(), book.year, book.coverId
                                )
                                libraryViewModel.addBook(libBook)
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(books) { book ->
                        BookCard(
                            title = book.title,
                            author = book.author?.firstOrNull(),
                            year = book.year,
                            coverId = book.coverId,
                            onClick = {
                                val coverUrl = if (book.coverId != null)
                                    "https://covers.openlibrary.org/b/id/${book.coverId}-L.jpg"
                                else
                                    "https://via.placeholder.com/200x300.png?text=No+Image"

                                val encodedUrl = URLEncoder.encode(
                                    coverUrl,
                                    StandardCharsets.UTF_8.toString()
                                )
                                val safeTitle = URLEncoder.encode(
                                    book.title ?: "Unknown",
                                    StandardCharsets.UTF_8.toString()
                                )
                                val safeAuthor = URLEncoder.encode(
                                    book.author?.firstOrNull() ?: "Unknown",
                                    StandardCharsets.UTF_8.toString()
                                )
                                val safeYear = URLEncoder.encode(
                                    book.year?.toString() ?: "Unknown Year",
                                    StandardCharsets.UTF_8.toString()
                                )
                                navController.navigate("detail/$safeTitle/$safeAuthor/$encodedUrl/$safeYear")
                            },
                            onSaveClick = {
                                val id = "${book.title}_${book.year}"
                                val libBook = LibraryBook(
                                    id, book.title, book.author?.firstOrNull(), book.year, book.coverId
                                )
                                libraryViewModel.addBook(libBook)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookCard(
    title: String?,
    author: String?,
    year: Int?,
    coverId: Int?,
    onClick: (() -> Unit)? = null,
    onSaveClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick?.invoke() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = if (coverId != null)
                    "https://covers.openlibrary.org/b/id/${coverId}-M.jpg"
                else
                    "https://via.placeholder.com/100x150.png?text=No+Image",
                contentDescription = title,
                modifier = Modifier.size(80.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title ?: "Unknown Title", style = MaterialTheme.typography.titleMedium)
                Text(author ?: "Unknown Author", style = MaterialTheme.typography.bodySmall)
                Text(year?.toString() ?: "Year N/A", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Button(onClick = { onSaveClick?.invoke() }) { Text("Save") }
            }
        }
    }
}
