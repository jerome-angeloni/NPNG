package com.npng.app.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.npng.app.data.Exercise
import com.npng.app.data.ExerciseRepository
import com.npng.app.data.InMemoryExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExerciseSelectionUiState(
    val exercises: List<Exercise> = emptyList(),
    /** Exercise IDs in the order the user selected them. */
    val selectedIds: List<Int> = emptyList(),
) {
    private val byId: Map<Int, Exercise> = exercises.associateBy { it.id }

    val canStart: Boolean get() = selectedIds.isNotEmpty()

    /** Selected exercises, in selection order. */
    val selectedExercises: List<Exercise> get() = selectedIds.mapNotNull { byId[it] }
}

class ExerciseSelectionViewModel(
    private val repository: ExerciseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseSelectionUiState())
    val uiState: StateFlow<ExerciseSelectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val exercises = repository.getAll()
            _uiState.update { it.copy(exercises = exercises) }
        }
    }

    fun toggleExercise(id: Int) {
        _uiState.update { state ->
            val newSelection =
                if (id in state.selectedIds) state.selectedIds - id else state.selectedIds + id
            state.copy(selectedIds = newSelection)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ExerciseSelectionViewModel(InMemoryExerciseRepository()) }
        }
    }
}
