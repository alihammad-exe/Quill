package com.agon.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.DocumentFormat
import com.agon.app.data.DocumentRepository
import com.agon.app.data.FilterFormat
import com.agon.app.data.RecentDocument
import com.agon.app.data.PreferencesManager
import com.agon.app.data.SortBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FileEntry(
    val uri: String,
    val name: String,
    val format: DocumentFormat,
    val sizeBytes: Long,
    val lastModified: Long
)

class FilesViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DocumentRepository(application)
    private val prefs = PreferencesManager(application)

    private val _files = MutableStateFlow<List<FileEntry>>(emptyList())
    val files: StateFlow<List<FileEntry>> = _files.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortBy = MutableStateFlow(SortBy.DATE)
    val sortBy: StateFlow<SortBy> = _sortBy.asStateFlow()

    private val _filterFormat = MutableStateFlow(FilterFormat.ALL)
    val filterFormat: StateFlow<FilterFormat> = _filterFormat.asStateFlow()

    private val _filteredFiles = MutableStateFlow<List<FileEntry>>(emptyList())
    val filteredFiles: StateFlow<List<FileEntry>> = _filteredFiles.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.recentDocuments.collect { docs ->
                _files.value = docs.map { doc ->
                    FileEntry(
                        uri = doc.uri,
                        name = doc.name,
                        format = doc.format,
                        sizeBytes = doc.sizeBytes,
                        lastModified = doc.lastOpened
                    )
                }
                applyFilters()
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun setSortBy(sort: SortBy) {
        _sortBy.value = sort
        applyFilters()
    }

    fun setFilterFormat(format: FilterFormat) {
        _filterFormat.value = format
        applyFilters()
    }

    private fun applyFilters() {
        var result = _files.value.toList()

        // Filter by search query
        val query = _searchQuery.value.trim()
        if (query.isNotEmpty()) {
            result = result.filter { it.name.contains(query, ignoreCase = true) }
        }

        // Filter by format
        when (_filterFormat.value) {
            FilterFormat.PDF -> result = result.filter { it.format == DocumentFormat.PDF }
            FilterFormat.DOC -> result = result.filter { it.format == DocumentFormat.DOC }
            FilterFormat.DOCX -> result = result.filter { it.format == DocumentFormat.DOCX }
            FilterFormat.ALL -> {}
        }

        // Sort
        result = when (_sortBy.value) {
            SortBy.NAME -> result.sortedBy { it.name.lowercase() }
            SortBy.DATE -> result.sortedByDescending { it.lastModified }
            SortBy.SIZE -> result.sortedByDescending { it.sizeBytes }
        }

        _filteredFiles.value = result
    }
}
