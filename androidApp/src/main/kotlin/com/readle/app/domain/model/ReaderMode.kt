package com.readle.app.domain.model

import kotlinx.serialization.Serializable

/**
 * Reading mode for the comic viewer.
 */
enum class ReaderMode {
    SINGLE,    // Single page view
    SPREAD,    // Spread (two pages) view
    SCROLL,    // Vertical scroll (webtoon)
    PANEL,     // Panel-by-panel navigation
    BUBBLE,    // Bubble-by-bubble navigation
    ZOOM;      // Zoom mode

    val displayName: String
        get() = when (this) {
            SINGLE -> "Страница"
            SPREAD -> "Разворот"
            SCROLL -> "Лента"
            PANEL -> "Панели"
            BUBBLE -> "Баблы"
            ZOOM -> "Зум"
        }
}
