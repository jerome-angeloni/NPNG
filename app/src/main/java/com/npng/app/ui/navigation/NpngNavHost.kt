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
import com.npng.app.ui.splash.SplashScreen
import com.npng.app.ui.workout.SelectedExercisesScreen

object Routes {
    const val SPLASH = "splash"
    const val EXERCISE_SELECTION = "exercise_selection"
    const val SELECTED_EXERCISES = "selected_exercises"
}

@Composable
fun NpngNavHost() {
    val navController = rememberNavController()

    // Created here (activity scope) so the selection is shared by screens 2 and 3.
    val selectionViewModel: ExerciseSelectionViewModel =
        viewModel(factory = ExerciseSelectionViewModel.Factory)
    val uiState by selectionViewModel.uiState.collectAsStateWithLifecycle()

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
                onGo = { navController.navigate(Routes.SELECTED_EXERCISES) },
            )
        }
        composable(Routes.SELECTED_EXERCISES) {
            SelectedExercisesScreen(exercises = uiState.selectedExercises)
        }
    }
}
