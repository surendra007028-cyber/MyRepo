package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AttendanceViewModel
import com.example.ui.screens.*
import com.example.ui.theme.SmartAttendanceTheme
import kotlinx.coroutines.flow.collectLatest

sealed class AppScreen {
    object Login : AppScreen()
    object Home : AppScreen()
    object Capture : AppScreen()
    object Register : AppScreen()
}

enum class HomeTab {
    DASHBOARD,
    STUDENTS,
    REPORTS,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalAnimationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartAttendanceTheme {
                val viewModel: AttendanceViewModel = viewModel()
                val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
                var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Login) }
                var selectedTab by remember { mutableStateOf(HomeTab.DASHBOARD) }

                val snackbarHostState = remember { SnackbarHostState() }

                // Observe Toast messages reactively
                LaunchedEffect(Unit) {
                    viewModel.toastMessage.collectLatest { msg ->
                        snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
                    }
                }

                // Auth change listener
                LaunchedEffect(currentUser) {
                    currentScreen = if (currentUser == null) {
                        AppScreen.Login
                    } else {
                        AppScreen.Home
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            is AppScreen.Login -> {
                                LoginScreen(
                                    viewModel = viewModel,
                                    onLoginSuccess = {
                                        currentScreen = AppScreen.Home
                                    }
                                )
                            }
                            is AppScreen.Home -> {
                                Scaffold(
                                    bottomBar = {
                                        NavigationBar(
                                            modifier = Modifier.testTag("bottom_nav_bar")
                                        ) {
                                            NavigationBarItem(
                                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                                label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall) },
                                                selected = selectedTab == HomeTab.DASHBOARD,
                                                onClick = { selectedTab = HomeTab.DASHBOARD }
                                            )
                                            NavigationBarItem(
                                                icon = { Icon(Icons.Default.Groups, contentDescription = "Students") },
                                                label = { Text("Students", style = MaterialTheme.typography.labelSmall) },
                                                selected = selectedTab == HomeTab.STUDENTS,
                                                onClick = { selectedTab = HomeTab.STUDENTS }
                                            )
                                            NavigationBarItem(
                                                icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
                                                label = { Text("Reports", style = MaterialTheme.typography.labelSmall) },
                                                selected = selectedTab == HomeTab.REPORTS,
                                                onClick = { selectedTab = HomeTab.REPORTS }
                                            )
                                            NavigationBarItem(
                                                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                                label = { Text("Settings", style = MaterialTheme.typography.labelSmall) },
                                                selected = selectedTab == HomeTab.SETTINGS,
                                                onClick = { selectedTab = HomeTab.SETTINGS }
                                            )
                                        }
                                    }
                                ) { bottomNavPadding ->
                                    Box(modifier = Modifier.padding(bottomNavPadding)) {
                                        when (selectedTab) {
                                            HomeTab.DASHBOARD -> {
                                                DashboardScreen(
                                                    viewModel = viewModel,
                                                    onTakeAttendanceClick = {
                                                        // Reset captured photo states on launch
                                                        viewModel.capturedBitmap.value = null
                                                        viewModel.detectedFacesBoundingBoxes.value = emptyList()
                                                        currentScreen = AppScreen.Capture
                                                    },
                                                    onViewReportsClick = {
                                                        selectedTab = HomeTab.REPORTS
                                                    },
                                                    onRegisterStudentClick = {
                                                        currentScreen = AppScreen.Register
                                                    }
                                                )
                                            }
                                            HomeTab.STUDENTS -> {
                                                StudentsScreen(
                                                    viewModel = viewModel,
                                                    onRegisterStudentClick = {
                                                        currentScreen = AppScreen.Register
                                                    }
                                                )
                                            }
                                            HomeTab.REPORTS -> {
                                                ReportScreen(
                                                    viewModel = viewModel,
                                                    onBackClick = {
                                                        selectedTab = HomeTab.DASHBOARD
                                                    }
                                                )
                                            }
                                            HomeTab.SETTINGS -> {
                                                SettingsScreen(
                                                    viewModel = viewModel,
                                                    onLogoutClick = {
                                                        viewModel.logout {
                                                            currentScreen = AppScreen.Login
                                                            selectedTab = HomeTab.DASHBOARD
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            is AppScreen.Capture -> {
                                CaptureScreen(
                                    viewModel = viewModel,
                                    onBackClick = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onProcessingComplete = {
                                        // Navigate directly to Reports tab
                                        selectedTab = HomeTab.REPORTS
                                        currentScreen = AppScreen.Home
                                    }
                                )
                            }
                            is AppScreen.Register -> {
                                RegisterScreen(
                                    viewModel = viewModel,
                                    onCancelClick = {
                                        currentScreen = AppScreen.Home
                                    },
                                    onRegisterSuccess = {
                                        currentScreen = AppScreen.Home
                                        selectedTab = HomeTab.STUDENTS
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
