package com.agon.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.DocumentFormat
import com.agon.app.data.DocumentRepository
import com.agon.app.data.PreferencesManager
import com.agon.app.data.RecentDocument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val repo = DocumentRepository(application)

    private val _recentDocs = MutableStateFlow<List<RecentDocument>>(emptyList())
    val recentDocs: StateFlow<List<RecentDocument>> = _recentDocs.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.recentDocuments.collect { docs ->
                _recentDocs.value = docs
            }
        }
    }

    fun importDocument(uri: Uri) {
        viewModelScope.launch {
            val name = repo.getFileName(uri)
            val size = repo.getFileSize(uri)
            val format = repo.getDocumentFormat(uri)
            val pageCount = if (format == DocumentFormat.PDF) repo.getPdfPageCount(uri) else 0

            val doc = RecentDocument(
                uri = uri.toString(),
                name = name,
                format = format,
                sizeBytes = size,
                lastOpened = System.currentTimeMillis(),
                pageCount = pageCount
            )
            prefs.addRecentDocument(doc)
        }
    }

    fun removeDocument(uri: String) {
        viewModelScope.launch {
            prefs.removeRecentDocument(uri)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            prefs.clearRecentDocuments()
        }
    }
}
