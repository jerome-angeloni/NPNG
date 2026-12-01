package com.npng.app.ui.settings

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.npng.app.data.SharedPreferencesWorkoutSettingsRepository
import com.npng.app.data.WorkoutSettings
import com.npng.app.data.WorkoutSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class WorkoutSettingsViewModel(
    private val repository: WorkoutSettingsRepository,
) : ViewModel() {

    private val _settings = MutableStateFlow(repository.load())
    val settings: StateFlow<WorkoutSettings> = _settings.asStateFlow()

    fun setWorkSeconds(seconds: Int) = change {
        it.copy(workSeconds = seconds.coerceIn(WorkoutSettings.WORK_RANGE))
    }

    fun setRestSeconds(seconds: Int) = change {
        it.copy(restSeconds = seconds.coerceIn(WorkoutSettings.REST_RANGE))
    }

    private fun change(transform: (WorkoutSettings) -> WorkoutSettings) {
        _settings.update(transform)
        repository.save(_settings.value)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                WorkoutSettingsViewModel(SharedPreferencesWorkoutSettingsRepository(application))
            }
        }
    }
}
