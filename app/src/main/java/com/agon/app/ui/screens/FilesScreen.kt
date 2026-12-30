package com.agon.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.data.DocumentFormat
import com.agon.app.data.FilterFormat
import com.agon.app.data.SortBy
import com.agon.app.viewmodel.FileEntry
import com.agon.app.viewmodel.FilesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    onOpenDocument: (Uri) -> Unit,
    viewModel: FilesViewModel = viewModel()
) {
    val filteredFiles by viewModel.filteredFiles.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()
    val filterFormat by viewModel.filterFormat.collectAsState()
    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Files", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search files...") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            // Filter and sort chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sort button
                Box {
                    FilterChip(
                        selected = sortBy != SortBy.DATE,
                        onClick = { showSortMenu = true },
                        label = {
                            Text(
                                when (sortBy) {
                                    SortBy.NAME -> "Name"
                                    SortBy.DATE -> "Date"
                                    SortBy.SIZE -> "Size"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Sort, null, Modifier.size(16.dp)) }
                    )
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SortBy.entries.forEach { sort ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (sort) {
                                            SortBy.NAME -> "Sort by name"
                                            SortBy.DATE -> "Sort by date"
                                            SortBy.SIZE -> "Sort by size"
                                        }
                                    )
                                },
                                onClick = {
                                    viewModel.setSortBy(sort)
                                    showSortMenu = false
                                },
                                leadingIcon = {
                                    if (sort == sortBy) Icon(Icons.Default.Check, null)
                                }
                            )
                        }
                    }
                }

                // Filter button
                Box {
                    FilterChip(
                        selected = filterFormat != FilterFormat.ALL,
                        onClick = { showFilterMenu = true },
                        label = {
                            Text(
                                when (filterFormat) {
                                    FilterFormat.ALL -> "All"
                                    FilterFormat.PDF -> "PDF"
                                    FilterFormat.DOC -> "DOC"
                                    FilterFormat.DOCX -> "DOCX"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.FilterList, null, Modifier.size(16.dp)) }
                    )
                    DropdownMenu(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
                        FilterFormat.entries.forEach { format ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (format) {
                                            FilterFormat.ALL -> "All formats"
                                            FilterFormat.PDF -> "PDF only"
                                            FilterFormat.DOC -> "DOC only"
                                            FilterFormat.DOCX -> "DOCX only"
                                        }
                                    )
                                },
                                onClick = {
                                    viewModel.setFilterFormat(format)
                                    showFilterMenu = false
                                },
                                leadingIcon = {
                                    if (format == filterFormat) Icon(Icons.Default.Check, null)
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Text(
                    "${filteredFiles.size} files",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            Spacer(Modifier.height(8.dp))

            // File list
            if (filteredFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (searchQuery.isNotEmpty()) "No files match your search"
                            else "No imported files yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (searchQuery.isNotEmpty()) "Try a different search term or filter"
                            else "Import documents from the Home screen",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(filteredFiles, key = { it.uri }) { file ->
                        FileListItem(
                            file = file,
                            onClick = {
                                try {
                                    onOpenDocument(Uri.parse(file.uri))
                                } catch (_: Exception) {}
                            }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FileListItem(file: FileEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = when (file.format) {
                DocumentFormat.PDF -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.primaryContainer
            },
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    file.format.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = when (file.format) {
                        DocumentFormat.PDF -> MaterialTheme.colorScheme.onErrorContainer
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                file.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${formatFileSize(file.sizeBytes)} · ${formatFileDate(file.lastModified)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

private fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
}

private fun formatFileDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
