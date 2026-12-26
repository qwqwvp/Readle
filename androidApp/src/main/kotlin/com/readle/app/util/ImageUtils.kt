package com.readle.app.util

import android.graphics.Bitmap
import java.security.MessageDigest

/**
 * Utility functions for image processing.
 */
object ImageUtils {

    /**
     * Converts ByteArray to Bitmap.
     */
    fun bytesToBitmap(bytes: ByteArray): Bitmap? {
        return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    /**
     * Converts Bitmap to ByteArray (JPEG format).
     */
    fun bitmapToBytes(bitmap: Bitmap, quality: Int = 90): ByteArray {
        val stream = java.io.ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.toByteArray()
    }

    /**
     * Crops a region from a bitmap based on normalized bubble coordinates.
     */
    fun cropBubble(
        image: Bitmap,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
    ): ByteArray {
        val bitmap = image
        val left = (x * bitmap.width).toInt().coerceIn(0, bitmap.width - 1)
        val top = (y * bitmap.height).toInt().coerceIn(0, bitmap.height - 1)
        val cropWidth = (width * bitmap.width).toInt().coerceAtMost(bitmap.width - left)
        val cropHeight = (height * bitmap.height).toInt().coerceAtMost(bitmap.height - top)

        if (cropWidth <= 0 || cropHeight <= 0) return ByteArray(0)

        val cropped = Bitmap.createBitmap(bitmap, left, top, cropWidth, cropHeight)
        return bitmapToBytes(cropped, quality = 85)
    }

    /**
     * Computes SHA-256 hash of ByteArray.
     */
    fun computeHash(data: ByteArray): String {
        val hash = MessageDigest.getInstance("SHA-256").digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }

    /**
     * Scales bitmap to max dimension while maintaining aspect ratio.
     */
    fun scaleToFit(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap

        val scale = maxDim.toFloat() / maxOf(w, h)
        return Bitmap.createScaledBitmap(bitmap, (w * scale).toInt(), (h * scale).toInt(), true)
    }

    /**
     * Converts ByteArray to scaled Bitmap for display.
     */
    fun bytesToScaledBitmap(bytes: ByteArray, maxDim: Int): Bitmap? {
        val options = android.graphics.BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

        val (origW, origH) = options.outWidth to options.outHeight
        val scale = maxOf(origW, origH) / maxDim.toFloat()
        options.inSampleSize = maxOf(1, scale.toInt())
        options.inJustDecodeBounds = false

        return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }
}
