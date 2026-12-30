package com.agon.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

@Serializable
enum class DocumentFormat {
    PDF, DOC, DOCX, UNKNOWN
}

@Serializable
data class RecentDocument(
    val uri: String,
    val name: String,
    val format: DocumentFormat,
    val sizeBytes: Long,
    val lastOpened: Long,
    val pageCount: Int = 0,
    val currentPage: Int = 0,
    val bookmarked: Boolean = false
)

@Serializable
data class DocumentMetadata(
    val title: String = "",
    val author: String = "",
    val subject: String = "",
    val creator: String = "",
    val producer: String = "",
    val creationDate: String = "",
    val modificationDate: String = "",
    val pageCount: Int = 0,
    val fileSize: Long = 0,
    val isEncrypted: Boolean = false
)

enum class SortBy {
    NAME, DATE, SIZE
}

enum class FilterFormat {
    ALL, PDF, DOC, DOCX
}

data class ToolItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val category: ToolCategory
)

enum class ToolCategory {
    PDF_MANAGEMENT, PDF_CREATION, ANNOTATION, UTILITY
}

data class PdfPageInfo(
    val pageIndex: Int,
    val width: Int,
    val height: Int,
    val selected: Boolean = true,
    val rotation: Int = 0
)
