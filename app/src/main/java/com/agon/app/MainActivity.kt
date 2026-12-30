package com.agon.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agon.app.data.ThemeMode
import com.agon.app.ui.screens.*
import com.agon.app.ui.theme.QuillTheme
import com.agon.app.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val themeMode by settingsViewModel.themeMode.collectAsState()

            QuillTheme(themeMode = themeMode) {
                var showSplash by remember { mutableStateOf(true) }
                val logoScale = remember { Animatable(0.8f) }
                val logoAlpha = remember { Animatable(0f) }

                LaunchedEffect(Unit) {
                    logoScale.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
                }
                LaunchedEffect(Unit) {
                    logoAlpha.animateTo(1f, tween(320))
                    delay(350)
                    showSplash = false
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    MainApp()

                    AnimatedVisibility(
                        visible = showSplash,
                        enter = fadeIn(tween(150)),
                        exit = fadeOut(tween(250))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .scale(logoScale.value)
                                    .alpha(logoAlpha.value)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.quill_logo),
                                    contentDescription = "Quill",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = "Quill",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Determine if we should show the bottom bar
    val showBottomBar = currentRoute in listOf("home", "files", "tools", "settings")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                BottomNav(navController, currentRoute)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(100)) },
            exitTransition = { fadeOut(tween(100)) },
            popEnterTransition = { fadeIn(tween(100)) },
            popExitTransition = { fadeOut(tween(100)) }
        ) {
            // Main tabs
            composable("home") {
                HomeScreen(
                    onOpenDocument = { uri ->
                        navController.navigate("reader/${Uri.encode(uri.toString())}")
                    },
                    onNavigateToImagesToPdf = {
                        navController.navigate("tool/images_to_pdf")
                    },
                    onNavigateToScan = {
                        navController.navigate("scan")
                    }
                )
            }
            composable("files") {
                FilesScreen(
                    onOpenDocument = { uri ->
                        navController.navigate("reader/${Uri.encode(uri.toString())}")
                    }
                )
            }
            composable("tools") {
                ToolsScreen(
                    onNavigateToTool = { toolId ->
                        navController.navigate("tool/$toolId")
                    }
                )
            }
            composable("settings") {
                SettingsScreen()
            }
            composable("scan") {
                ScanToPdfScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            // Reader
            composable(
                "reader/{uri}",
                arguments = listOf(navArgument("uri") { type = NavType.StringType })
            ) { backStackEntry ->
                val uriString = backStackEntry.arguments?.getString("uri") ?: return@composable
                PdfReaderScreen(
                    documentUri = Uri.parse(uriString),
                    onBack = { navController.popBackStack() }
                )
            }

            // Tool screens
            composable("tool/merge") {
                MergePdfScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/split") {
                SplitPdfScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/compress") {
                CompressPdfScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/images_to_pdf") {
                ImageToPdfScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/blank_pdf") {
                BlankPdfScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/password") {
                PasswordProtectScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/annotate") {
                AnnotateScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/scan") {
                ScanScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/properties") {
                PdfPropertiesScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/page_numbers") {
                AnnotateScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/watermark") {
                AnnotateScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/share") {
                PdfPropertiesScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
fun BottomNav(navController: NavHostController, currentRoute: String?) {
    NavigationBar {
        val items = listOf(
            BottomNavItem("home", "Home", Icons.Outlined.Home, Icons.Default.Home),
            BottomNavItem("files", "Files", Icons.Outlined.Folder, Icons.Default.Folder),
            BottomNavItem("tools", "Tools", Icons.Outlined.Build, Icons.Default.Build),
            BottomNavItem("settings", "Settings", Icons.Outlined.Settings, Icons.Default.Settings)
        )

        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                icon = {
                    Icon(
                        if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                selected = selected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
