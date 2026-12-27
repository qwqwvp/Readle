package com.readle.app.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.readle.app.domain.model.ArchiveFormat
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
    format: ArchiveFormat,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (format == ArchiveFormat.PDF) Color.White else ReadleSurface

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        if (mode in listOf(ReaderMode.SINGLE, ReaderMode.SPREAD, ReaderMode.ZOOM, ReaderMode.BUBBLE)) {
            // Zoomable page layout with pinch-to-zoom
            ZoomablePageLayout(
                currentPageBytes = currentPageBytes,
                nextPageBytes = nextPageBytes,
                mode = mode,
                rtl = rtl,
                panels = panels,
                bubbles = bubbles,
                currentBubbleIndex = currentBubbleIndex,
                currentPanelIndex = currentPanelIndex,
                zoom = zoom,
                panOffset = panOffset,
                onZoomPanChange = onZoomPanChange,
                bgColor = bgColor,
                onBubbleTap = onBubbleTap,
            )
        } else {
            when (mode) {
                ReaderMode.SCROLL -> ScrollPageLayout(
                    imageBytes1 = currentPageBytes,
                    imageBytes2 = nextPageBytes,
                    bgColor = bgColor,
                )
                ReaderMode.PANEL -> PanelModeLayout(
                    imageBytes = currentPageBytes,
                    panels = panels,
                    currentPanelIndex = currentPanelIndex,
                    zoom = zoom,
                    panOffset = panOffset,
                    bgColor = bgColor,
                )
                else -> SinglePageLayout(currentPageBytes, zoom, panOffset, bgColor)
            }
        }
    }
}

/**
 * Zoomable page layout with pinch-to-zoom support.
 * Based on ComicFlip approach: detectTransformGestures for zoom,
 * offset modifier for pan when zoomed in.
 */
@Composable
private fun ZoomablePageLayout(
    currentPageBytes: ByteArray?,
    nextPageBytes: ByteArray?,
    mode: ReaderMode,
    rtl: Boolean,
    panels: List<Panel>,
    bubbles: List<Bubble>,
    currentBubbleIndex: Int,
    currentPanelIndex: Int,
    zoom: Float,
    panOffset: Offset,
    onZoomPanChange: (newZoom: Float, newPan: Offset) -> Unit,
    bgColor: Color,
    onBubbleTap: (Bubble) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                // Pinch-to-zoom: detectTransformGestures
                // Only process when zoomChange is significant (not a drag)
                var gestureStartZoom by mutableFloatStateOf(zoom)
                var isPinching by mutableStateOf(false)

                detectTransformGestures { center, panChange, zoomChange, rotationChange ->
                    // If zoomChange is close to 1.0, this is a drag, not a pinch
                    // Ignore drags — they should be handled by tap navigation
                    if (kotlin.math.abs(zoomChange - 1f) < 0.02f) {
                        isPinching = false
                        return@detectTransformGestures
                    }

                    if (!isPinching) {
                        gestureStartZoom = zoom
                        isPinching = true
                    }

                    // Apply zoom
                    val newZoom = (gestureStartZoom * zoomChange).coerceIn(1f, 5f)
                    onZoomPanChange(newZoom, panOffset)
                }
            }
    ) {
        when (mode) {
            ReaderMode.SINGLE, ReaderMode.ZOOM ->
                ImageWithPanZoom(currentPageBytes, zoom, panOffset, ContentScale.Fit)
            ReaderMode.SPREAD ->
                SpreadPageLayout(currentPageBytes, nextPageBytes, zoom, panOffset, rtl, bgColor)
            ReaderMode.BUBBLE ->
                BubbleModeLayout(currentPageBytes, bubbles, currentBubbleIndex, zoom, panOffset, bgColor, onBubbleTap)
            ReaderMode.PANEL ->
                PanelModeLayout(currentPageBytes, panels, currentPanelIndex, zoom, panOffset, bgColor)
            else ->
                ImageWithPanZoom(currentPageBytes, zoom, panOffset, ContentScale.Fit)
        }
    }
}

/**
 * Image with zoom via graphicsLayer and pan via offset modifier.
 * When zoom > 1f, the image is scaled up and offset allows panning.
 */
@Composable
private fun ImageWithPanZoom(
    imageBytes: ByteArray?,
    zoom: Float,
    panOffset: Offset,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = zoom
                scaleY = zoom
                translationX = panOffset.x
                translationY = panOffset.y
            },
        contentAlignment = Alignment.Center
    ) {
        imageBytes?.let { bytes ->
            AsyncImage(
                model = bytes,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        // When zoomed in, offset allows panning
                        if (zoom > 1f) {
                            IntOffset(panOffset.x.toInt(), panOffset.y.toInt())
                        } else {
                            IntOffset(0, 0)
                        }
                    }
            )
        }
    }
}

@Composable
private fun SinglePageLayout(imageBytes: ByteArray?, zoom: Float, panOffset: Offset, bgColor: Color) {
    ImageWithPanZoom(imageBytes, zoom, panOffset, ContentScale.Fit)
}

@Composable
private fun SpreadPageLayout(imageBytes1: ByteArray?, imageBytes2: ByteArray?, zoom: Float, panOffset: Offset, rtl: Boolean, bgColor: Color) {
    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.Top
        ) {
            val (first, second) = if (rtl) imageBytes2 to imageBytes1 else imageBytes1 to imageBytes2
            Box(modifier = Modifier.weight(1f).background(bgColor)) {
                ImageWithPanZoom(first, zoom, panOffset, ContentScale.Fit)
            }
            Box(modifier = Modifier.weight(1f).background(bgColor)) {
                ImageWithPanZoom(second, zoom, panOffset, ContentScale.Fit)
            }
        }
    }
}

/**
 * Scroll mode: vertical list of pages, simple scroll without pinch-to-zoom.
 * Based on ComicFlip's cfVerticalDialog approach.
 */
@Composable
private fun ScrollPageLayout(
    imageBytes1: ByteArray?,
    imageBytes2: ByteArray?,
    bgColor: Color,
) {
    val scrollState = rememberScrollState()
    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            imageBytes1?.let { bytes ->
                ScrollPageItem(bytes, bgColor)
            }
            imageBytes2?.let { bytes ->
                ScrollPageItem(bytes, bgColor)
            }
        }
    }
}

@Composable
private fun ScrollPageItem(
    bytes: ByteArray,
    bgColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = bytes,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PanelModeLayout(
    imageBytes: ByteArray?,
    panels: List<Panel>,
    currentPanelIndex: Int,
    zoom: Float,
    panOffset: Offset,
    bgColor: Color,
) {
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
    bgColor: Color,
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
private fun ZoomPageLayout(imageBytes: ByteArray?, zoom: Float, panOffset: Offset, bgColor: Color) {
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
