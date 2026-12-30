package com.agon.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

class DocumentRepository(private val context: Context) {

    fun getFileName(uri: Uri): String {
        var name = "Unknown"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    fun getFileSize(uri: Uri): Long {
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst() && sizeIndex >= 0) {
                size = cursor.getLong(sizeIndex)
            }
        }
        return size
    }

    fun getDocumentFormat(uri: Uri): DocumentFormat {
        val name = getFileName(uri).lowercase()
        return when {
            name.endsWith(".pdf") -> DocumentFormat.PDF
            name.endsWith(".doc") -> DocumentFormat.DOC
            name.endsWith(".docx") -> DocumentFormat.DOCX
            else -> DocumentFormat.UNKNOWN
        }
    }

    fun getPdfPageCount(uri: Uri): Int {
        return try {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return 0
            val renderer = PdfRenderer(pfd)
            val count = renderer.pageCount
            renderer.close()
            pfd.close()
            count
        } catch (_: Exception) {
            0
        }
    }

    fun renderPdfPage(uri: Uri, pageIndex: Int, width: Int, height: Int): Bitmap? {
        return try {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
            val renderer = PdfRenderer(pfd)
            if (pageIndex < 0 || pageIndex >= renderer.pageCount) {
                renderer.close()
                pfd.close()
                return null
            }
            val page = renderer.openPage(pageIndex)
            val ratio = minOf(width.toFloat() / page.width, height.toFloat() / page.height)
            val bmp = Bitmap.createBitmap(
                (page.width * ratio).toInt(),
                (page.height * ratio).toInt(),
                Bitmap.Config.ARGB_8888
            )
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            renderer.close()
            pfd.close()
            bmp
        } catch (_: Exception) {
            null
        }
    }

    fun getPdfPageCount2(pfd: ParcelFileDescriptor): Int {
        return try {
            val renderer = PdfRenderer(pfd)
            val count = renderer.pageCount
            renderer.close()
            count
        } catch (_: Exception) {
            0
        }
    }

    fun copyUriToTempFile(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("quill_", ".tmp", context.cacheDir)
            FileOutputStream(tempFile).use { out ->
                inputStream.copyTo(out)
            }
            inputStream.close()
            tempFile
        } catch (_: Exception) {
            null
        }
    }

    fun saveBitmapToFile(bitmap: Bitmap, file: File, quality: Int = 90) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
            else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }

    fun formatDate(timestamp: Long): String {
        if (timestamp == 0L) return "Unknown"
        val sdf = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun cleanTempFiles() {
        context.cacheDir.listFiles()?.filter {
            it.name.startsWith("quill_") && it.name.endsWith(".tmp")
        }?.forEach { it.delete() }
    }

    fun getOutputDir(): File {
        val dir = File(context.getExternalFilesDir(null), "Quill")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getUniqueFileName(dir: File, baseName: String, extension: String): File {
        var file = File(dir, "$baseName.$extension")
        var counter = 1
        while (file.exists()) {
            file = File(dir, "${baseName}_$counter.$extension")
            counter++
        }
        return file
    }
}
