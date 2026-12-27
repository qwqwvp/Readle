package com.readle.app.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.ReaderMode
import com.readle.app.ui.theme.ReadleBackground
import com.readle.app.ui.theme.ReadlePrimary
import com.readle.app.ui.theme.ReadleSurface
import com.readle.app.ui.theme.ReadleSurfaceVariant
import com.readle.app.ui.theme.ReadleTextPrimary
import com.readle.app.ui.theme.ReadleTextSecondary
import org.koin.androidx.compose.koinViewModel

/**
 * ReaderScreen — главный экран чтения.
 * 
 * LAYER ARCHITECTURE (снизу вверх):
 * 1. Pinch-to-zoom layer — detectTransformGestures
 * 2. Tap navigation — 3 зоны (лево/центр/право)
 * 3. PageViewer — отображение страниц
 * 4. Loading indicator — поверх всего
 * 5. Top controls pill — плавающая таблетка сверху
 * 6. Bottom bar — плавающая таблетка снизу
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookId: String,
    onBack: () -> Unit,
    viewModel: ReaderViewModel = koinViewModel(),
) {
    androidx.compose.runtime.LaunchedEffect(bookId) {
        viewModel.setBookId(bookId)
        viewModel.loadBook()
    }

    val uiState by viewModel.state.collectAsState()
    val book = viewModel.getBook()
    val totalPages = viewModel.getTotalPages()
    val currentPage = viewModel.getCurrentPage()
    val format = book?.format ?: ArchiveFormat.UNKNOWN

    // Локальное состояние zoom/pan
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var currentZoom by remember { mutableFloatStateOf(1f) }
    var currentPan by remember { mutableStateOf(Offset.Zero) }
    var showModeMenu by remember { mutableStateOf(false) }

    // Видимость UI
    var showControls by remember { mutableStateOf(true) }

    // Одна страница — без навигации, без controls
    val isSinglePage = totalPages <= 1

    // Сброс zoom/pan при смене страницы
    androidx.compose.runtime.LaunchedEffect(currentPage, isSinglePage) {
        if (!isSinglePage) {
            zoom = 1f
            panOffset = Offset.Zero
            currentZoom = 1f
            currentPan = Offset.Zero
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReadleBackground)
    ) {
        // ===== MAIN CONTENT AREA =====
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // ===== LAYER 3: PageViewer (контент) =====
            val currentPageData = uiState.pages[currentPage]
            val nextPageData = uiState.pages[currentPage + 1]
            
            val currentPageBytes = currentPageData?.bytes
            val nextPageBytes = nextPageData?.bytes
            val panels = currentPageData?.panels ?: emptyList()
            val bubbles = currentPageData?.bubbles ?: emptyList()
            
            // Все страницы для scroll mode
            val allPages = uiState.pages.mapValues { it.value.bytes }

            PageViewer(
                currentPageBytes = currentPageBytes,
                nextPageBytes = nextPageBytes,
                mode = uiState.mode,
                rtl = book?.isManga ?: false,
                panels = panels,
                bubbles = bubbles,
                currentBubbleIndex = 0,
                currentPanelIndex = 0,
                onNavigate = { delta ->
                    if (delta > 0) viewModel.nextPage()
                    else viewModel.previousPage()
                },
                onBubbleTap = { bubble ->
                    viewModel.translateBubble(bubble)
                },
                onPanelTap = {},
                onBubbleIndexChange = {},
                onPanelIndexChange = {},
                zoom = zoom,
                panOffset = panOffset,
                onZoomPanChange = { newZoom, newPan ->
                    zoom = newZoom
                    panOffset = newPan
                },
                format = format,
                allPages = allPages,
                modifier = Modifier.fillMaxSize()
            )

            // ===== LAYER 1: Pinch zoom (detectTransformGestures) =====
            val zoomableModes = listOf(ReaderMode.SINGLE, ReaderMode.SPREAD, ReaderMode.ZOOM)
            if (!isSinglePage && uiState.mode in zoomableModes) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { center, pan, zoomChange, _ ->
                                currentZoom = (currentZoom * zoomChange).coerceIn(1f, 5f)
                                currentPan = currentPan + pan
                                zoom = currentZoom
                                panOffset = currentPan
                            }
                        }
                )
            }

            // ===== LAYER 2: Tap navigation — 3 зоны (лево/центр/право) =====
            if (!isSinglePage) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Левая зона 20% — назад
                    Box(
                        modifier = Modifier
                            .weight(0.2f)
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = { viewModel.previousPage() },
                                    onDoubleTap = { showControls = !showControls }
                                )
                            }
                    )

                    // Центр 60% — без тапов (только зум)
                    Box(modifier = Modifier.weight(0.6f).fillMaxSize())

                    // Правая зона 20% — вперёд
                    Box(
                        modifier = Modifier
                            .weight(0.2f)
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = { viewModel.nextPage() },
                                    onDoubleTap = { showControls = !showControls }
                                )
                            }
                    )
                }
            }

            // ===== LAYER 4: Loading indicator (поверх всего) =====
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(ReadleBackground.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = ReadlePrimary,
                        strokeWidth = 3.dp
                    )
                }
            }

            // ===== TOP CONTROLS PILL — плавающая таблетка сверху =====
            if (showControls && !isSinglePage) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ReadleSurface.copy(alpha = 0.95f)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Кнопка назад
                            IconButton(onClick = onBack) {
                                Text(
                                    text = "‹",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ReadleTextPrimary
                                )
                            }

                            // Название книги (середина)
                            Text(
                                text = book?.title ?: "Reading",
                                style = MaterialTheme.typography.labelMedium,
                                color = ReadleTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            )

                            // Избранное
                            IconButton(onClick = {}) {
                                Text(
                                    text = if (book?.isFavorite == true) "❤" else "♡",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (book?.isFavorite == true) Color(0xFFFF5252) else ReadleTextPrimary
                                )
                            }

                            // Зум +/− (скрыть в scroll mode)
                            if (uiState.mode != ReaderMode.SCROLL) {
                                IconButton(
                                    onClick = { zoom = (zoom - 0.25f).coerceAtLeast(1f) },
                                    enabled = zoom > 1f
                                ) {
                                    Text(
                                        text = "−",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (zoom > 1f) ReadleTextPrimary else ReadleTextSecondary.copy(alpha = 0.3f)
                                    )
                                }
                                Text(
                                    text = "${(zoom * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ReadleTextPrimary,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(
                                    onClick = { zoom = (zoom + 0.25f).coerceAtMost(5f) },
                                    enabled = zoom < 5f
                                ) {
                                    Text(
                                        text = "+",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (zoom < 5f) ReadleTextPrimary else ReadleTextSecondary.copy(alpha = 0.3f)
                                    )
                                }
                            }

                            // Выбор режима — круглая кнопка
                            Box {
                                IconButton(onClick = { showModeMenu = !showModeMenu }) {
                                    Text(
                                        text = getModeIcon(uiState.mode),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                DropdownMenu(
                                    expanded = showModeMenu,
                                    onDismissRequest = { showModeMenu = false }
                                ) {
                                    ReaderMode.values().forEach { mode ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = getModeIcon(mode),
                                                        modifier = Modifier.padding(end = 8.dp)
                                                    )
                                                    Text(mode.displayName)
                                                }
                                            },
                                            onClick = {
                                                viewModel.setMode(mode)
                                                showModeMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== BOTTOM BAR =====
        if (showControls && !isSinglePage) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp)
                    .padding(bottom = 8.dp)
                    .height(72.dp),
                colors = CardDefaults.cardColors(containerColor = ReadleSurface.copy(alpha = 0.95f)),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Прогресс-бар
                    LinearProgressIndicator(
                        progress = if (totalPages > 0) ((currentPage + 1) / totalPages.toFloat()).coerceAtMost(1f) else 0f,
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = ReadlePrimary,
                        trackColor = ReadleSurfaceVariant
                    )
                    // Кнопки навигации
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.previousPage() },
                            enabled = currentPage > 0
                        ) {
                            Text(
                                text = "‹",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (currentPage > 0) ReadleTextPrimary else ReadleTextSecondary.copy(alpha = 0.3f)
                            )
                        }
                        Text(
                            text = "${currentPage + 1} / $totalPages",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = ReadleTextPrimary
                        )
                        IconButton(
                            onClick = { viewModel.nextPage() },
                            enabled = currentPage < totalPages - 1
                        ) {
                            Text(
                                text = "›",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (currentPage < totalPages - 1) ReadleTextPrimary else ReadleTextSecondary.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Иконка для режима чтения.
 */
private fun getModeIcon(mode: ReaderMode): String = when (mode) {
    ReaderMode.SINGLE -> "🖼"
    ReaderMode.SPREAD -> "↔"
    ReaderMode.SCROLL -> "↕"
    ReaderMode.PANEL -> "▦"
    ReaderMode.BUBBLE -> "◉"
    ReaderMode.ZOOM -> "🔍"
}
