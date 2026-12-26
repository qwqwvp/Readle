package com.readle.app.domain.repository

import com.readle.app.domain.model.Bubble
import com.readle.app.domain.model.Translation

/**
 * Repository for translation operations with caching.
 */
interface TranslationRepository {
    suspend fun getCachedBubbleTranslation(bubbleKey: String): Translation?
    suspend fun cacheBubbleTranslation(bubbleKey: String, translation: Translation)
    suspend fun translateBubble(imageBytes: ByteArray, context: Map<String, String>, bubbleKey: String): Translation
    suspend fun bulkTranslate(bubbles: List<Bubble>, bookId: String, pageIndex: Int): List<Bubble>
}
