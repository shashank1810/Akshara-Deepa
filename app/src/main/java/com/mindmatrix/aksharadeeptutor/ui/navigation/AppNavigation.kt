package com.mindmatrix.aksharadeeptutor.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.aksharadeeptutor.di.AppContainer
import com.mindmatrix.aksharadeeptutor.ui.screens.analytics.AnalyticsScreen
import com.mindmatrix.aksharadeeptutor.ui.screens.analytics.AnalyticsViewModel
import com.mindmatrix.aksharadeeptutor.ui.screens.quiz.QuizScreen
import com.mindmatrix.aksharadeeptutor.ui.screens.quiz.QuizViewModel
import com.mindmatrix.aksharadeeptutor.ui.screens.syllabus.SyllabusScreen
import com.mindmatrix.aksharadeeptutor.ui.screens.syllabus.SyllabusViewModel

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Syllabus : Screen(
        route = "syllabus",
        title = "Syllabus",
        selectedIcon = Icons.Filled.LibraryBooks,
        unselectedIcon = Icons.Outlined.LibraryBooks
    )
    data object Quiz : Screen(
        route = "quiz",
        title = "Quiz",
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz
    )
    data object Analytics : Screen(
        route = "analytics",
        title = "Analytics",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    )
}

private val bottomNavItems = listOf(Screen.Syllabus, Screen.Quiz, Screen.Analytics)

@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()

    // Shared ViewModels scoped to the navigation graph
    val quizViewModel: QuizViewModel = viewModel(
        factory = QuizViewModel.Factory(container.quizRepository)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = { Text(screen.title) },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Syllabus.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Syllabus.route) {
                val syllabusViewModel: SyllabusViewModel = viewModel(
                    factory = SyllabusViewModel.Factory(container.syllabusRepository)
                )
                SyllabusScreen(
                    viewModel = syllabusViewModel,
                    onStartQuiz = { chapterId, subjectId, chapterName ->
                        quizViewModel.startQuiz(chapterId, subjectId, chapterName)
                        navController.navigate(Screen.Quiz.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Quiz.route) {
                QuizScreen(
                    viewModel = quizViewModel,
                    onBack = {
                        navController.navigate(Screen.Syllabus.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Analytics.route) {
                val analyticsViewModel: AnalyticsViewModel = viewModel(
                    factory = AnalyticsViewModel.Factory(container.analyticsRepository)
                )
                AnalyticsScreen(viewModel = analyticsViewModel)
            }
        }
    }
}
