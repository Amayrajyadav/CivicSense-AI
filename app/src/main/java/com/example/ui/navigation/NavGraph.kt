package com.example.ui.navigation

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.report.ReportViewModel
import com.example.ui.screens.*

@Composable
fun CivicNavigation(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate("onboarding") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        composable("onboarding") {
            OnboardingScreen(
                onNavigateToAuth = {
                    navController.navigate("auth") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("auth") {
            AuthenticationScreen(
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                },
                onReportIssue = {
                    navController.navigate("report_issue")
                },
                onViewIssue = { id ->
                    navController.navigate("issue_details/$id")
                }
            )
        }

        composable("community_feed") {
            CommunityFeedScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                },
                onViewIssue = { id ->
                    navController.navigate("issue_details/$id")
                }
            )
        }

        composable("map") {
            MapScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                },
                onViewIssue = { id ->
                    navController.navigate("issue_details/$id")
                }
            )
        }

        composable("notifications") {
            NotificationsScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        navigation(startDestination = "report_issue", route = "report_flow") {
            composable("report_issue") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("report_flow")
                }
                val reportViewModel: ReportViewModel = viewModel(parentEntry)
                ReportIssueScreen(
                    viewModel = reportViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onStartCapture = {
                        navController.navigate("media_capture")
                    }
                )
            }

            composable("media_capture") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("report_flow")
                }
                val reportViewModel: ReportViewModel = viewModel(parentEntry)
                MediaCaptureScreen(
                    viewModel = reportViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onAnalyze = {
                        navController.navigate("gemini_analysis")
                    }
                )
            }

            composable("gemini_analysis") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("report_flow")
                }
                val reportViewModel: ReportViewModel = viewModel(parentEntry)
                GeminiAnalysisScreen(
                    viewModel = reportViewModel,
                    onAnalysisComplete = {
                        navController.navigate("ai_summary") {
                            popUpTo("media_capture") { inclusive = true }
                        }
                    }
                )
            }

            composable("ai_summary") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("report_flow")
                }
                val reportViewModel: ReportViewModel = viewModel(parentEntry)
                AiSummaryScreen(
                    viewModel = reportViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onSubmit = {
                        navController.navigate("submission_success") {
                            popUpTo("report_issue") { inclusive = true }
                        }
                    }
                )
            }

            composable("submission_success") { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("report_flow")
                }
                val reportViewModel: ReportViewModel = viewModel(parentEntry)
                SubmissionSuccessScreen(
                    viewModel = reportViewModel,
                    onNavigateHome = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = false }
                        }
                    },
                    onViewLiveDetails = {
                        navController.navigate("issue_details/1") {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                )
            }
        }

        composable(
            route = "issue_details/{issueId}",
            arguments = listOf(navArgument("issueId") { type = NavType.StringType })
        ) { backStackEntry ->
            val issueId = backStackEntry.arguments?.getString("issueId") ?: "1"
            IssueDetailsScreen(
                issueId = issueId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
