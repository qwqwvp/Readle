package com.readle.app.domain.model

/**
 * Represents a panel (frame) within a comic page.
 * Coordinates are normalized 0-1 relative to the page.
 */
data class Panel(
    val index: Int,
    val x: Float,       // 0-1 normalized
    val y: Float,
    val width: Float,
    val height: Float,
)
