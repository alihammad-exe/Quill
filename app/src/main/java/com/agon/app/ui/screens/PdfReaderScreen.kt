package com.agon.app.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.data.DocumentFormat
import com.agon.app.viewmodel.ReaderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfReaderScreen(
    documentUri: Uri,
    onBack: () -> Unit,
    viewModel: ReaderViewModel = viewModel()
) {
    val currentPage by viewModel.currentPage.collectAsState()
    val totalPages by viewModel.totalPages.collectAsState()
    val pageBitmap by viewModel.pageBitmap.collectAsState()
    val documentName by viewModel.documentName.collectAsState()
    val documentFormat by viewModel.documentFormat.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val isFullScreen by viewModel.isFullScreen.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showControls by remember { mutableStateOf(true) }
    var showSearch by remember { mutableStateOf(false) }
    var showPageInput by remember { mutableStateOf(false) }
    var pageInputText by remember { mutableStateOf("") }
    var isVerticalScroll by remember { mutableStateOf(false) }
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val pagerState = rememberPagerState(
        initialPage = currentPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0)),
        pageCount = { totalPages.coerceAtLeast(1) }
    )

    LaunchedEffect(pagerState.currentPage, totalPages) {
        if (!isVerticalScroll && totalPages > 0 && pagerState.currentPage != currentPage) {
            viewModel.goToPage(pagerState.currentPage)
        }
    }

    LaunchedEffect(currentPage, isVerticalScroll) {
        if (!isVerticalScroll && totalPages > 0 && pagerState.currentPage != currentPage) {
            pagerState.animateScrollToPage(currentPage.coerceIn(0, totalPages - 1))
        }
    }

    LaunchedEffect(documentUri) {
        viewModel.openDocument(documentUri)
    }

    val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        offsetX += offsetChange.x
        offsetY += offsetChange.y
    }

    Scaffold(
        topBar = {
            AnimatedVisibility(visible = showControls && !isFullScreen, enter = fadeIn(), exit = fadeOut()) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                documentName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (totalPages > 0) {
                                Text(
                                    "Page ${currentPage + 1} of $totalPages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, "Back")
                        }
                    },
                    actions = {
                        if (documentFormat == DocumentFormat.PDF && totalPages > 1) {
                            IconButton(onClick = { isVerticalScroll = !isVerticalScroll }) {
                                Icon(
                                    if (isVerticalScroll) Icons.Outlined.ViewCarousel
                                    else Icons.Outlined.ViewAgenda,
                                    if (isVerticalScroll) "Swipe mode" else "Scroll mode"
                                )
                            }
                        }
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(Icons.Outlined.Search, "Search")
                        }
                        IconButton(onClick = { viewModel.toggleBookmark() }) {
                            Icon(
                                if (bookmarks.contains(currentPage)) Icons.Default.Bookmark
                                else Icons.Outlined.BookmarkBorder,
                                "Bookmark"
                            )
                        }
                        IconButton(onClick = { viewModel.toggleFullScreen() }) {
                            Icon(
                                if (isFullScreen) Icons.Outlined.FullscreenExit
                                else Icons.Outlined.Fullscreen,
                                "Fullscreen"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(visible = showControls && !isFullScreen, enter = fadeIn(), exit = fadeOut()) {
                if (totalPages > 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shadowElevation = 4.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            // Page slider
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = { viewModel.previousPage() },
                                    enabled = currentPage > 0
                                ) {
                                    Icon(Icons.Default.ChevronLeft, "Previous page")
                                }

                                Slider(
                                    value = currentPage.toFloat(),
                                    onValueChange = { viewModel.goToPage(it.toInt()) },
                                    valueRange = 0f..((totalPages - 1).coerceAtLeast(0)).toFloat(),
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = { viewModel.nextPage() },
                                    enabled = currentPage < totalPages - 1
                                ) {
                                    Icon(Icons.Default.ChevronRight, "Next page")
                                }
                            }

                            // Quick page jump
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (showPageInput) {
                                    OutlinedTextField(
                                        value = pageInputText,
                                        onValueChange = { pageInputText = it.filter { c -> c.isDigit() } },
                                        label = { Text("Go to page") },
                                        singleLine = true,
                                        modifier = Modifier.width(120.dp),
                                        trailingIcon = {
                                            IconButton(onClick = {
                                                pageInputText.toIntOrNull()?.let {
                                                    viewModel.goToPage(it - 1)
                                                }
                                                showPageInput = false
                                                pageInputText = ""
                                            }) {
                                                Icon(Icons.Default.Check, "Go")
                                            }
                                        }
                                    )
                                } else {
                                    TextButton(onClick = {
                                        showPageInput = true
                                        pageInputText = (currentPage + 1).toString()
                                    }) {
                                        Text("${currentPage + 1} / $totalPages")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showControls = !showControls },
                        onDoubleTap = {
                            scale = if (scale > 1f) 1f else 2f
                            if (scale == 1f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    )
                }
        ) {
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Opening document...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                error != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Unable to open document",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                error!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(24.dp))
                            if (documentFormat != DocumentFormat.PDF) {
                                Text(
                                    "Quill currently supports full rendering for PDF files. " +
                                    "DOC and DOCX files can be imported and managed, but full " +
                                    "formatting preview requires additional processing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onBack) {
                                Text("Go Back")
                            }
                        }
                    }
                }
                pageBitmap != null -> {
                    if (isVerticalScroll) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX,
                                    translationY = offsetY
                                )
                                .transformable(transformState),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(totalPages) { pageIdx ->
                                LaunchedEffect(pageIdx) {
                                    viewModel.goToPage(pageIdx)
                                }
                                pageBitmap?.let { bmp ->
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Page ${pageIdx + 1}",
                                        modifier = Modifier.fillMaxWidth(),
                                        contentScale = ContentScale.FillWidth
                                    )
                                }
                            }
                        }
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = scale <= 1.05f,
                            modifier = Modifier.fillMaxSize()
                        ) { pageIdx ->
                            if (pageIdx == currentPage && pageBitmap != null) {
                                Image(
                                    bitmap = pageBitmap!!.asImageBitmap(),
                                    contentDescription = "Page ${pageIdx + 1}",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(
                                            scaleX = scale,
                                            scaleY = scale,
                                            translationX = offsetX,
                                            translationY = offsetY
                                        )
                                        .transformable(transformState),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                }
                            }
                        }
                    }
                }
                documentFormat != DocumentFormat.PDF -> {
                    // Non-PDF document info
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Description,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                documentName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    documentFormat.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "This ${documentFormat.name} document has been imported to Quill. " +
                                "You can manage, share, and organize it from the Files screen.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Search overlay
            AnimatedVisibility(
                visible = showSearch,
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = MaterialTheme.shapes.medium,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search in document...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, null) },
                        trailingIcon = {
                            IconButton(onClick = {
                                showSearch = false
                                viewModel.setSearchQuery("")
                            }) {
                                Icon(Icons.Default.Close, "Close search")
                            }
                        },
                        singleLine = true
                    )
                }
            }

            // Reading progress indicator
            if (totalPages > 0 && !isFullScreen) {
                LinearProgressIndicator(
                    progress = { (currentPage + 1).toFloat() / totalPages },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .height(2.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
            }
        }
    }
}

@Composable
private fun Image(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    androidx.compose.foundation.Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale
    )
}
