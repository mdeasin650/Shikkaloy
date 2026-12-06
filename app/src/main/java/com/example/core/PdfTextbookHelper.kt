package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedPdfInfo(
    val displayName: String,
    val localPath: String,
    val pageCount: Int,
)

object PdfTextbookHelper {

    suspend fun importPdfToAppStorage(context: Context, uri: Uri): ImportedPdfInfo? =
        withContext(Dispatchers.IO) {
            runCatching {
                val displayName = resolveDisplayName(context, uri) ?: "textbook_${System.currentTimeMillis()}.pdf"
                val destDir = File(context.filesDir, "textbooks").apply { mkdirs() }
                val safeFile = File(destDir, "${System.currentTimeMillis()}_${displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(safeFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                val pageCount = countPdfPages(safeFile)
                ImportedPdfInfo(
                    displayName = displayName.removeSuffix(".pdf"),
                    localPath = safeFile.absolutePath,
                    pageCount = pageCount,
                )
            }.getOrNull()
        }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment
    }

    fun countPdfPages(file: File): Int {
        if (!file.exists()) return 0
        return runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        }.getOrDefault(0)
    }

    suspend fun renderPageBitmap(filePath: String, pageIndex: Int, maxWidth: Int = 900): Bitmap? =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) return@withContext null
            runCatching {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        if (pageIndex !in 0 until renderer.pageCount) return@withContext null
                        renderer.openPage(pageIndex).use { page ->
                            val scale = maxWidth.toFloat() / page.width.coerceAtLeast(1)
                            val w = (page.width * scale).toInt().coerceAtLeast(100)
                            val h = (page.height * scale).toInt().coerceAtLeast(100)
                            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                            bitmap.eraseColor(android.graphics.Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmap
                        }
                    }
                }
            }.getOrNull()
        }
}
