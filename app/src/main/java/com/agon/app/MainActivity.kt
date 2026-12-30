package com.agon.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
                MainApp()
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
            modifier = Modifier.padding(innerPadding)
        ) {
            // Main tabs
            composable("home") {
                HomeScreen(
                    onOpenDocument = { uri ->
                        navController.navigate("reader/${Uri.encode(uri.toString())}")
                    },
                    onNavigateToSettings = {
                        navController.navigate("settings")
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
