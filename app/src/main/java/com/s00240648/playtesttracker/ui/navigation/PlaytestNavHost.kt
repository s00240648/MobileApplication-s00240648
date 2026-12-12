package com.s00240648.playtesttracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.s00240648.playtesttracker.ui.bugdetail.BugDetailScreen
import com.s00240648.playtesttracker.ui.bugedit.BugEditScreen
import com.s00240648.playtesttracker.ui.camera.CameraScreen
import com.s00240648.playtesttracker.ui.projectdetail.ProjectDetailScreen
import com.s00240648.playtesttracker.ui.projects.ProjectsScreen
import com.s00240648.playtesttracker.ui.settings.SettingsScreen

object Routes {
    const val PROJECTS = "projects"
    const val PROJECT_DETAIL = "project/{projectId}"
    const val BUG_EDIT = "bugEdit/{projectId}?bugId={bugId}"
    const val BUG_DETAIL = "bug/{bugId}"
    const val CAMERA = "camera"
    const val SETTINGS = "settings"

    fun projectDetail(projectId: Long) = "project/$projectId"
    fun bugEdit(projectId: Long, bugId: Long = -1L) = "bugEdit/$projectId?bugId=$bugId"
    fun bugDetail(bugId: Long) = "bug/$bugId"
}

@Composable
fun PlaytestNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.PROJECTS,
        modifier = modifier
    ) {
        composable(Routes.PROJECTS) {
            ProjectsScreen(
                onProjectClick = { projectId ->
                    navController.navigate(Routes.projectDetail(projectId))
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(
            route = Routes.PROJECT_DETAIL,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) {
            ProjectDetailScreen(
                onBugClick = { bugId ->
                    navController.navigate(Routes.bugDetail(bugId))
                },
                onAddBug = { projectId ->
                    navController.navigate(Routes.bugEdit(projectId))
                },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(
            route = Routes.BUG_EDIT,
            arguments = listOf(
                navArgument("projectId") { type = NavType.LongType },
                navArgument("bugId") { type = NavType.LongType; defaultValue = -1L }
            )
        ) {
            BugEditScreen(
                onNavigateToCamera = {
                    navController.navigate(Routes.CAMERA)
                },
                onSaved = { navController.navigateUp() },
                onCancel = { navController.navigateUp() },
                photoPath = navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.get<String>("photoPath")
            )
        }

        composable(
            route = Routes.BUG_DETAIL,
            arguments = listOf(navArgument("bugId") { type = NavType.LongType })
        ) {
            BugDetailScreen(
                onEditClick = { bug ->
                    navController.navigate(Routes.bugEdit(bug.projectId, bug.id))
                },
                onDeleted = { navController.navigateUp() },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(Routes.CAMERA) {
            CameraScreen(
                onPhotoCaptured = { path ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("photoPath", path)
                    navController.popBackStack()
                },
                navigateBack = { navController.navigateUp() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                navigateBack = { navController.navigateUp() }
            )
        }
    }
}
