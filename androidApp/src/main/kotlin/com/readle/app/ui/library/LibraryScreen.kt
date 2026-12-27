package com.readle.app.ui.library

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import com.readle.app.domain.model.ComicBook
import com.readle.app.domain.model.ReadingProgress
import com.readle.app.domain.model.ReadingState
import com.readle.app.ui.theme.ReadleAccent
import org.koin.androidx.compose.koinViewModel
import com.readle.app.ui.theme.ReadleBackground
import com.readle.app.ui.theme.ReadlePrimary
import com.readle.app.ui.theme.ReadlePrimaryLight
import com.readle.app.ui.theme.ReadleSurface
import com.readle.app.ui.theme.ReadleSurfaceVariant
import com.readle.app.ui.theme.ReadleTextPrimary
import com.readle.app.ui.theme.ReadleTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel = koinViewModel(),
    onNavigateToReader: (String) -> Unit = {},
    onNavigateToDetails: (String) -> Unit = {},
    onNavigateToImport: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
) {
    val books by viewModel.allBooks.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showSearch by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf<ComicBook?>(null) }
    var showRenameDialog by remember { mutableStateOf<ComicBook?>(null) }
    var newTitle by remember { mutableStateOf("") }
    val tabs = listOf("Библиотека", "Избранное", "Статистика")

    Scaffold(
        topBar = {
            Box(modifier = Modifier.background(ReadleSurface)) {
                TopAppBar(
                    title = {
                        AnimatedContent(
                            targetState = showSearch,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            content = { show ->
                                if (show) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = searchQuery,
                                            onValueChange = { viewModel.search(it) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp),
                                            placeholder = { Text("Поиск...") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(28.dp),
                                        )
                                        IconButton(onClick = {
                                            if (searchQuery.isBlank()) {
                                                showSearch = false
                                            } else {
                                                viewModel.clearSearch()
                                            }
                                        }) {
                                            Text("✕", style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Readle",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                }
                            }
                        )
                    },
                    actions = {
                        if (!showSearch) {
                            IconButton(onClick = { showSearch = true }) {
                                Text("🔍", style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(onClick = onNavigateToSettings) {
                                Text("⚙", style = MaterialTheme.typography.titleMedium)
                            }
                            IconButton(onClick = onNavigateToImport) {
                                Text("＋", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = ReadleSurface,
                contentColor = ReadleTextSecondary,
                tonalElevation = 0.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        icon = {
                            Text(
                                text = when (index) {
                                    0 -> "📚"
                                    1 -> "☆"
                                    2 -> "📊"
                                    else -> "📚"
                                },
                                style = MaterialTheme.typography.headlineSmall
                            )
                        },
                        label = { Text(title) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = ReadlePrimary,
                            selectedTextColor = ReadlePrimary,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        },
        containerColor = ReadleBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> LibraryContent(
                    books = books,
                    isLoading = isLoading,
                    onBookClick = onNavigateToReader,
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onNavigateToImport = onNavigateToImport,
                    onRenameBook = { book ->
                        newTitle = book.title
                        showRenameDialog = book
                    },
                    onDeleteBook = { book -> showDeleteDialog = book },
                    modifier = Modifier.weight(1f)
                )
                1 -> FavoritesContent(
                    books = books.filter { it.isFavorite },
                    isLoading = isLoading,
                    onBookClick = onNavigateToReader,
                    modifier = Modifier.weight(1f)
                )
                2 -> StatisticsContent(modifier = Modifier.weight(1f))
            }
        }
    }

    showDeleteDialog?.let { book ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Удалить книгу?") },
            text = { Text("Книга \"${book.title}\" будет удалена из библиотеки.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBook(book.id)
                    showDeleteDialog = null
                }) {
                    Text("Удалить", color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    showRenameDialog?.let { book ->
        AlertDialog(
            onDismissRequest = { showRenameDialog = null },
            title = { Text("Переименовать книгу?") },
            text = {
                Column {
                    Text("Текущее название: ${book.title}")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Новое название") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank()) {
                        viewModel.renameBook(book.id, newTitle)
                        showRenameDialog = null
                        newTitle = ""
                    }
                }) {
                    Text("Переименовать")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRenameDialog = null
                    newTitle = ""
                }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
fun LibraryContent(
    books: List<ComicBook>,
    isLoading: Boolean,
    onBookClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onNavigateToImport: () -> Unit,
    onRenameBook: (ComicBook) -> Unit,
    onDeleteBook: (ComicBook) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = ReadlePrimary,
                strokeWidth = 3.dp
            )
        }
        return
    }

    if (books.isEmpty()) {
        EmptyLibraryContent(
            onImport = onNavigateToImport,
            modifier = modifier
        )
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(books, key = { it.id }) { book ->
            BookCard(
                book = book,
                onClick = { onBookClick(book.id) },
                onToggleFavorite = { onToggleFavorite(book.id) },
                onRename = { onRenameBook(book) },
                onDelete = { onDeleteBook(book) },
                modifier = Modifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCard(
    book: ComicBook,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Long-press detection layer OUTSIDE the Card to avoid onClick conflict
    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        onRename()
                    }
                )
            }
    ) {
        ElevatedCard(
        onClick = onClick,
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = ReadleSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(ReadleSurfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ReadlePrimary.copy(alpha = 0.3f),
                                    ReadleSurfaceVariant
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "📖",
                            modifier = Modifier.size(48.dp),
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = book.format.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = ReadleTextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .shadow(4.dp, CircleShape)
                ) {
                    Text(
                        text = if (book.isFavorite) "❤" else "♡",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (book.isFavorite) Color(0xFFFF5252) else ReadleTextPrimary
                    )
                }

                if (book.isManga) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart)
                            .shadow(4.dp, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(ReadleAccent.copy(alpha = 0.9f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "МАНГА",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ReadleTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                book.series?.let { series ->
                    Text(
                        text = series,
                        style = MaterialTheme.typography.bodySmall,
                        color = ReadlePrimaryLight,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                book.progress?.let { progress ->
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (progress.state) {
                                    ReadingState.UNREAD -> "Не начато"
                                    ReadingState.READING -> "Стр. ${progress.currentPage + 1} / ${progress.totalPages}"
                                    ReadingState.DONE -> "Прочитано"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = ReadleTextSecondary
                            )
                            Text(
                                text = "${(progress.readPercentage * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = ReadlePrimaryLight
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = progress.readPercentage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = ReadlePrimary,
                            trackColor = ReadleSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
fun EmptyLibraryContent(
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ReadleSurface.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📚",
                modifier = Modifier.size(64.dp),
                style = MaterialTheme.typography.displayLarge,
                color = ReadlePrimary.copy(alpha = 0.4f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Коллекция пуста",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ReadleTextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Импортируйте CBR, CBZ или изображения, чтобы начать чтение",
            style = MaterialTheme.typography.bodyMedium,
            color = ReadleTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        FilledTonalButton(
            onClick = onImport,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "＋",
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Импортировать",
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeatureCard(
                icon = "🌞",
                title = "Чтение комиксов",
                description = "Поддержка CBR, CBZ, ZIP и изображений"
            )
            FeatureCard(
                icon = "🔧",
                title = "Умное чтение",
                description = "Режимы: страница, разворот, лента, панели"
            )
            FeatureCard(
                icon = "👤",
                title = "AI помощник",
                description = "Перевод баблов и анализ персонажей"
            )
        }
    }
}

@Composable
fun FeatureCard(
    icon: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ReadleSurface.copy(alpha = 0.5f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            modifier = Modifier.size(24.dp),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = ReadleTextPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelMedium,
                color = ReadleTextSecondary
            )
        }
    }
}

@Composable
fun FavoritesContent(
    books: List<ComicBook>,
    isLoading: Boolean,
    onBookClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ReadlePrimary, strokeWidth = 3.dp)
        }
        return
    }

    if (books.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "♡",
                modifier = Modifier.size(64.dp),
                style = MaterialTheme.typography.displayLarge,
                color = ReadleTextSecondary.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Нет избранных",
                style = MaterialTheme.typography.titleLarge,
                color = ReadleTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Нажмите ♡ на карточке книги, чтобы добавить в избранное",
                style = MaterialTheme.typography.bodyMedium,
                color = ReadleTextSecondary.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        items(books, key = { it.id }) { book ->
            BookCard(
                book = book,
                onClick = { onBookClick(book.id) },
                onToggleFavorite = {},
                onRename = {},
                onDelete = {},
                modifier = Modifier
            )
        }
    }
}

@Composable
fun StatisticsContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Статистика",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ReadleTextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = "📚",
                value = "0",
                label = "Книг",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = "▶",
                value = "0",
                label = "Прочитано",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = "📄",
                value = "0",
                label = "Страниц",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = "⏱",
                value = "0ч",
                label = "Время",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Добавьте книги, чтобы видеть статистику чтения",
            style = MaterialTheme.typography.bodyMedium,
            color = ReadleTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun StatCard(
    icon: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = ReadleSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = icon,
                modifier = Modifier.size(28.dp),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ReadleTextPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ReadleTextSecondary
            )
        }
    }
}
