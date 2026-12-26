package com.readle.app.util

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * File-based storage utility for persisting app data.
 * Uses JSON serialization for data storage.
 * Files are stored in context.filesDir (NOT cacheDir) to survive cache clearing.
 */
object FileStorage {

    private val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    private const val BOOKS_DIR = "data"
    private const val BOOKS_FILE = "books.json"
    private const val PROGRESS_FILE = "progress.json"
    private const val BOOKMARKS_FILE = "bookmarks.json"

    /**
     * Saves a list of ComicBooks to JSON file.
     */
    fun saveBooks(context: Context, books: List<com.readle.app.domain.model.ComicBook>) {
        val dir = File(context.filesDir, BOOKS_DIR)
        dir.mkdirs()
        val file = File(dir, BOOKS_FILE)
        val serializer = ListSerializer(com.readle.app.domain.model.ComicBook.serializer())
        file.writeText(json.encodeToString(serializer, books))
    }

    /**
     * Loads a list of ComicBooks from JSON file.
     */
    fun loadBooks(context: Context): List<com.readle.app.domain.model.ComicBook> {
        val file = File(File(context.filesDir, BOOKS_DIR), BOOKS_FILE)
        if (!file.exists()) return emptyList()
        return try {
            val text = file.readText()
            val serializer = ListSerializer(com.readle.app.domain.model.ComicBook.serializer())
            json.decodeFromString(serializer, text)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Saves a map of bookId -> ReadingProgress to JSON file.
     */
    fun saveProgress(context: Context, progress: Map<String, com.readle.app.domain.model.ReadingProgress>) {
        val dir = File(context.filesDir, BOOKS_DIR)
        dir.mkdirs()
        val file = File(dir, PROGRESS_FILE)
        val serializer = MapSerializer(
            String.serializer(),
            com.readle.app.domain.model.ReadingProgress.serializer()
        )
        file.writeText(json.encodeToString(serializer, progress))
    }

    /**
     * Loads a map of bookId -> ReadingProgress from JSON file.
     */
    fun loadProgress(context: Context): Map<String, com.readle.app.domain.model.ReadingProgress> {
        val file = File(File(context.filesDir, BOOKS_DIR), PROGRESS_FILE)
        if (!file.exists()) return emptyMap()
        return try {
            val text = file.readText()
            val serializer = MapSerializer(
                String.serializer(),
                com.readle.app.domain.model.ReadingProgress.serializer()
            )
            json.decodeFromString(serializer, text)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }

    /**
     * Saves a list of Bookmarks to JSON file.
     */
    fun saveBookmarks(context: Context, bookmarks: List<com.readle.app.domain.model.Bookmark>) {
        val dir = File(context.filesDir, BOOKS_DIR)
        dir.mkdirs()
        val file = File(dir, BOOKMARKS_FILE)
        val serializer = ListSerializer(com.readle.app.domain.model.Bookmark.serializer())
        file.writeText(json.encodeToString(serializer, bookmarks))
    }

    /**
     * Loads a list of Bookmarks from JSON file.
     */
    fun loadBookmarks(context: Context): List<com.readle.app.domain.model.Bookmark> {
        val file = File(File(context.filesDir, BOOKS_DIR), BOOKMARKS_FILE)
        if (!file.exists()) return emptyList()
        return try {
            val text = file.readText()
            val serializer = ListSerializer(com.readle.app.domain.model.Bookmark.serializer())
            json.decodeFromString(serializer, text)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
