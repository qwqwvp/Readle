package com.readle.app.domain.model

/**
 * Represents a translation entry for caching.
 */
data class Translation(
    val sourceText: String,
    val targetLanguage: String,
    val translatedText: String,
    val createdAt: Long,
)
