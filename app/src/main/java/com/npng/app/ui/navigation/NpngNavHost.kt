package com.npng.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.npng.app.ui.exercises.ExerciseSelectionScreen
import com.npng.app.ui.exercises.ExerciseSelectionViewModel
import com.npng.app.ui.session.SessionScreen
import com.npng.app.ui.session.SessionViewModel
import com.npng.app.ui.settings.WorkoutSettingsScreen
import com.npng.app.ui.settings.WorkoutSettingsViewModel
import com.npng.app.ui.splash.SplashScreen

object Routes {
    const val SPLASH = "splash"
    const val EXERCISE_SELECTION = "exercise_selection"
    const val WORKOUT_SETTINGS = "workout_settings"
    const val SESSION = "session"
}

@Composable
fun NpngNavHost() {
    val navController = rememberNavController()

    // Created here (activity scope) so the state is shared by all the screens that need it.
    val selectionViewModel: ExerciseSelectionViewModel =
        viewModel(factory = ExerciseSelectionViewModel.Factory)
    val uiState by selectionViewModel.uiState.collectAsStateWithLifecycle()

    val settingsViewModel: WorkoutSettingsViewModel =
        viewModel(factory = WorkoutSettingsViewModel.Factory)
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.EXERCISE_SELECTION) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.EXERCISE_SELECTION) {
            ExerciseSelectionScreen(
                uiState = uiState,
                onToggleExercise = selectionViewModel::toggleExercise,
                onNext = { navController.navigate(Routes.WORKOUT_SETTINGS) },
            )
        }
        composable(Routes.WORKOUT_SETTINGS) {
            WorkoutSettingsScreen(
                settings = settings,
                onWorkSecondsChange = settingsViewModel::setWorkSeconds,
                onRestSecondsChange = settingsViewModel::setRestSeconds,
                onGo = { navController.navigate(Routes.SESSION) },
            )
        }
        composable(Routes.SESSION) {
            // Scoped to this back stack entry: a new session starts every time the screen is
            // opened, with the exercises and timings as they are at that moment.
            val sessionViewModel: SessionViewModel = viewModel(
                factory = SessionViewModel.factory(uiState.selectedExercises, settings),
            )
            val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
            SessionScreen(
                state = sessionState,
                onPause = sessionViewModel::pause,
                onResume = sessionViewModel::resume,
                onQuit = { navController.popBackStack() },
                onFinishedExit = {
                    navController.popBackStack(Routes.EXERCISE_SELECTION, inclusive = false)
                },
            )
        }
    }
}
