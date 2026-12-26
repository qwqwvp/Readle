package com.readle.app.domain.model

/**
 * Represents a speech bubble within a panel.
 * Coordinates are normalized 0-1 relative to the page.
 */
data class Bubble(
    val panelIndex: Int,
    val bubbleIndex: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val order: Int = 0,
    val text: String? = null,
    val translation: String? = null,
    val manual: Boolean = false,
    val source: String = "auto",  // auto, manual, page-translate
)
