package com.ims.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.ims.app.data.model.UserEntity
import com.ims.app.ui.navigation.Screen
import com.ims.app.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentUser: UserEntity,
    authViewModel: AuthViewModel,
    leaveViewModel: LeaveViewModel,
    payrollViewModel: PayrollViewModel,
    newsViewModel: NewsViewModel,
    commentViewModel: CommentViewModel,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    // Determine if we're on a sub-screen (hide bottom bar)
    val showBottomBar = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.HR.route,
        Screen.News.route
    )

    Scaffold(
        topBar = {
            if (showBottomBar) {
                TopAppBar(
                    title = {
                        Text(
                            text = "IMS",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = currentUser.role.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.Logout, contentDescription = "Logout")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Screen.Dashboard.route,
                        onClick = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Dashboard.route) { inclusive = true }
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Screen.Dashboard.route) Icons.Filled.Dashboard
                                else Icons.Outlined.Dashboard,
                                contentDescription = "Dashboard"
                            )
                        },
                        label = { Text("Dashboard") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.HR.route,
                        onClick = {
                            navController.navigate(Screen.HR.route) {
                                popUpTo(Screen.Dashboard.route)
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Screen.HR.route) Icons.Filled.BusinessCenter
                                else Icons.Outlined.BusinessCenter,
                                contentDescription = "HR"
                            )
                        },
                        label = { Text("HR") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.News.route,
                        onClick = {
                            navController.navigate(Screen.News.route) {
                                popUpTo(Screen.Dashboard.route)
                            }
                        },
                        icon = {
                            Icon(
                                if (currentRoute == Screen.News.route) Icons.Filled.Newspaper
                                else Icons.Outlined.Newspaper,
                                contentDescription = "News"
                            )
                        },
                        label = { Text("News") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen()
            }

            composable(Screen.HR.route) {
                HRScreen(
                    currentUser = currentUser,
                    leaveViewModel = leaveViewModel,
                    payrollViewModel = payrollViewModel,
                    onApplyLeave = {
                        navController.navigate(Screen.LeaveForm.route)
                    }
                )
            }

            composable(Screen.LeaveForm.route) {
                LeaveFormScreen(
                    employeeId = currentUser.userId,
                    leaveViewModel = leaveViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.News.route) {
                NewsFeedScreen(
                    currentUser = currentUser,
                    newsViewModel = newsViewModel,
                    onCreateNews = {
                        navController.navigate(Screen.CreateNews.route)
                    },
                    onNewsDetail = { postId ->
                        navController.navigate(Screen.NewsDetail.createRoute(postId))
                    }
                )
            }

            composable(Screen.CreateNews.route) {
                CreateNewsScreen(
                    authorId = currentUser.userId,
                    newsViewModel = newsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.NewsDetail.route,
                arguments = listOf(navArgument("postId") { type = NavType.IntType })
            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getInt("postId") ?: return@composable
                NewsDetailScreen(
                    postId = postId,
                    currentUser = currentUser,
                    newsViewModel = newsViewModel,
                    commentViewModel = commentViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
