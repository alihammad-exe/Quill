package com.agon.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.DocumentRepository
import com.agon.app.data.PdfPageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ToolsViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DocumentRepository(application)
    private val context = application

    private val _selectedFiles = MutableStateFlow<List<Uri>>(emptyList())
    val selectedFiles: StateFlow<List<Uri>> = _selectedFiles.asStateFlow()

    private val _pages = MutableStateFlow<List<PdfPageInfo>>(emptyList())
    val pages: StateFlow<List<PdfPageInfo>> = _pages.asStateFlow()

    private val _processing = MutableStateFlow(false)
    val processing: StateFlow<Boolean> = _processing.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _result = MutableStateFlow<String?>(null)
    val result: StateFlow<String?> = _result.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun addFile(uri: Uri) {
        _selectedFiles.value = _selectedFiles.value + uri
    }

    fun removeFile(uri: Uri) {
        _selectedFiles.value = _selectedFiles.value - uri
    }

    fun clearFiles() {
        _selectedFiles.value = emptyList()
        _pages.value = emptyList()
        _result.value = null
        _error.value = null
    }

    fun loadPdfPages(uri: Uri) {
        viewModelScope.launch {
            try {
                val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@launch
                val renderer = PdfRenderer(pfd)
                val pageInfoList = (0 until renderer.pageCount).map { i ->
                    val page = renderer.openPage(i)
                    val info = PdfPageInfo(
                        pageIndex = i,
                        width = page.width,
                        height = page.height,
                        selected = true,
                        rotation = 0
                    )
                    page.close()
                    info
                }
                renderer.close()
                pfd.close()
                _pages.value = pageInfoList
            } catch (e: Exception) {
                _error.value = "Failed to load PDF pages: ${e.message}"
            }
        }
    }

    fun togglePageSelection(index: Int) {
        val current = _pages.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(selected = !current[index].selected)
            _pages.value = current
        }
    }

    fun rotatePage(index: Int) {
        val current = _pages.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(rotation = (current[index].rotation + 90) % 360)
            _pages.value = current
        }
    }

    fun movePage(from: Int, to: Int) {
        val current = _pages.value.toMutableList()
        if (from in current.indices && to in current.indices) {
            val item = current.removeAt(from)
            current.add(to, item)
            _pages.value = current
        }
    }

    fun mergePdfs(outputName: String) {
        viewModelScope.launch {
            _processing.value = true
            _progress.value = 0f
            _error.value = null
            _result.value = null

            withContext(Dispatchers.IO) {
                try {
                    val files = _selectedFiles.value
                    if (files.size < 2) {
                        _error.value = "Select at least 2 PDF files to merge"
                        _processing.value = false
                        return@withContext
                    }

                    val outputDir = repo.getOutputDir()
                    val outputFile = repo.getUniqueFileName(outputDir, outputName, "pdf")
                    val pdfDocument = PdfDocument()
                    var totalPages = 0

                    files.forEachIndexed { fileIndex, uri ->
                        val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                        if (pfd != null) {
                            val renderer = PdfRenderer(pfd)
                            for (i in 0 until renderer.pageCount) {
                                val page = renderer.openPage(i)
                                val pageInfo = PdfDocument.PageInfo.Builder(
                                    page.width, page.height, totalPages
                                ).create()
                                val docPage = pdfDocument.startPage(pageInfo)
                                val bitmap = Bitmap.createBitmap(
                                    page.width, page.height, Bitmap.Config.ARGB_8888
                                )
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                                pdfDocument.finishPage(docPage)
                                bitmap.recycle()
                                page.close()
                                totalPages++
                            }
                            renderer.close()
                            pfd.close()
                        }
                        _progress.value = (fileIndex + 1).toFloat() / files.size
                    }

                    FileOutputStream(outputFile).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    pdfDocument.close()

                    _result.value = repo.savePdfToDownloads(outputFile)
                } catch (e: Exception) {
                    _error.value = "Merge failed: ${e.message}"
                }
            }
            _processing.value = false
        }
    }

    fun splitPdf(uri: Uri, selectedPages: List<Int>, outputName: String) {
        viewModelScope.launch {
            _processing.value = true
            _progress.value = 0f
            _error.value = null
            _result.value = null

            withContext(Dispatchers.IO) {
                try {
                    val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                        ?: throw Exception("Cannot open PDF")
                    val renderer = PdfRenderer(pfd)
                    val outputDir = repo.getOutputDir()
                    val outputFile = repo.getUniqueFileName(outputDir, outputName, "pdf")
                    val pdfDocument = PdfDocument()

                    selectedPages.forEachIndexed { index, pageIndex ->
                        if (pageIndex in 0 until renderer.pageCount) {
                            val page = renderer.openPage(pageIndex)
                            val pageInfo = PdfDocument.PageInfo.Builder(
                                page.width, page.height, index
                            ).create()
                            val docPage = pdfDocument.startPage(pageInfo)
                            val bitmap = Bitmap.createBitmap(
                                page.width, page.height, Bitmap.Config.ARGB_8888
                            )
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                            pdfDocument.finishPage(docPage)
                            bitmap.recycle()
                            page.close()
                        }
                        _progress.value = (index + 1).toFloat() / selectedPages.size
                    }

                    FileOutputStream(outputFile).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    pdfDocument.close()
                    renderer.close()
                    pfd.close()

                    _result.value = repo.savePdfToDownloads(outputFile)
                } catch (e: Exception) {
                    _error.value = "Split failed: ${e.message}"
                }
            }
            _processing.value = false
        }
    }

    fun createPdfFromImages(imageUris: List<Uri>, outputName: String, pageSize: String = "A4") {
        viewModelScope.launch {
            _processing.value = true
            _progress.value = 0f
            _error.value = null
            _result.value = null

            withContext(Dispatchers.IO) {
                try {
                    val (pageWidth, pageHeight) = when (pageSize) {
                        "Letter" -> Pair(612, 792)
                        "Legal" -> Pair(612, 1008)
                        else -> Pair(595, 842) // A4
                    }

                    val outputDir = repo.getOutputDir()
                    val outputFile = repo.getUniqueFileName(outputDir, outputName, "pdf")
                    val pdfDocument = PdfDocument()

                    imageUris.forEachIndexed { index, uri ->
                        val inputStream = context.contentResolver.openInputStream(uri)
                        if (inputStream != null) {
                            val bitmap = Bitmap.createBitmap(pageWidth * 2, pageHeight * 2, Bitmap.Config.ARGB_8888)
                            val sourceBitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                            inputStream.close()

                            if (sourceBitmap != null) {
                                val canvas = Canvas(bitmap)
                                canvas.drawColor(Color.WHITE)

                                val srcRatio = sourceBitmap.width.toFloat() / sourceBitmap.height.toFloat()
                                val dstRatio = pageWidth.toFloat() / pageHeight.toFloat()

                                val drawWidth: Int
                                val drawHeight: Int
                                if (srcRatio > dstRatio) {
                                    drawWidth = pageWidth * 2
                                    drawHeight = (drawWidth / srcRatio).toInt()
                                } else {
                                    drawHeight = pageHeight * 2
                                    drawWidth = (drawHeight * srcRatio).toInt()
                                }

                                val left = (pageWidth * 2 - drawWidth) / 2
                                val top = (pageHeight * 2 - drawHeight) / 2

                                canvas.drawBitmap(
                                    sourceBitmap,
                                    null,
                                    android.graphics.Rect(left, top, left + drawWidth, top + drawHeight),
                                    null
                                )
                                sourceBitmap.recycle()

                                val pageInfo = PdfDocument.PageInfo.Builder(
                                    pageWidth, pageHeight, index
                                ).create()
                                val docPage = pdfDocument.startPage(pageInfo)
                                docPage.canvas.scale(0.5f, 0.5f)
                                docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                                pdfDocument.finishPage(docPage)
                            }
                            bitmap.recycle()
                        }
                        _progress.value = (index + 1).toFloat() / imageUris.size
                    }

                    FileOutputStream(outputFile).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    pdfDocument.close()

                    _result.value = repo.savePdfToDownloads(outputFile)
                } catch (e: Exception) {
                    _error.value = "PDF creation failed: ${e.message}"
                }
            }
            _processing.value = false
        }
    }

    fun createBlankPdf(outputName: String, pageCount: Int, pageSize: String = "A4") {
        viewModelScope.launch {
            _processing.value = true
            _error.value = null
            _result.value = null

            withContext(Dispatchers.IO) {
                try {
                    val (width, height) = when (pageSize) {
                        "Letter" -> Pair(612, 792)
                        "Legal" -> Pair(612, 1008)
                        else -> Pair(595, 842)
                    }

                    val outputDir = repo.getOutputDir()
                    val outputFile = repo.getUniqueFileName(outputDir, outputName, "pdf")
                    val pdfDocument = PdfDocument()

                    for (i in 0 until pageCount) {
                        val pageInfo = PdfDocument.PageInfo.Builder(width, height, i).create()
                        val page = pdfDocument.startPage(pageInfo)
                        page.canvas.drawColor(Color.WHITE)
                        pdfDocument.finishPage(page)
                        _progress.value = (i + 1).toFloat() / pageCount
                    }

                    FileOutputStream(outputFile).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    pdfDocument.close()

                    _result.value = repo.savePdfToDownloads(outputFile)
                } catch (e: Exception) {
                    _error.value = "Failed to create PDF: ${e.message}"
                }
            }
            _processing.value = false
        }
    }

    fun compressPdf(uri: Uri, quality: Int, outputName: String) {
        viewModelScope.launch {
            _processing.value = true
            _progress.value = 0f
            _error.value = null
            _result.value = null

            withContext(Dispatchers.IO) {
                try {
                    val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                        ?: throw Exception("Cannot open PDF")
                    val renderer = PdfRenderer(pfd)
                    val outputDir = repo.getOutputDir()
                    val outputFile = repo.getUniqueFileName(outputDir, outputName, "pdf")
                    val pdfDocument = PdfDocument()

                    val scaleFactor = when {
                        quality <= 25 -> 0.25f
                        quality <= 50 -> 0.5f
                        quality <= 75 -> 0.75f
                        else -> 1.0f
                    }

                    for (i in 0 until renderer.pageCount) {
                        val page = renderer.openPage(i)
                        val bmpWidth = (page.width * scaleFactor).toInt().coerceAtLeast(100)
                        val bmpHeight = (page.height * scaleFactor).toInt().coerceAtLeast(100)

                        val bitmap = Bitmap.createBitmap(bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        page.close()

                        val pageInfo = PdfDocument.PageInfo.Builder(
                            page.width, page.height, i
                        ).create()
                        val docPage = pdfDocument.startPage(pageInfo)
                        docPage.canvas.scale(
                            page.width.toFloat() / bmpWidth,
                            page.height.toFloat() / bmpHeight
                        )
                        docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                        pdfDocument.finishPage(docPage)
                        bitmap.recycle()

                        _progress.value = (i + 1).toFloat() / renderer.pageCount
                    }

                    FileOutputStream(outputFile).use { out ->
                        pdfDocument.writeTo(out)
                    }
                    pdfDocument.close()
                    renderer.close()
                    pfd.close()

                    _result.value = repo.savePdfToDownloads(outputFile)
                } catch (e: Exception) {
                    _error.value = "Compression failed: ${e.message}"
                }
            }
            _processing.value = false
        }
    }

    fun clearResult() {
        _result.value = null
        _error.value = null
    }
}
