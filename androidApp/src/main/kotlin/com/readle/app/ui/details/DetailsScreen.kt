package com.readle.app.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.readle.app.domain.model.ReadingState
import com.readle.app.ui.theme.*
import org.koin.androidx.compose.koinViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    bookId: String,
    onBack: () -> Unit,
    onRead: () -> Unit,
    viewModel: DetailsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val book = state.book

    Scaffold(
        containerColor = ReadleBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = book?.title ?: "Детали",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ReadleTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад",
                            tint = ReadleTextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Text(
                            text = if (state.isFavorite) "❤" else "♡",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.isFavorite) Color(0xFFFF5252) else ReadleTextPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Cover section
            book?.let { b ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(ReadleSurface)
                ) {
                    if (!b.coverPath.isNullOrEmpty() && File(b.coverPath).exists()) {
                        AsyncImage(
                            model = b.coverPath,
                            contentDescription = b.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ReadlePrimary.copy(alpha = 0.4f),
                                        ReadleSurfaceVariant
                                    )
                                )
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "📖",
                                style = MaterialTheme.typography.displayLarge,
                                color = ReadleTextPrimary.copy(alpha = 0.3f)
                            )
                        }
                    }

                    if (b.isManga) {
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .align(Alignment.TopStart)
                                .shadow(4.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(ReadlePrimary.copy(alpha = 0.9f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "МАНГА",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Info section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = book?.title ?: "",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = ReadleTextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                book?.series?.let { series ->
                    Text(
                        text = series,
                        style = MaterialTheme.typography.titleMedium,
                        color = ReadlePrimaryLight,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                book?.let { b ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (b.year != null) MetaChip("📅", b.year.toString())
                        if (b.genre != null) MetaChip("🎭", b.genre)
                        if (b.writer != null) MetaChip("✍️", b.writer)
                    }
                }

                // Reading progress
                if (book != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = ReadleSurface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Прогресс чтения",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ReadleTextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when (book.progress?.state) {
                                        ReadingState.UNREAD -> "Не начато"
                                        ReadingState.READING -> "Стр. ${book.progress.currentPage + 1} / ${book.pageCount}"
                                        ReadingState.DONE -> "Прочитано"
                                        null -> "Не начато"
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = ReadleTextSecondary
                                )
                                Text(
                                    text = "${(book.progress?.readPercentage ?: 0f) * 100}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ReadlePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LinearProgressIndicator(
                                progress = book.progress?.readPercentage ?: 0f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = ReadlePrimary,
                                trackColor = ReadleSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = onRead,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ReadlePrimary)
                            ) {
                                Text(
                                    text = "▶ Читать",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Synopsis
                book?.synopsis?.let { synopsis ->
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Описание",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ReadleTextPrimary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReadleTextSecondary,
                        textAlign = TextAlign.Justify,
                        lineHeight = 20.sp
                    )
                }

                // Characters
                book?.characters?.takeIf { it.isNotEmpty() }?.let { chars ->
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Персонажи",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ReadleTextPrimary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Column {
                        chars.forEachIndexed { index, char ->
                            AssistChip(
                                onClick = { },
                                label = {
                                    Text(
                                        text = char,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ReadleTextPrimary
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = ReadleSurface
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            if (index < chars.size - 1) Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun MetaChip(icon: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ReadleSurface.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = icon, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = ReadleTextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}
