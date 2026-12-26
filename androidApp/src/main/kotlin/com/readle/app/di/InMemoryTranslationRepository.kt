package com.readle.app.di

import com.readle.app.domain.model.Bubble
import com.readle.app.domain.model.Translation
import com.readle.app.domain.repository.TranslationRepository

/**
 * In-memory implementation of TranslationRepository for MVP.
 * Real translation service integration is a TODO.
 */
class InMemoryTranslationRepository : TranslationRepository {

    private val _cache = mutableMapOf<String, Translation>()

    override suspend fun getCachedBubbleTranslation(bubbleKey: String): Translation? {
        return _cache[bubbleKey]
    }

    override suspend fun cacheBubbleTranslation(bubbleKey: String, translation: Translation) {
        _cache[bubbleKey] = translation
    }

    override suspend fun translateBubble(
        imageBytes: ByteArray,
        context: Map<String, String>,
        bubbleKey: String,
    ): Translation {
        // TODO: Integrate Yandex/Gemini translation service
        return Translation(
            sourceText = "[bubble $bubbleKey]",
            targetLanguage = "ru",
            translatedText = "[Перевод (TODO: API)]",
            createdAt = System.currentTimeMillis(),
        )
    }

    override suspend fun bulkTranslate(
        bubbles: List<Bubble>,
        bookId: String,
        pageIndex: Int,
    ): List<Bubble> {
        return bubbles
    }
}
