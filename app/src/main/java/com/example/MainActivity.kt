package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.navigation.Screen
import com.example.core.preferences.PrefsManager
import com.example.core.auth.AuthService
import com.example.features.auth.LoginScreen
import com.example.features.auth.SignUpScreen
import com.example.features.auth.ForgotPasswordScreen
import com.example.features.home.HomeScreen
import com.example.features.explore.ExploreScreen
import com.example.features.saved.SavedScreen
import com.example.features.planner.PlannerPlaceholderScreen
import com.example.features.onboarding.OnboardingScreen
import com.example.features.profile.ProfileScreen
import com.example.features.settings.SettingsScreen
import com.example.features.splash.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SecondaryGreen
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.Slate400
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val prefsManager = remember { PrefsManager(applicationContext) }
            val authService = remember { AuthService(applicationContext) }
            var isDarkTheme by remember { mutableStateOf(prefsManager.isDarkModePreferred) }
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Define list of bottom bar paths for selective display
                val bottomBarScreens = listOf(
                    Screen.Home.route,
                    Screen.Explore.route,
                    Screen.AIPlanner.route,
                    Screen.Saved.route,
                    Screen.Profile.route
                )

                // Shared search query state across screens
                var exploreSearchQuery by remember { mutableStateOf("") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute in bottomBarScreens) {
                            Box(
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(Slate900.copy(alpha = 0.88f))
                                        .border(
                                            BorderStroke(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.12f)
                                            ),
                                            shape = RoundedCornerShape(24.dp)
                                        )
                                        .padding(horizontal = 8.dp)
                                        .testTag("app_bottom_bar"),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Bottom Item 1: Home
                                    BottomNavItem(
                                        selected = currentRoute == Screen.Home.route,
                                        onClick = {
                                            navController.navigate(Screen.Home.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = Icons.Default.Home,
                                        label = "Home",
                                        testTag = "nav_home"
                                    )

                                    // Bottom Item 2: Explore
                                    BottomNavItem(
                                        selected = currentRoute == Screen.Explore.route,
                                        onClick = {
                                            exploreSearchQuery = ""
                                            navController.navigate(Screen.Explore.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = Icons.Default.Explore,
                                        label = "Explore",
                                        testTag = "nav_explore"
                                    )

                                    // Bottom Item 3: AI Planner
                                    BottomNavItem(
                                        selected = currentRoute == Screen.AIPlanner.route,
                                        onClick = {
                                            navController.navigate(Screen.AIPlanner.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = Icons.Default.AutoAwesome,
                                        label = "AI Planner",
                                        testTag = "nav_ai_planner"
                                    )

                                    // Bottom Item 4: Saved
                                    BottomNavItem(
                                        selected = currentRoute == Screen.Saved.route,
                                        onClick = {
                                            navController.navigate(Screen.Saved.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = Icons.Default.Bookmark,
                                        label = "Saved",
                                        testTag = "nav_saved"
                                    )

                                    // Bottom Item 5: Profile
                                    BottomNavItem(
                                        selected = currentRoute == Screen.Profile.route,
                                        onClick = {
                                            navController.navigate(Screen.Profile.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = Icons.Default.AccountCircle,
                                        label = "Profile",
                                        testTag = "nav_profile"
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // 1. Splash Screen Destination
                        composable(Screen.Splash.route) {
                            SplashScreen(
                                onNavigateNext = {
                                    val destination = when {
                                        !prefsManager.isOnboardingCompleted -> Screen.Onboarding.route
                                        authService.getCurrentUser() == null -> Screen.Login.route
                                        else -> Screen.Home.route
                                    }
                                    navController.navigate(destination) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 2. Onboarding Screen Destination
                        composable(Screen.Onboarding.route) {
                            OnboardingScreen(
                                onFinishOnboarding = {
                                    prefsManager.isOnboardingCompleted = true
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 3. Login Screen Destination
                        composable(Screen.Login.route) {
                            LoginScreen(
                                authService = authService,
                                onLoginSuccess = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onNavigateToSignUp = {
                                    navController.navigate(Screen.SignUp.route)
                                },
                                onNavigateToForgotPassword = {
                                    navController.navigate(Screen.ForgotPassword.route)
                                }
                            )
                        }

                        // 3a. Sign Up Screen Destination
                        composable(Screen.SignUp.route) {
                            SignUpScreen(
                                authService = authService,
                                onSignUpSuccess = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onBackToLogin = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 3b. Forgot Password Screen Destination
                        composable(Screen.ForgotPassword.route) {
                            ForgotPasswordScreen(
                                authService = authService,
                                onBackToLogin = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // 4. Home Dashboard Destination
                        composable(Screen.Home.route) {
                            HomeScreen(
                                authService = authService,
                                onNavigateToSettings = {
                                    navController.navigate(Screen.Settings.route)
                                },
                                onSearchTriggered = { query ->
                                    exploreSearchQuery = query
                                    navController.navigate(Screen.Explore.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToPlanner = {
                                    navController.navigate(Screen.AIPlanner.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        // 4a. Explore Destination
                        composable(Screen.Explore.route) {
                            ExploreScreen(
                                initialSearchQuery = exploreSearchQuery
                            )
                        }

                        // 4b. AI Planner Destination
                        composable(Screen.AIPlanner.route) {
                            PlannerPlaceholderScreen(
                                authService = authService
                            )
                        }

                        // 4c. Saved Destination
                        composable(Screen.Saved.route) {
                            SavedScreen(
                                onExploreClick = {
                                    exploreSearchQuery = ""
                                    navController.navigate(Screen.Explore.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        // 5. Profile Destination
                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                authService = authService,
                                onNavigateToSettings = {
                                    navController.navigate(Screen.Settings.route)
                                },
                                onLogout = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // 6. Settings Destination
                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                isDarkTheme = isDarkTheme,
                                onThemeToggle = { enabled ->
                                    isDarkTheme = enabled
                                    prefsManager.isDarkModePreferred = enabled
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    testTag: String
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_scale"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(
                onClick = onClick,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            )
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp)
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SecondaryGreen.copy(alpha = 0.15f))
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) SecondaryGreen else Slate400,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) SecondaryGreen else Slate400
        )
    }
}
