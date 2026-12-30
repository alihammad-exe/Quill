package com.agon.app.ui.screens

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ToolEntry(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    onNavigateToTool: (String) -> Unit
) {
    val tools = remember {
        listOf(
            ToolEntry("merge", "Merge PDFs", "Combine multiple PDFs into one", Icons.Outlined.CallMerge, "PDF Management"),
            ToolEntry("split", "Split PDF", "Extract pages or split into parts", Icons.Outlined.CallSplit, "PDF Management"),
            ToolEntry("compress", "Compress PDF", "Reduce file size while keeping quality", Icons.Outlined.Compress, "PDF Management"),
            ToolEntry("password", "Password Protect", "Encrypt PDF with a password", Icons.Outlined.Lock, "PDF Management"),
            ToolEntry("images_to_pdf", "Images to PDF", "Create PDF from photos", Icons.Outlined.PhotoLibrary, "PDF Creation"),
            ToolEntry("blank_pdf", "Blank PDF", "Create an empty document", Icons.Outlined.NoteAdd, "PDF Creation"),
            ToolEntry("scan", "Scan Document", "Use camera to scan paper", Icons.Outlined.CameraAlt, "PDF Creation"),
            ToolEntry("annotate", "Annotate PDF", "Add text, highlights and drawings", Icons.Outlined.Edit, "Annotation"),
            ToolEntry("page_numbers", "Page Numbers", "Add page numbers to PDF", Icons.Outlined.Numbers, "Annotation"),
            ToolEntry("watermark", "Watermark", "Add text watermark to pages", Icons.Outlined.BrandingWatermark, "Annotation"),
            ToolEntry("properties", "PDF Properties", "View metadata and details", Icons.Outlined.Info, "Utility"),
            ToolEntry("share", "Share & Export", "Share documents easily", Icons.Outlined.Share, "Utility"),
        )
    }

    val categories = tools.groupBy { it.category }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tools", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            categories.forEach { (category, toolList) ->
                item {
                    Text(
                        category,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }
                items(toolList) { tool ->
                    ToolListItem(tool = tool, onClick = { onNavigateToTool(tool.id) })
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun ToolListItem(tool: ToolEntry, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        tool.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tool.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    tool.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
