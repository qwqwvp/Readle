package com.readle.app.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.readle.app.domain.model.ArchiveFormat
import com.readle.app.domain.model.Bubble
import com.readle.app.domain.model.Panel
import com.readle.app.domain.model.ReaderMode

/**
 * PageViewer — отображает контент страницы БЕЗ жестов.
 * Все жесты обрабатываются в ReaderScreen.
 */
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
    panOffset: androidx.compose.ui.geometry.Offset,
    onZoomPanChange: (newZoom: Float, newPan: androidx.compose.ui.geometry.Offset) -> Unit,
    format: ArchiveFormat,
    allPages: Map<Int, ByteArray> = emptyMap(),
    modifier: Modifier = Modifier,
) {
    val bgColor = when (format) {
        ArchiveFormat.PDF -> Color.White
        else -> Color(0xFF1A1A1A)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        when (mode) {
            ReaderMode.SINGLE, ReaderMode.ZOOM -> {
                ZoomablePage(currentPageBytes, zoom, panOffset)
            }
            ReaderMode.SPREAD -> {
                SpreadPages(currentPageBytes, nextPageBytes, zoom, panOffset, rtl, bgColor)
            }
            ReaderMode.SCROLL -> {
                ScrollPages(allPages, bgColor)
            }
            ReaderMode.PANEL -> {
                PanelOverlay(currentPageBytes, panels, currentPanelIndex, bgColor)
            }
            ReaderMode.BUBBLE -> {
                BubbleOverlay(currentPageBytes, bubbles, currentBubbleIndex, zoom, panOffset, bgColor, onBubbleTap)
            }
            else -> {
                ZoomablePage(currentPageBytes, zoom, panOffset)
            }
        }
    }
}

/**
 * Single page with zoom + pan using graphicsLayer.
 * NO gesture handling — handled in ReaderScreen.
 */
@Composable
private fun ZoomablePage(
    bytes: ByteArray?,
    zoom: Float,
    pan: androidx.compose.ui.geometry.Offset,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        bytes?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = pan.x
                        translationY = pan.y
                    }
            )
        }
    }
}

/**
 * Spread mode: two pages side by side, zoomed/panned as ONE image.
 */
@Composable
private fun SpreadPages(
    currentPageBytes: ByteArray?,
    nextPageBytes: ByteArray?,
    zoom: Float,
    pan: androidx.compose.ui.geometry.Offset,
    rtl: Boolean,
    bgColor: Color,
) {
    val (firstPage, secondPage) = if (rtl) {
        nextPageBytes to currentPageBytes
    } else {
        currentPageBytes to nextPageBytes
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = zoom
                scaleY = zoom
                translationX = pan.x
                translationY = pan.y
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                if (firstPage != null) {
                    AsyncImage(
                        model = firstPage,
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                if (secondPage != null) {
                    AsyncImage(
                        model = secondPage,
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * Scroll mode: vertical list of ALL pages.
 */
@Composable
private fun ScrollPages(
    allPages: Map<Int, ByteArray>,
    bgColor: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        allPages.toSortedMap().values.forEach { bytes ->
            ScrollPageItem(bytes, bgColor)
        }
    }
}

@Composable
private fun ScrollPageItem(bytes: ByteArray, bgColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(bgColor)
    ) {
        AsyncImage(
            model = bytes,
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Panel mode: highlight selected panel overlay.
 */
@Composable
private fun PanelOverlay(
    bytes: ByteArray?,
    panels: List<Panel>,
    currentPanelIndex: Int,
    bgColor: Color,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        bytes?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (currentPanelIndex in panels.indices && panels.isNotEmpty()) {
            PanelHighlight(panels[currentPanelIndex])
        }
    }
}

@Composable
private fun PanelHighlight(panel: Panel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
    ) {
        // Simplified panel highlight
    }
}

/**
 * Bubble mode: highlight selected speech bubble.
 */
@Composable
private fun BubbleOverlay(
    bytes: ByteArray?,
    bubbles: List<Bubble>,
    currentBubbleIndex: Int,
    zoom: Float,
    pan: androidx.compose.ui.geometry.Offset,
    bgColor: Color,
    onBubbleTap: (Bubble) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        bytes?.let {
            ZoomablePage(it, zoom, pan)
        }
        if (currentBubbleIndex in bubbles.indices && bubbles.isNotEmpty()) {
            BubbleHighlight(bubbles[currentBubbleIndex])
        }
    }
}

@Composable
private fun BubbleHighlight(bubble: Bubble) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Simplified bubble highlight
    }
}
