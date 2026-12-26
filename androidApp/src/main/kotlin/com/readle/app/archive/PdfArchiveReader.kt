package com.readle.app.archive

import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.File

/**
 * Reader for PDF comic files using Android's PdfRenderer API (API 21+).
 * Min SDK is 29, so PdfRenderer is always available.
 */
class PdfArchiveReader {

    /**
     * Returns the total number of pages in the PDF.
     */
    fun getPageCount(filePath: String): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return 0
        return try {
            val file = File(filePath)
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(pfd)
            val pageCount = pdfRenderer.pageCount
            pdfRenderer.close()
            pfd.close()
            pageCount
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }

    /**
     * Extracts a page from the PDF as PNG bytes.
     */
    fun getPageBytes(filePath: String, pageIndex: Int): ByteArray? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return null
        return try {
            val file = File(filePath)
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(pfd)

            if (pageIndex < 0 || pageIndex >= pdfRenderer.pageCount) {
                pdfRenderer.close()
                pfd.close()
                return null
            }

            val page = pdfRenderer.openPage(pageIndex)
            val bitmap = android.graphics.Bitmap.createBitmap(
                page.width, page.height,
                android.graphics.Bitmap.Config.ARGB_8888
            )
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            val byteArray = java.io.ByteArrayOutputStream().use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
                out.toByteArray()
            }

            page.close()
            pdfRenderer.close()
            pfd.close()
            byteArray
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Lists page indices (0-based) as strings for natural ordering.
     */
    fun listPages(filePath: String): List<String> {
        val count = getPageCount(filePath)
        return (0 until count).map { it.toString() }
    }

    /**
     * Returns the cover page (first page) bytes.
     */
    fun getCoverPageBytes(filePath: String): ByteArray? {
        return getPageBytes(filePath, 0)
    }
}
