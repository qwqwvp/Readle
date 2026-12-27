package com.readle.app.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.Bubble
import com.readle.app.domain.model.Panel
import com.readle.app.domain.model.ReaderMode
import com.readle.app.ui.theme.ReadleBackground
import com.readle.app.ui.theme.ReadlePrimary
import com.readle.app.ui.theme.ReadlePrimaryLight
import com.readle.app.ui.theme.ReadleSurface
import com.readle.app.ui.theme.ReadleSurfaceVariant
import com.readle.app.ui.theme.ReadleTextPrimary
import com.readle.app.ui.theme.ReadleTextSecondary
import org.koin.androidx.compose.koinViewModel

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

    val state by viewModel.state.collectAsState()
    val book = viewModel.getBook()
    val totalPages = viewModel.getTotalPages()
    val currentPage = viewModel.getCurrentPage()
    val format = book?.format ?: ArchiveFormat.UNKNOWN

    var showControls by remember { mutableStateOf(true) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    // Mode selector dropdown
    var showModeMenu by remember { mutableStateOf(false) }

    // Tap zone configuration — based on ComicFlip navigation zones
    // Left 23% = previous page, Right 23% = next page, Center = toggle UI
    val tapLeftZone = remember { mutableFloatStateOf(0.23f) }
    val tapRightZone = remember { mutableFloatStateOf(0.77f) }

    val isSinglePage = totalPages <= 1
    if (!isSinglePage) {
        androidx.compose.runtime.LaunchedEffect(currentPage) {
            zoom = 1f
            panOffset = Offset.Zero
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReadleBackground)
    ) {
        // ===== TOP BAR =====
        AnimatedVisibility(
            visible = showControls && !isSinglePage,
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(ReadleBackground)
                    .zIndex(2f)
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = book?.title ?: "Reading",
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Text("‹", style = MaterialTheme.typography.titleLarge)
                        }
                    },
                    actions = {
                        // Favorite
                        IconButton(onClick = {}) {
                            Text(
                                text = if (book?.isFavorite == true) "❤" else "♡",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (book?.isFavorite == true) Color(0xFFFF5252) else ReadleTextPrimary
                            )
                        }
                        
                        // Mode selector dropdown
                        Box {
                            IconButton(onClick = { showModeMenu = !showModeMenu }) {
                                Text(
                                    text = when (state.mode) {
                                        ReaderMode.SINGLE -> "🖼"
                                        ReaderMode.SPREAD -> "↔"
                                        ReaderMode.SCROLL -> "↕"
                                        ReaderMode.PANEL -> "▦"
                                        ReaderMode.BUBBLE -> "◉"
                                        ReaderMode.ZOOM -> "🔍"
                                    },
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
                                                    text = when (mode) {
                                                        ReaderMode.SINGLE -> "🖼"
                                                        ReaderMode.SPREAD -> "↔"
                                                        ReaderMode.SCROLL -> "↕"
                                                        ReaderMode.PANEL -> "▦"
                                                        ReaderMode.BUBBLE -> "◉"
                                                        ReaderMode.ZOOM -> "🔍"
                                                    },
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
                )
            }
        }

        // ===== CONTENT AREA =====
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable {
                    if (!isSinglePage) showControls = !showControls
                }
        ) {
            val currentPageData = state.pages[currentPage]
            val nextPageData = state.pages[currentPage + 1]
            val currentPageBytes = currentPageData?.bytes
            val nextPageBytes = nextPageData?.bytes
            val panels = currentPageData?.panels ?: emptyList()
            val bubbles = currentPageData?.bubbles ?: emptyList()

            PageViewer(
                currentPageBytes = currentPageBytes,
                nextPageBytes = nextPageBytes,
                mode = state.mode,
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
                modifier = Modifier.fillMaxSize()
            )

            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().background(ReadleBackground.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(color = ReadlePrimary, strokeWidth = 3.dp)
                }
            }

            TapNavigationLayer(
                modifier = Modifier.fillMaxSize(),
                onLeftTap = { viewModel.previousPage() },
                onRightTap = { viewModel.nextPage() },
                onDoubleTap = { showControls = !showControls },
                leftZone = tapLeftZone.floatValue,
                rightZone = tapRightZone.floatValue,
                enabled = !isSinglePage
            )
        }

        // ===== PROGRESS BAR =====
        AnimatedVisibility(
            visible = showControls && !isSinglePage,
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(ReadleBackground)
            ) {
                LinearProgressIndicator(
                    progress = if (totalPages > 0) ((currentPage + 1) / totalPages.toFloat()).coerceAtMost(1f) else 0f,
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = ReadlePrimary,
                    trackColor = ReadleSurfaceVariant
                )
            }
        }

        // ===== BOTTOM BAR — zoom controls only =====
        AnimatedVisibility(
            visible = showControls && !isSinglePage,
            enter = fadeIn(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ReadleBackground)
                    .zIndex(2f)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .padding(bottom = 8.dp)
                        .shadow(8.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ReadleSurface.copy(alpha = 0.95f)),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        // Row 1: Page nav
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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

                        Spacer(modifier = Modifier.height(4.dp))

                        // Row 2: Zoom controls only (mode moved to TopAppBar dropdown)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Zoom controls
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { zoom = (zoom - 0.25f).coerceAtLeast(1f) },
                                    enabled = zoom > 1f
                                ) {
                                    Text(
                                        text = "−",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (zoom > 1f) ReadleTextPrimary else ReadleTextSecondary.copy(alpha = 0.3f)
                                    )
                                }
                                Text(
                                    text = "${(zoom * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ReadleTextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { zoom = (zoom + 0.25f).coerceAtMost(5f) },
                                    enabled = zoom < 5f
                                ) {
                                    Text(
                                        text = "+",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (zoom < 5f) ReadleTextPrimary else ReadleTextSecondary.copy(alpha = 0.3f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TapNavigationLayer(
    modifier: Modifier = Modifier,
    onLeftTap: () -> Unit,
    onRightTap: () -> Unit,
    onDoubleTap: () -> Unit,
    leftZone: Float,
    rightZone: Float,
    enabled: Boolean,
) {
    Box(
        modifier = modifier
            .pointerInput(enabled, leftZone, rightZone) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onTap = { offset ->
                        val zone = offset.x / size.width
                        if (zone < leftZone) {
                            onLeftTap()
                        } else if (zone > rightZone) {
                            onRightTap()
                        } else {
                            onDoubleTap()
                        }
                    },
                    onDoubleTap = {
                        onDoubleTap()
                    }
                )
            }
    )
}

@Composable
fun ModeButton(
    icon: String,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) ReadlePrimary.copy(alpha = 0.2f) else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) ReadlePrimary else ReadleTextSecondary
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) ReadlePrimary else ReadleTextSecondary,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}
