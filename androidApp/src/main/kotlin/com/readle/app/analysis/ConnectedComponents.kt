package com.readle.app.analysis

import android.graphics.Bitmap

/**
 * Represents a connected component (group of dark pixels).
 */
data class Component(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val area: Int,
) {
    val isValid: Boolean
        get() = area >= 3
}

/**
 * 8-neighborhood connected components detection using flood-fill.
 * Used to find dark glyphs (text characters) in comic pages.
 */
class ConnectedComponents {

    /**
     * Detects connected components in the image data.
     *
     * @param imageData ARGB pixels from Bitmap
     * @param width Image width
     * @param height Image height
     * @param threshold Pixel is considered "dark" if luminance <= threshold
     * @return List of detected components
     */
    fun detect(
        imageData: IntArray,
        width: Int,
        height: Int,
        threshold: Int = 128,
    ): List<Component> {
        val visited = BooleanArray(width * height)
        val components = mutableListOf<Component>()

        for (y in 0 until height) {
            for (x in 0 until width) {
                val idx = y * width + x
                if (visited[idx]) continue
                if (isDark(imageData[idx], threshold)) {
                    val component = floodFill(imageData, width, height, x, y, visited, threshold)
                    if (component.isValid) {
                        components.add(component)
                    }
                }
            }
        }
        return components
    }

    /**
     * Detects light (paper) components — used for finding speech balloon regions.
     */
    fun detectLight(
        imageData: IntArray,
        width: Int,
        height: Int,
        threshold: Int = 200,
    ): List<Component> {
        val visited = BooleanArray(width * height)
        val components = mutableListOf<Component>()

        for (y in 0 until height) {
            for (x in 0 until width) {
                val idx = y * width + x
                if (visited[idx]) continue
                if (isLight(imageData[idx], threshold)) {
                    val component = floodFillLight(imageData, width, height, x, y, visited, threshold)
                    if (component.isValid && component.area > 100) {
                        components.add(component)
                    }
                }
            }
        }
        return components
    }

    private fun floodFill(
        imageData: IntArray,
        width: Int,
        height: Int,
        startX: Int,
        startY: Int,
        visited: BooleanArray,
        threshold: Int,
    ): Component {
        val queue = ArrayDeque<Pair<Int, Int>>(64)
        queue.add(startX to startY)
        visited[startY * width + startX] = true

        var minX = startX
        var maxX = startX
        var minY = startY
        var maxY = startY
        var area = 0

        while (queue.isNotEmpty()) {
            val (x, y) = queue.removeFirst()
            area++

            minX = minOf(minX, x)
            maxX = maxOf(maxX, x)
            minY = minOf(minY, y)
            maxY = maxOf(maxY, y)

            // 8-neighborhood
            for (dy in -1..1) {
                for (dx in -1..1) {
                    if (dx == 0 && dy == 0) continue
                    val nx = x + dx
                    val ny = y + dy
                    if (nx in 0 until width && ny in 0 until height) {
                        val nIdx = ny * width + nx
                        if (!visited[nIdx] && isDark(imageData[nIdx], threshold)) {
                            visited[nIdx] = true
                            queue.add(nx to ny)
                        }
                    }
                }
            }
        }

        return Component(minX, minY, maxX - minX + 1, maxY - minY + 1, area)
    }

    private fun floodFillLight(
        imageData: IntArray,
        width: Int,
        height: Int,
        startX: Int,
        startY: Int,
        visited: BooleanArray,
        threshold: Int,
    ): Component {
        val queue = ArrayDeque<Pair<Int, Int>>(64)
        queue.add(startX to startY)
        visited[startY * width + startX] = true

        var minX = startX
        var maxX = startX
        var minY = startY
        var maxY = startY
        var area = 0

        while (queue.isNotEmpty()) {
            val (x, y) = queue.removeFirst()
            area++

            minX = minOf(minX, x)
            maxX = maxOf(maxX, x)
            minY = minOf(minY, y)
            maxY = maxOf(maxY, y)

            for (dy in -1..1) {
                for (dx in -1..1) {
                    if (dx == 0 && dy == 0) continue
                    val nx = x + dx
                    val ny = y + dy
                    if (nx in 0 until width && ny in 0 until height) {
                        val nIdx = ny * width + nx
                        if (!visited[nIdx] && isLight(imageData[nIdx], threshold)) {
                            visited[nIdx] = true
                            queue.add(nx to ny)
                        }
                    }
                }
            }
        }

        return Component(minX, minY, maxX - minX + 1, maxY - minY + 1, area)
    }

    private fun isDark(pixel: Int, threshold: Int): Boolean {
        val r = pixel ushr 16 and 0xFF
        val g = pixel ushr 8 and 0xFF
        val b = pixel and 0xFF
        val luminance = (r * 77 + g * 150 + b * 29) ushr 8
        return luminance <= threshold
    }

    private fun isLight(pixel: Int, threshold: Int): Boolean {
        val r = pixel ushr 16 and 0xFF
        val g = pixel ushr 8 and 0xFF
        val b = pixel and 0xFF
        val luminance = (r * 77 + g * 150 + b * 29) ushr 8
        return luminance >= threshold
    }
}
