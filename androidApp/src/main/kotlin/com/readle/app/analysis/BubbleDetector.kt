package com.readle.app.analysis

import android.graphics.Bitmap
import com.readle.app.domain.model.Bubble

/**
 * Detects speech bubbles in comic pages using pixel analysis.
 * Algorithm: dark glyphs → grouping → enclosing contours → normalized bubbles.
 */
class BubbleDetector {

    /**
     * Detects speech bubbles in a bitmap.
     *
     * @param image Source bitmap
     * @param mangaMode If true, sorting is RTL (right-to-left)
     * @return List of detected bubbles with normalized coordinates
     */
    fun detectBubbles(image: Bitmap, mangaMode: Boolean = false): List<Bubble> {
        val width = image.width
        val height = image.height
        if (width == 0 || height == 0) return emptyList()

        val pixels = IntArray(width * height)
        image.getPixels(pixels, 0, width, 0, 0, width, height)

        // 1. Detect dark glyphs (text characters)
        val cc = ConnectedComponents()
        val glyphs = cc.detect(pixels, width, height, threshold = 128)
            .filter { it.isValidGlyph(height) }

        if (glyphs.size < 3) return emptyList()

        // 2. Group glyphs into text lines (union-find by baseline)
        val lines = groupIntoLines(glyphs)

        if (lines.isEmpty()) return emptyList()

        // 3. Group lines into speech balloon groups
        val groups = groupLinesIntoBubbles(lines, width, height)

        // 4. Find enclosing contours for each group
        val bubbles = groups.mapIndexed { groupIndex, group ->
            val bubble = findEnclosingBubble(group, pixels, width, height)
            bubble?.let {
                it.copy(
                    panelIndex = 0,
                    bubbleIndex = groupIndex,
                )
            }
        }.filterNotNull()

        // 5. Sort by reading order
        return if (mangaMode) {
            bubbles.sortedByDescending { it.x }
        } else {
            bubbles.sortedBy { it.x }
        }
    }

    /**
     * Detects bubbles from pre-extracted page bytes.
     */
    fun detectBubbles(pageBytes: ByteArray, mangaMode: Boolean = false): List<Bubble> {
        val bitmap = pageBytesToBitmap(pageBytes) ?: return emptyList()
        return detectBubbles(bitmap, mangaMode)
    }

    private fun Component.isValidGlyph(height: Int): Boolean {
        val maxH = (height * 0.033).toInt().coerceAtLeast(3)
        return height >= 3 && height <= maxH &&
                width >= 2 &&
                area.toDouble() / (width * height) in 0.1..0.96
    }

    private fun groupIntoLines(glyphs: List<Component>): List<List<Component>> {
        // Union-Find: merge glyphs that are on the same baseline
        val parent = glyphs.indices.toList().toMutableList()
        fun find(x: Int): Int {
            var i = x
            while (parent[i] != i) {
                parent[i] = parent[parent[i]].also { parent[i] = it }
                i = parent[i]
            }
            return i
        }
        fun union(a: Int, b: Int) {
            val rootA = find(a)
            val rootB = find(b)
            if (rootA != rootB) parent[rootA] = rootB
        }

        for (i in glyphs.indices) {
            for (j in (i + 1) until glyphs.size) {
                val a = glyphs[i]
                val b = glyphs[j]
                val maxH = maxOf(a.height, b.height)

                // Check y-overlap > 40%
                val yOverlap = minOf(a.y + a.height, b.y + b.height) - maxOf(a.y, b.y)
                if (yOverlap < maxH * 0.4) continue

                // Check horizontal gap < maxH * 1.52
                val gap = (b.x - (a.x + a.width)).coerceAtLeast(0)
                if (gap < maxH * 1.52) {
                    union(i, j)
                }
            }
        }

        // Group by root
        val groups = mutableMapOf<Int, MutableList<Component>>()
        for (i in glyphs.indices) {
            val root = find(i)
            groups.computeIfAbsent(root) { mutableListOf() }.add(glyphs[i])
        }

        // Filter: minimum 3 glyphs per line
        return groups.values.filter { it.size >= 3 }
    }

    private fun groupLinesIntoBubbles(
        lines: List<List<Component>>,
        width: Int,
        height: Int,
    ): List<List<Component>> {
        if (lines.size <= 1) return lines

        val parent = lines.indices.toList().toMutableList()
        fun find(x: Int): Int {
            var i = x
            while (parent[i] != i) {
                parent[i] = parent[parent[i]].also { parent[i] = it }
                i = parent[i]
            }
            return i
        }
        fun union(a: Int, b: Int) {
            val rootA = find(a)
            val rootB = find(b)
            if (rootA != rootB) parent[rootA] = rootB
        }

        for (i in lines.indices) {
            for (j in (i + 1) until lines.size) {
                val lineA = lines[i]
                val lineB = lines[j]

                val minYa = lineA.minOf { it.y }
                val maxYa = lineA.maxOf { it.y + it.height }
                val minYb = lineB.minOf { it.y }
                val maxYb = lineB.maxOf { it.y + it.height }

                val maxH = maxOf(maxYa - minYa, maxYb - minYb)

                // Lines close vertically form a balloon group
                val verticalGap = (minYb - maxYa).coerceAtLeast(0)
                if (verticalGap < maxH * 1.5) {
                    union(i, j)
                }
            }
        }

        val groups = mutableMapOf<Int, MutableList<Component>>()
        for (i in lines.indices) {
            val root = find(i)
            groups.computeIfAbsent(root) { mutableListOf() }.addAll(lines[i])
        }

        return groups.values.toList()
    }

    private fun findEnclosingBubble(
        components: List<Component>,
        pixels: IntArray,
        width: Int,
        height: Int,
    ): Bubble? {
        if (components.isEmpty()) return null

        val minX = components.minOf { it.x }
        val minY = components.minOf { it.y }
        val maxX = components.maxOf { it.x + it.width }
        val maxY = components.maxOf { it.y + it.height }

        // Expand bounding box by 15% to include balloon outline
        val cx = (minX + maxX) / 2
        val cy = (minY + maxY) / 2
        val bw = (maxX - minX)
        val bh = (maxY - minY)

        val expandX = (bw * 0.15).toInt().coerceAtLeast(4)
        val expandY = (bh * 0.15).toInt().coerceAtLeast(4)

        val bubbleX = maxOf(0, minX - expandX)
        val bubbleY = maxOf(0, minY - expandY)
        val bubbleW = minOf(width - bubbleX, bw + expandX * 2)
        val bubbleH = minOf(height - bubbleY, bh + expandY * 2)

        if (bubbleW < 10 || bubbleH < 10) return null

        return Bubble(
            panelIndex = 0,
            bubbleIndex = 0,
            x = bubbleX.toFloat() / width,
            y = bubbleY.toFloat() / height,
            width = bubbleW.toFloat() / width,
            height = bubbleH.toFloat() / height,
            order = 0,
        )
    }

    private fun pageBytesToBitmap(pageBytes: ByteArray): Bitmap? {
        return android.graphics.BitmapFactory.decodeByteArray(pageBytes, 0, pageBytes.size)
    }
}
