package com.npng.app.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.npng.app.data.Exercise
import com.npng.app.data.WorkoutSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SessionUiState(
    val exercises: List<Exercise>,
    val workSeconds: Int,
    val restSeconds: Int,
    val phase: SessionPhase,
    /** Seconds left in the current phase; 0 on [SessionPhase.Finish]. */
    val remainingSeconds: Int,
    val isPaused: Boolean = false,
    /** Which motivational sentence to show on the finish screen (see `motivational_messages`). */
    val messageIndex: Int = 0,
) {
    val total: Int get() = exercises.size

    val currentExercise: Exercise?
        get() = (phase as? SessionPhase.Workout)?.let { exercises.getOrNull(it.index) }

    /** The exercise that follows the current moment of the session, or null if there is none. */
    val upcomingExercise: Exercise?
        get() = when (val p = phase) {
            SessionPhase.Start -> exercises.firstOrNull()
            is SessionPhase.Workout -> exercises.getOrNull(p.index + 1)
            is SessionPhase.Rest -> exercises.getOrNull(p.nextIndex)
            SessionPhase.Finish -> null
        }
}

/**
 * Runs a training session: start -> (workout -> rest)* -> last workout -> finish.
 *
 * The exercises and timings are copied when the ViewModel is created, so changes made
 * elsewhere cannot alter a session in progress. The timer ticks once per second and
 * starts immediately; [pause] freezes the whole machine and [resume] restarts it.
 */
class SessionViewModel(
    exercises: List<Exercise>,
    settings: WorkoutSettings,
    private val random: Random = Random.Default,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SessionUiState(
            exercises = exercises.toList(),
            workSeconds = settings.workSeconds,
            restSeconds = settings.restSeconds,
            phase = SessionPhase.Start,
            remainingSeconds = START_SECONDS,
        ).let { if (it.exercises.isEmpty()) it.finished() else it },
    )
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        if (_uiState.value.phase != SessionPhase.Finish) startTimer()
    }

    fun pause() {
        val state = _uiState.value
        if (state.phase == SessionPhase.Finish) return
        timerJob?.cancel()
        _uiState.value = state.copy(isPaused = true)
    }

    fun resume() {
        val state = _uiState.value
        if (state.phase == SessionPhase.Finish || !state.isPaused) return
        _uiState.value = state.copy(isPaused = false)
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive && _uiState.value.phase != SessionPhase.Finish) {
                delay(TICK_MILLIS)
                tick()
            }
        }
    }

    private fun tick() {
        val state = _uiState.value
        _uiState.value =
            if (state.remainingSeconds > 1) state.copy(remainingSeconds = state.remainingSeconds - 1)
            else state.next()
    }

    private fun SessionUiState.next(): SessionUiState = when (val p = phase) {
        SessionPhase.Start -> enter(SessionPhase.Workout(0))
        is SessionPhase.Workout ->
            if (p.index >= exercises.lastIndex) finished() else enter(SessionPhase.Rest(p.index + 1))
        is SessionPhase.Rest -> enter(SessionPhase.Workout(p.nextIndex))
        SessionPhase.Finish -> this
    }

    private fun SessionUiState.enter(newPhase: SessionPhase) = copy(
        phase = newPhase,
        remainingSeconds = when (newPhase) {
            SessionPhase.Start -> START_SECONDS
            is SessionPhase.Workout -> workSeconds
            is SessionPhase.Rest -> restSeconds
            SessionPhase.Finish -> 0
        },
    )

    private fun SessionUiState.finished() = copy(
        phase = SessionPhase.Finish,
        remainingSeconds = 0,
        isPaused = false,
        messageIndex = random.nextInt(MESSAGE_COUNT),
    )

    companion object {
        /** Length of the "Get ready!" phase. */
        const val START_SECONDS = 5

        /** Number of sentences in the `motivational_messages` string array. */
        const val MESSAGE_COUNT = 9

        private const val TICK_MILLIS = 1_000L

        fun factory(exercises: List<Exercise>, settings: WorkoutSettings) = viewModelFactory {
            initializer { SessionViewModel(exercises, settings) }
        }
    }
}
