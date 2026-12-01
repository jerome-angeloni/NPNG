package com.npng.app.data

import android.content.Context
import androidx.core.content.edit

/** Timing of a training session, in seconds. */
data class WorkoutSettings(
    val workSeconds: Int = WORK_DEFAULT,
    val restSeconds: Int = REST_DEFAULT,
) {
    companion object {
        val WORK_RANGE = 10..120
        const val WORK_DEFAULT = 45

        val REST_RANGE = 5..60
        const val REST_DEFAULT = 15
    }
}

interface WorkoutSettingsRepository {
    fun load(): WorkoutSettings
    fun save(settings: WorkoutSettings)
}

/** Keeps the settings across app restarts. Out-of-range stored values are clamped on load. */
class SharedPreferencesWorkoutSettingsRepository(context: Context) : WorkoutSettingsRepository {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun load() = WorkoutSettings(
        workSeconds = preferences.getInt(KEY_WORK, WorkoutSettings.WORK_DEFAULT)
            .coerceIn(WorkoutSettings.WORK_RANGE),
        restSeconds = preferences.getInt(KEY_REST, WorkoutSettings.REST_DEFAULT)
            .coerceIn(WorkoutSettings.REST_RANGE),
    )

    override fun save(settings: WorkoutSettings) {
        preferences.edit {
            putInt(KEY_WORK, settings.workSeconds)
            putInt(KEY_REST, settings.restSeconds)
        }
    }

    private companion object {
        const val FILE_NAME = "workout_settings"
        const val KEY_WORK = "work_seconds"
        const val KEY_REST = "rest_seconds"
    }
}
