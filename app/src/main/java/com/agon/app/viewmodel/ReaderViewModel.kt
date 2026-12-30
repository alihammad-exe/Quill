package com.agon.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.DocumentFormat
import com.agon.app.data.DocumentRepository
import com.agon.app.data.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReaderViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DocumentRepository(application)
    private val prefs = PreferencesManager(application)
    private val context = application

    private var renderer: PdfRenderer? = null
    private var pfd: ParcelFileDescriptor? = null

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _totalPages = MutableStateFlow(0)
    val totalPages: StateFlow<Int> = _totalPages.asStateFlow()

    private val _pageBitmap = MutableStateFlow<Bitmap?>(null)
    val pageBitmap: StateFlow<Bitmap?> = _pageBitmap.asStateFlow()

    private val _documentName = MutableStateFlow("")
    val documentName: StateFlow<String> = _documentName.asStateFlow()

    private val _documentFormat = MutableStateFlow(DocumentFormat.UNKNOWN)
    val documentFormat: StateFlow<DocumentFormat> = _documentFormat.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isFullScreen = MutableStateFlow(false)
    val isFullScreen: StateFlow<Boolean> = _isFullScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Int>>(emptyList())
    val bookmarks: StateFlow<List<Int>> = _bookmarks.asStateFlow()

    private var currentUri: String = ""

    fun openDocument(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            currentUri = uri.toString()

            withContext(Dispatchers.IO) {
                try {
                    _documentName.value = repo.getFileName(uri)
                    _documentFormat.value = repo.getDocumentFormat(uri)

                    if (_documentFormat.value == DocumentFormat.PDF) {
                        pfd = context.contentResolver.openFileDescriptor(uri, "r")
                        if (pfd != null) {
                            renderer = PdfRenderer(pfd!!)
                            _totalPages.value = renderer!!.pageCount

                            // Load initial reading progress once (do NOT collect infinitely here)
                            val savedPage = prefs.getReadingProgress(currentUri).first()
                            val initialPage = if (savedPage in 0 until _totalPages.value) savedPage else 0
                            _currentPage.value = initialPage
                            renderPage(initialPage)

                            // Observe bookmarks in a separate coroutine so openDocument finishes
                            viewModelScope.launch {
                                prefs.getBookmarks(currentUri).collect { marks ->
                                    _bookmarks.value = marks
                                }
                            }
                        } else {
                            _error.value = "Unable to open document"
                        }
                    } else {
                        _totalPages.value = 1
                        _error.value = null
                    }
                } catch (e: Exception) {
                    _error.value = when {
                        e.message?.contains("password") == true -> "This document is password-protected"
                        e is java.io.FileNotFoundException -> "File not found or inaccessible"
                        else -> "Failed to open document: ${e.message}"
                    }
                }
            }
            _isLoading.value = false
        }
    }

    fun renderPage(pageIndex: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val r = renderer ?: return@withContext
                    if (pageIndex < 0 || pageIndex >= r.pageCount) return@withContext

                    val page = r.openPage(pageIndex)
                    val bitmap = Bitmap.createBitmap(
                        page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888
                    )
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()

                    _pageBitmap.value = bitmap
                    _currentPage.value = pageIndex
                    prefs.saveReadingProgress(currentUri, pageIndex)
                } catch (e: Exception) {
                    _error.value = "Failed to render page: ${e.message}"
                }
            }
        }
    }

    fun goToPage(page: Int) {
        val clamped = page.coerceIn(0, (_totalPages.value - 1).coerceAtLeast(0))
        renderPage(clamped)
    }

    fun nextPage() {
        if (_currentPage.value < _totalPages.value - 1) {
            renderPage(_currentPage.value + 1)
        }
    }

    fun previousPage() {
        if (_currentPage.value > 0) {
            renderPage(_currentPage.value - 1)
        }
    }

    fun toggleFullScreen() {
        _isFullScreen.value = !_isFullScreen.value
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            val page = _currentPage.value
            prefs.toggleBookmark(currentUri, page)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    override fun onCleared() {
        super.onCleared()
        try {
            renderer?.close()
            pfd?.close()
        } catch (_: Exception) {}
    }
}
