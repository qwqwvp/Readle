package com.readle.app.analysis

import android.graphics.Bitmap
import com.readle.app.domain.model.Panel

/**
 * Detects panels (frames) in comic pages.
 * Algorithm: gutter detection (light strips) + dark border detection + geometric fallback.
 */
class PanelDetector {

    /**
     * Detects panels in a bitmap.
     *
     * @param image Source bitmap
     * @return List of detected panels with normalized coordinates
     */
    fun detectPanels(image: Bitmap): List<Panel> {
        val width = image.width
        val height = image.height
        if (width == 0 || height == 0) return emptyList()

        val pixels = IntArray(width * height)
        image.getPixels(pixels, 0, width, 0, 0, width, height)

        // 1. Try gutter detection (light horizontal/vertical strips)
        val gutters = detectGutters(pixels, width, height)

        if (gutters.isNotEmpty()) {
            return splitByGutters(gutters, width, height)
        }

        // 2. Try dark border detection
        val borders = detectBorders(pixels, width, height)
        if (borders.isNotEmpty()) {
            return splitByBorders(borders, width, height)
        }

        // 3. Fallback: single full-page panel
        return listOf(
            Panel(
                index = 0,
                x = 0f,
                y = 0f,
                width = 1f,
                height = 1f,
            )
        )
    }

    /**
     * Detects panels from pre-extracted page bytes.
     */
    fun detectPanels(pageBytes: ByteArray): List<Panel> {
        val bitmap = pageBytesToBitmap(pageBytes) ?: return emptyList()
        return detectPanels(bitmap)
    }

    /**
     * Detects light horizontal and vertical gutters (panel separators).
     */
    private fun detectGutters(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): List<Gutter> {
        val horizontalGutters = mutableListOf<Gutter>()
        val verticalGutters = mutableListOf<Gutter>()

        val gutterThreshold = 190
        val minGutterWidth = 3
        val maxGutterHeight = 20

        // Scan for horizontal gutters (light horizontal strips)
        var y = 0
        while (y < height - minGutterWidth) {
            var stripStart = y
            var lightRows = 0

            while (y < height && lightRows < maxGutterHeight) {
                val isLightRow = isLightRow(pixels, width, y, gutterThreshold)
                if (isLightRow) {
                    if (lightRows == 0) stripStart = y
                    lightRows++
                } else {
                    if (lightRows >= minGutterWidth) {
                        horizontalGutters.add(
                            Gutter(
                                type = Gutter.Type.HORIZONTAL,
                                x1 = 0,
                                y1 = stripStart,
                                x2 = width,
                                y2 = y - 1,
                            )
                        )
                    }
                    lightRows = 0
                }
                y++
            }

            if (lightRows >= minGutterWidth) {
                horizontalGutters.add(
                    Gutter(
                        type = Gutter.Type.HORIZONTAL,
                        x1 = 0,
                        y1 = stripStart,
                        x2 = width,
                        y2 = y - 1,
                    )
                )
            }
            y++
        }

        // Scan for vertical gutters (light vertical strips)
        var x = 0
        while (x < width - minGutterWidth) {
            var stripStart = x
            var lightCols = 0

            while (x < width && lightCols < maxGutterHeight) {
                val isLightCol = isLightColumn(pixels, width, height, x, gutterThreshold)
                if (isLightCol) {
                    if (lightCols == 0) stripStart = x
                    lightCols++
                } else {
                    if (lightCols >= minGutterWidth) {
                        verticalGutters.add(
                            Gutter(
                                type = Gutter.Type.VERTICAL,
                                x1 = stripStart,
                                y1 = 0,
                                x2 = x - 1,
                                y2 = height,
                            )
                        )
                    }
                    lightCols = 0
                }
                x++
            }

            if (lightCols >= minGutterWidth) {
                verticalGutters.add(
                    Gutter(
                        type = Gutter.Type.VERTICAL,
                        x1 = stripStart,
                        y1 = 0,
                        x2 = x - 1,
                        y2 = height,
                    )
                )
            }
            x++
        }

        return horizontalGutters + verticalGutters
    }

    /**
     * Detects dark borders between panels.
     */
    private fun detectBorders(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): List<Gutter> {
        val borders = mutableListOf<Gutter>()
        val borderThreshold = 60
        val minBorderWidth = 2

        // Scan for dark horizontal lines
        for (y in 0 until height step 2) {
            var darkStart = -1
            var darkCount = 0

            for (x in 0 until width) {
                if (isDark(pixels[x * 0 + y * width], borderThreshold)) {
                    if (darkStart == -1) darkStart = x
                    darkCount++
                } else {
                    if (darkCount >= width / 4) {
                        borders.add(
                            Gutter(
                                type = Gutter.Type.HORIZONTAL,
                                x1 = darkStart,
                                y1 = y,
                                x2 = darkStart + darkCount,
                                y2 = y,
                            )
                        )
                    }
                    darkStart = -1
                    darkCount = 0
                }
            }
        }

        return borders
    }

    private fun isLightRow(pixels: IntArray, width: Int, y: Int, threshold: Int): Boolean {
        var lightCount = 0
        for (x in 0 until width step 4) {
            val pixel = pixels[y * width + x]
            val r = pixel ushr 16 and 0xFF
            val g = pixel ushr 8 and 0xFF
            val b = pixel and 0xFF
            val luminance = (r * 77 + g * 150 + b * 29) ushr 8
            if (luminance >= threshold) lightCount++
        }
        return lightCount > width * 0.7
    }

    private fun isLightColumn(pixels: IntArray, width: Int, height: Int, x: Int, threshold: Int): Boolean {
        var lightCount = 0
        for (y in 0 until height step 4) {
            val pixel = pixels[y * width + x]
            val r = pixel ushr 16 and 0xFF
            val g = pixel ushr 8 and 0xFF
            val b = pixel and 0xFF
            val luminance = (r * 77 + g * 150 + b * 29) ushr 8
            if (luminance >= threshold) lightCount++
        }
        return lightCount > height * 0.7
    }

    private fun isDark(pixel: Int, threshold: Int): Boolean {
        val r = pixel ushr 16 and 0xFF
        val g = pixel ushr 8 and 0xFF
        val b = pixel and 0xFF
        val luminance = (r * 77 + g * 150 + b * 29) ushr 8
        return luminance <= threshold
    }

    private fun splitByGutters(gutters: List<Gutter>, width: Int, height: Int): List<Panel> {
        val horizontalCuts = gutters.filter { it.type == Gutter.Type.HORIZONTAL }
            .map { (it.y1 + it.y2) / 2 }
            .sorted()
            .distinct()

        val verticalCuts = gutters.filter { it.type == Gutter.Type.VERTICAL }
            .map { (it.x1 + it.x2) / 2 }
            .sorted()
            .distinct()

        return createPanelsFromCuts(horizontalCuts, verticalCuts, width, height)
    }

    private fun splitByBorders(borders: List<Gutter>, width: Int, height: Int): List<Panel> {
        // Similar to gutter splitting but with different thresholds
        val horizontalCuts = borders.filter { it.type == Gutter.Type.HORIZONTAL }
            .map { (it.y1 + it.y2) / 2 }
            .sorted()
            .distinct()

        return createPanelsFromCuts(horizontalCuts, emptyList(), width, height)
    }

    private fun createPanelsFromCuts(
        horizontalCuts: List<Int>,
        verticalCuts: List<Int>,
        width: Int,
        height: Int,
    ): List<Panel> {
        val panels = mutableListOf<Panel>()
        val cuts = listOf(0) + horizontalCuts + listOf(height)

        for (i in cuts.indices) {
            if (i + 1 >= cuts.size) break
            val y1 = cuts[i]
            val y2 = cuts[i + 1]
            val panelHeight = y2 - y1

            if (panelHeight < 20) continue

            val panelY = y1.toFloat() / height
            val panelH = panelHeight.toFloat() / height

            val vCuts = listOf(0) + verticalCuts + listOf(width)
            for (j in vCuts.indices) {
                if (j + 1 >= vCuts.size) break
                val x1 = vCuts[j]
                val x2 = vCuts[j + 1]
                val panelWidth = x2 - x1

                if (panelWidth < 20) continue

                panels.add(
                    Panel(
                        index = panels.size,
                        x = x1.toFloat() / width,
                        y = panelY,
                        width = panelWidth.toFloat() / width,
                        height = panelH,
                    )
                )
            }
        }

        return panels
    }

    private fun pageBytesToBitmap(pageBytes: ByteArray): Bitmap? {
        return android.graphics.BitmapFactory.decodeByteArray(pageBytes, 0, pageBytes.size)
    }

    private data class Gutter(
        val type: Type,
        val x1: Int,
        val y1: Int,
        val x2: Int,
        val y2: Int,
    ) {
        enum class Type { HORIZONTAL, VERTICAL }
    }
}
