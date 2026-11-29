package com.npng.app.ui.exercises

import com.npng.app.data.Exercise
import com.npng.app.data.ExerciseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseSelectionViewModelTest {

    private val fakeRepository = object : ExerciseRepository {
        override suspend fun getAll() = listOf(
            Exercise(1, "A"),
            Exercise(2, "B"),
            Exercise(3, "C"),
        )
    }

    private lateinit var viewModel: ExerciseSelectionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = ExerciseSelectionViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `starts with nothing selected and cannot start`() {
        val state = viewModel.uiState.value
        assertEquals(3, state.exercises.size)
        assertTrue(state.selectedIds.isEmpty())
        assertFalse(state.canStart)
    }

    @Test
    fun `selection keeps the order in which exercises were selected`() {
        viewModel.toggleExercise(3)
        viewModel.toggleExercise(1)
        viewModel.toggleExercise(2)

        val state = viewModel.uiState.value
        assertEquals(listOf(3, 1, 2), state.selectedIds)
        assertEquals(listOf("C", "A", "B"), state.selectedExercises.map { it.name })
        assertTrue(state.canStart)
    }

    @Test
    fun `toggling again unselects and re-selecting appends at the end`() {
        viewModel.toggleExercise(1)
        viewModel.toggleExercise(2)
        viewModel.toggleExercise(1)
        assertEquals(listOf(2), viewModel.uiState.value.selectedIds)

        viewModel.toggleExercise(1)
        assertEquals(listOf(2, 1), viewModel.uiState.value.selectedIds)
    }

    @Test
    fun `unselecting everything disables start`() {
        viewModel.toggleExercise(1)
        viewModel.toggleExercise(1)
        assertFalse(viewModel.uiState.value.canStart)
    }
}
