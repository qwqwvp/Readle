package com.readle.app.ui.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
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
    // Set the current book ID for the ViewModel
    androidx.compose.runtime.LaunchedEffect(bookId) {
        viewModel.setBookId(bookId)
        viewModel.loadBook()
    }

    val state by viewModel.state.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val book = viewModel.getBook()
    val totalPages = viewModel.getTotalPages()
    val currentPage = viewModel.getCurrentPage()

    var showControls by remember { mutableStateOf(true) }
    var zoom by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReadleBackground)
    ) {
        // Page content area with PageViewer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoomChange, _ ->
                        // Zoom handled inside PageViewer
                    }
                }
                .clickable {
                    showControls = !showControls
                },
            contentAlignment = Alignment.Center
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
                modifier = Modifier.fillMaxSize()
            )

            // Loading indicator
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ReadleBackground.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = ReadlePrimary,
                        strokeWidth = 3.dp
                    )
                }
            }
        }

        // Top controls
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(animationSpec = tween(200)) + slideInVertically(initialOffsetY = { it / 4 }),
            exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(targetOffsetY = { it / 4 })
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f)
            ) {
                // Top bar
                Box(modifier = Modifier.background(ReadleBackground.copy(alpha = 0.9f))) {
                    TopAppBar(
                        title = {
                            Text(
                                text = book?.title ?: "Reading",
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Text("‹", style = MaterialTheme.typography.titleLarge)
                            }
                        },
                        actions = {
                            IconButton(onClick = { /* toggle favorite */ }) {
                                Text(
                                    text = if (book?.isFavorite == true) "❤" else "♡",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (book?.isFavorite == true) Color(0xFFFF5252) else ReadleTextPrimary
                                )
                            }
                            IconButton(onClick = { /* show mode menu */ }) {
                                Text(
                                    text = when (state.mode) {
                                        ReaderMode.SINGLE -> "🖼"
                                        ReaderMode.SPREAD -> "↔"
                                        ReaderMode.SCROLL -> "↕"
                                        ReaderMode.PANEL -> "▦"
                                        ReaderMode.BUBBLE -> "◉"
                                        ReaderMode.ZOOM -> "＋"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ReadlePrimaryLight
                                )
                            }
                            IconButton(onClick = { /* Settings */ }) {
                                Text("⚙", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Bottom controls
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(animationSpec = tween(200)) + slideInVertically(initialOffsetY = { it / 2 }),
            exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(targetOffsetY = { it / 2 })
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(1f)
            ) {
                // Page indicator
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 16.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ReadleSurface.copy(alpha = 0.95f)),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Page numbers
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
                                style = MaterialTheme.typography.titleMedium,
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

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress bar
                        LinearProgressIndicator(
                            progress = if (totalPages > 0) (currentPage.toFloat() + 1) / totalPages else 0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = ReadlePrimary,
                            trackColor = ReadleSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mode buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ModeButton(
                                icon = "🖼",
                                label = "Стр.",
                                isSelected = state.mode == ReaderMode.SINGLE,
                                onClick = { viewModel.setMode(ReaderMode.SINGLE) }
                            )
                            ModeButton(
                                icon = "↔",
                                label = "Разв.",
                                isSelected = state.mode == ReaderMode.SPREAD,
                                onClick = { viewModel.setMode(ReaderMode.SPREAD) }
                            )
                            ModeButton(
                                icon = "↕",
                                label = "Лента",
                                isSelected = state.mode == ReaderMode.SCROLL,
                                onClick = { viewModel.setMode(ReaderMode.SCROLL) }
                            )
                            ModeButton(
                                icon = "▦",
                                label = "Пан.",
                                isSelected = state.mode == ReaderMode.PANEL,
                                onClick = { viewModel.setMode(ReaderMode.PANEL) }
                            )
                            ModeButton(
                                icon = "◉",
                                label = "Бабл",
                                isSelected = state.mode == ReaderMode.BUBBLE,
                                onClick = { viewModel.setMode(ReaderMode.BUBBLE) }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Zoom controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { /* zoom out */ },
                                enabled = false
                            ) {
                                Text(
                                    text = "−",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ReadleTextPrimary
                                )
                            }
                            Text(
                                text = "100%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ReadleTextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            IconButton(
                                onClick = { /* zoom in */ },
                                enabled = false
                            ) {
                                Text(
                                    text = "+",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ReadleTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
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
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) ReadlePrimary.copy(alpha = 0.2f) else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) ReadlePrimary else ReadleTextSecondary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) ReadlePrimary else ReadleTextSecondary,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}
