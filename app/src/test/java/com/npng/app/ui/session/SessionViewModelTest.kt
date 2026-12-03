package com.npng.app.ui.session

import com.npng.app.data.Exercise
import com.npng.app.data.WorkoutSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val scheduler = TestCoroutineScheduler()
    private val a = Exercise(1, "A")
    private val b = Exercise(2, "B")
    private val c = Exercise(3, "C")

    // Workout 10 s, rest 5 s keeps the arithmetic easy to read.
    private val settings = WorkoutSettings(workSeconds = 10, restSeconds = 5)

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun session(
        exercises: List<Exercise> = listOf(a, b),
        random: Random = Random.Default,
    ) = SessionViewModel(exercises, settings, random).also { scheduler.runCurrent() }

    private fun advanceSeconds(seconds: Int) = repeat(seconds) {
        scheduler.advanceTimeBy(1_000)
        scheduler.runCurrent()
    }

    private fun SessionViewModel.state() = uiState.value

    @Test
    fun `starts with a 5 second get ready phase`() {
        val state = session().state()

        assertEquals(SessionPhase.Start, state.phase)
        assertEquals(5, state.remainingSeconds)
        assertFalse(state.isPaused)
    }

    @Test
    fun `countdown goes down one second at a time`() {
        val viewModel = session()

        advanceSeconds(1)
        assertEquals(4, viewModel.state().remainingSeconds)
        advanceSeconds(3)
        assertEquals(1, viewModel.state().remainingSeconds)
    }

    @Test
    fun `phases follow start workout rest workout finish`() {
        val viewModel = session()

        advanceSeconds(5)
        assertEquals(SessionPhase.Workout(0), viewModel.state().phase)
        assertEquals(10, viewModel.state().remainingSeconds)
        assertEquals(a, viewModel.state().currentExercise)

        advanceSeconds(10)
        assertEquals(SessionPhase.Rest(1), viewModel.state().phase)
        assertEquals(5, viewModel.state().remainingSeconds)

        advanceSeconds(5)
        assertEquals(SessionPhase.Workout(1), viewModel.state().phase)
        assertEquals(10, viewModel.state().remainingSeconds)
        assertEquals(b, viewModel.state().currentExercise)

        advanceSeconds(10)
        assertEquals(SessionPhase.Finish, viewModel.state().phase)
    }

    @Test
    fun `there is no rest after the last workout and total time is 5 + n x work + (n - 1) x rest`() {
        val viewModel = session(listOf(a, b, c))
        val totalSeconds = 5 + 3 * 10 + 2 * 5

        advanceSeconds(totalSeconds - 1)
        assertEquals(SessionPhase.Workout(2), viewModel.state().phase)
        assertEquals(1, viewModel.state().remainingSeconds)

        advanceSeconds(1)
        assertEquals(SessionPhase.Finish, viewModel.state().phase)
    }

    @Test
    fun `finish stays until the user leaves`() {
        val viewModel = session()
        advanceSeconds(5 + 10 + 5 + 10)

        advanceSeconds(600)

        assertEquals(SessionPhase.Finish, viewModel.state().phase)
        assertEquals(0, viewModel.state().remainingSeconds)
    }

    @Test
    fun `a single exercise goes start workout finish`() {
        val viewModel = session(listOf(a))

        advanceSeconds(5)
        assertEquals(SessionPhase.Workout(0), viewModel.state().phase)
        advanceSeconds(10)
        assertEquals(SessionPhase.Finish, viewModel.state().phase)
    }

    @Test
    fun `an empty selection goes straight to finish`() {
        val state = session(emptyList()).state()

        assertEquals(SessionPhase.Finish, state.phase)
        assertTrue(state.exercises.isEmpty())
    }

    @Test
    fun `pause freezes the countdown and resume continues from it`() {
        val viewModel = session()
        advanceSeconds(2)

        viewModel.pause()
        advanceSeconds(60)
        assertTrue(viewModel.state().isPaused)
        assertEquals(SessionPhase.Start, viewModel.state().phase)
        assertEquals(3, viewModel.state().remainingSeconds)

        viewModel.resume()
        assertFalse(viewModel.state().isPaused)
        advanceSeconds(3)
        assertEquals(SessionPhase.Workout(0), viewModel.state().phase)
    }

    @Test
    fun `pause also freezes workout and rest`() {
        val viewModel = session()
        advanceSeconds(5 + 4)
        viewModel.pause()
        advanceSeconds(30)
        assertEquals(SessionPhase.Workout(0), viewModel.state().phase)
        assertEquals(6, viewModel.state().remainingSeconds)

        viewModel.resume()
        advanceSeconds(6)
        assertEquals(SessionPhase.Rest(1), viewModel.state().phase)
        viewModel.pause()
        advanceSeconds(30)
        assertEquals(SessionPhase.Rest(1), viewModel.state().phase)
        assertEquals(5, viewModel.state().remainingSeconds)
    }

    @Test
    fun `resuming twice or without pausing does not speed the timer up`() {
        val viewModel = session()
        viewModel.resume()
        viewModel.pause()
        viewModel.resume()
        viewModel.resume()

        advanceSeconds(2)

        assertEquals(3, viewModel.state().remainingSeconds)
    }

    @Test
    fun `pause and resume do nothing once finished`() {
        val viewModel = session(emptyList())

        viewModel.pause()

        assertFalse(viewModel.state().isPaused)
        assertEquals(SessionPhase.Finish, viewModel.state().phase)
    }

    @Test
    fun `upcoming exercise follows the phase`() {
        val viewModel = session()
        assertEquals(a, viewModel.state().upcomingExercise)

        advanceSeconds(5)
        assertEquals(b, viewModel.state().upcomingExercise)

        advanceSeconds(10)
        assertEquals(b, viewModel.state().upcomingExercise)

        advanceSeconds(5 + 10)
        assertNull(viewModel.state().upcomingExercise)
    }

    @Test
    fun `exercises keep the order chosen by the user`() {
        val viewModel = session(listOf(c, a, b))

        assertEquals(listOf(c, a, b), viewModel.state().exercises)
        advanceSeconds(5)
        assertEquals(c, viewModel.state().currentExercise)
    }

    @Test
    fun `the motivational message index is drawn once, within range, when the session finishes`() {
        val viewModel = session(random = Random(42))
        assertEquals(0, viewModel.state().messageIndex)

        advanceSeconds(5 + 10 + 5 + 10)
        val expected = Random(42).nextInt(SessionViewModel.MESSAGE_COUNT)
        assertEquals(expected, viewModel.state().messageIndex)
        assertTrue(viewModel.state().messageIndex in 0 until SessionViewModel.MESSAGE_COUNT)

        advanceSeconds(30)
        assertEquals(expected, viewModel.state().messageIndex)
    }
}
