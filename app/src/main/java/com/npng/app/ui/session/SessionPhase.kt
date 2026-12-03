package com.npng.app.ui.session

sealed interface SessionPhase {
    /** "Get ready!" countdown before the first workout. */
    data object Start : SessionPhase

    /** Exercise number [index] (0-based) of the selection is being performed. */
    data class Workout(val index: Int) : SessionPhase

    /** Rest between two workouts; [nextIndex] is the exercise that comes next. */
    data class Rest(val nextIndex: Int) : SessionPhase

    /** Session over. No timer: stays until the user leaves. */
    data object Finish : SessionPhase
}
