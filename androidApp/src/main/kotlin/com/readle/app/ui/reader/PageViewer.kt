package com.readle.app.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.readle.app.domain.model.Bubble
import com.readle.app.domain.model.Panel
import com.readle.app.domain.model.ReaderMode
import com.readle.app.ui.theme.ReadlePrimary
import com.readle.app.ui.theme.ReadlePrimaryLight
import com.readle.app.ui.theme.ReadleSurface
import com.readle.app.ui.theme.ReadleTextPrimary
import com.readle.app.ui.theme.ReadleTextSecondary
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun PageViewer(
    currentPageBytes: ByteArray?,
    nextPageBytes: ByteArray?,
    mode: ReaderMode,
    rtl: Boolean,
    panels: List<Panel>,
    bubbles: List<Bubble>,
    currentBubbleIndex: Int,
    currentPanelIndex: Int,
    onNavigate: (Int) -> Unit,
    onBubbleTap: (Bubble) -> Unit,
    onPanelTap: (Panel) -> Unit,
    onBubbleIndexChange: (Int) -> Unit,
    onPanelIndexChange: (Int) -> Unit,
    zoom: Float,
    panOffset: Offset,
    onZoomPanChange: (newZoom: Float, newPan: Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showOverlay by remember { mutableStateOf(true) }
    // Track initial zoom per gesture — created in @Composable context
    val initialZoomState = remember(mode) { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Content layer — handles pinch-to-zoom + pan
        // KEY: use `mode` only, NOT `zoom` — zoom changes should NOT restart gesture detection
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(mode) {
                    if (mode in listOf(ReaderMode.SINGLE, ReaderMode.SPREAD, ReaderMode.ZOOM, ReaderMode.BUBBLE)) {
                        detectTransformGestures { _, panChange, zoomChange, _ ->
                            // Capture zoom at gesture start (access via .floatValue)
                            initialZoomState.floatValue = zoom
                            // zoomChange is the accumulated zoom ratio since gesture start
                            val newZoom = (initialZoomState.floatValue * zoomChange).coerceIn(1f, 5f)
                            val newPan = Offset(
                                panOffset.x + panChange.x,
                                panOffset.y + panChange.y
                            )
                            onZoomPanChange(newZoom, newPan)
                        }
                    }
                }
        ) {
            when (mode) {
                ReaderMode.SINGLE -> SinglePageLayout(currentPageBytes, zoom, panOffset)
                ReaderMode.SPREAD -> SpreadPageLayout(currentPageBytes, nextPageBytes, zoom, panOffset, rtl)
                ReaderMode.SCROLL -> ScrollPageLayout(currentPageBytes, nextPageBytes, zoom, panOffset)
                ReaderMode.PANEL -> PanelModeLayout(currentPageBytes, panels, currentPanelIndex, zoom, panOffset)
                ReaderMode.BUBBLE -> BubbleModeLayout(currentPageBytes, bubbles, currentBubbleIndex, zoom, panOffset, onBubbleTap)
                ReaderMode.ZOOM -> ZoomPageLayout(currentPageBytes, zoom, panOffset)
            }
        }
    }

    // Tap navigation layer — only works when not zoomed
    if (zoom <= 1f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { offset ->
                            if (offset.x < size.width / 2) {
                                onNavigate(-1)
                            } else {
                                onNavigate(1)
                            }
                        },
                        onDoubleTap = {
                            showOverlay = !showOverlay
                        }
                    )
                }
                .clickable {
                    if (!showOverlay) showOverlay = true
                }
        )
    }

    // Overlay for panel/bubble modes
    if (showOverlay && (mode == ReaderMode.PANEL || mode == ReaderMode.BUBBLE)) {
        Overlay(
            panels = panels,
            bubbles = bubbles,
            currentPanelIndex = currentPanelIndex,
            currentBubbleIndex = currentBubbleIndex,
            mode = mode,
            onPrevious = {
                if (mode == ReaderMode.PANEL && currentPanelIndex > 0) {
                    onPanelIndexChange(currentPanelIndex - 1)
                } else if (mode == ReaderMode.BUBBLE && currentBubbleIndex > 0) {
                    onBubbleIndexChange(currentBubbleIndex - 1)
                }
            },
            onNext = {
                if (mode == ReaderMode.PANEL && currentPanelIndex < panels.size - 1) {
                    onPanelIndexChange(currentPanelIndex + 1)
                } else if (mode == ReaderMode.BUBBLE && currentBubbleIndex < bubbles.size - 1) {
                    onBubbleIndexChange(currentBubbleIndex + 1)
                }
            },
        )
    }
}

@Composable
private fun ImageWithPanZoom(
    imageBytes: ByteArray?,
    zoom: Float,
    panOffset: Offset,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        imageBytes?.let { bytes ->
            AsyncImage(
                model = bytes,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = panOffset.x
                        translationY = panOffset.y
                    }
            )
        }
    }
}

@Composable
private fun SinglePageLayout(imageBytes: ByteArray?, zoom: Float, panOffset: Offset) {
    ImageWithPanZoom(imageBytes, zoom, panOffset, ContentScale.Fit)
}

@Composable
private fun SpreadPageLayout(imageBytes1: ByteArray?, imageBytes2: ByteArray?, zoom: Float, panOffset: Offset, rtl: Boolean) {
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Top
        ) {
            val (first, second) = if (rtl) imageBytes2 to imageBytes1 else imageBytes1 to imageBytes2
            Box(modifier = Modifier.weight(1f).background(Color.White)) {
                ImageWithPanZoom(first, zoom, panOffset, ContentScale.Fit)
            }
            Box(modifier = Modifier.weight(1f).background(Color.White)) {
                ImageWithPanZoom(second, zoom, panOffset, ContentScale.Fit)
            }
        }
    }
}

@Composable
private fun ScrollPageLayout(imageBytes1: ByteArray?, imageBytes2: ByteArray?, zoom: Float, panOffset: Offset) {
    val scrollState = rememberScrollState()
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            imageBytes1?.let { bytes ->
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Color.White)) {
                    ImageWithPanZoom(bytes, zoom, panOffset, ContentScale.FillWidth)
                }
            }
            imageBytes2?.let { bytes ->
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Color.White)) {
                    ImageWithPanZoom(bytes, zoom, panOffset, ContentScale.FillWidth)
                }
            }
        }
    }
}

@Composable
private fun PanelModeLayout(imageBytes: ByteArray?, panels: List<Panel>, currentPanelIndex: Int, zoom: Float, panOffset: Offset) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ImageWithPanZoom(imageBytes, zoom, panOffset, ContentScale.Fit)
        if (currentPanelIndex in panels.indices) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val panel = panels[currentPanelIndex]
                val panelRect = Rect(
                    left = panel.x * size.width,
                    top = panel.y * size.height,
                    right = (panel.x + panel.width) * size.width,
                    bottom = (panel.y + panel.height) * size.height
                )
                drawRect(color = Color.Black.copy(alpha = 0.75f), size = size)
                drawRect(
                    color = ReadlePrimary.copy(alpha = 0.9f),
                    size = panelRect.size,
                    style = Stroke(width = 3f)
                )
            }
        }
    }
}

@Composable
private fun BubbleModeLayout(
    imageBytes: ByteArray?,
    bubbles: List<Bubble>,
    currentBubbleIndex: Int,
    zoom: Float,
    panOffset: Offset,
    onBubbleTap: (Bubble) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ImageWithPanZoom(imageBytes, zoom, panOffset, ContentScale.Fit)
        Canvas(modifier = Modifier.fillMaxSize()) {
            bubbles.forEachIndexed { index, bubble ->
                val bubbleRect = Rect(
                    left = bubble.x * size.width,
                    top = bubble.y * size.height,
                    right = (bubble.x + bubble.width) * size.width,
                    bottom = (bubble.y + bubble.height) * size.height
                )
                val isSelected = index == currentBubbleIndex
                val alpha = if (isSelected) 0.9f else 0.35f
                val strokeWidth = if (isSelected) 4f else 2f
                drawRect(
                    color = if (isSelected) ReadlePrimary.copy(alpha = alpha) else ReadlePrimaryLight.copy(alpha = alpha),
                    size = bubbleRect.size,
                    style = Stroke(width = strokeWidth)
                )
            }
        }
    }
}

@Composable
private fun ZoomPageLayout(imageBytes: ByteArray?, zoom: Float, panOffset: Offset) {
    ImageWithPanZoom(imageBytes, zoom, panOffset, ContentScale.Fit)
}

@Composable
private fun Overlay(
    panels: List<Panel>,
    bubbles: List<Bubble>,
    currentPanelIndex: Int,
    currentBubbleIndex: Int,
    mode: ReaderMode,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = ReadleSurface.copy(alpha = 0.95f)),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (mode == ReaderMode.PANEL)
                            "Панель ${currentPanelIndex + 1} / ${panels.size}"
                        else
                            "Бабл ${currentBubbleIndex + 1} / ${bubbles.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = ReadleTextPrimary
                    )
                    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onPrevious,
                            enabled = (mode == ReaderMode.PANEL && currentPanelIndex > 0) ||
                                      (mode == ReaderMode.BUBBLE && currentBubbleIndex > 0)
                        ) {
                            Text("‹", style = MaterialTheme.typography.titleLarge, color = ReadleTextPrimary)
                        }
                        IconButton(
                            onClick = onNext,
                            enabled = (mode == ReaderMode.PANEL && currentPanelIndex < panels.size - 1) ||
                                      (mode == ReaderMode.BUBBLE && currentBubbleIndex < bubbles.size - 1)
                        ) {
                            Text("›", style = MaterialTheme.typography.titleLarge, color = ReadleTextPrimary)
                        }
                    }
                }
            }
        }
    }
}
