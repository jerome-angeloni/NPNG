package com.npng.app.ui.settings

import com.npng.app.data.WorkoutSettings
import com.npng.app.data.WorkoutSettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutSettingsViewModelTest {

    private class FakeRepository(var stored: WorkoutSettings = WorkoutSettings()) :
        WorkoutSettingsRepository {
        override fun load() = stored
        override fun save(settings: WorkoutSettings) {
            stored = settings
        }
    }

    @Test
    fun `defaults are 45 s of work and 15 s of rest`() {
        val viewModel = WorkoutSettingsViewModel(FakeRepository())

        assertEquals(45, viewModel.settings.value.workSeconds)
        assertEquals(15, viewModel.settings.value.restSeconds)
    }

    @Test
    fun `starts from the values saved previously`() {
        val viewModel = WorkoutSettingsViewModel(FakeRepository(WorkoutSettings(90, 30)))

        assertEquals(WorkoutSettings(90, 30), viewModel.settings.value)
    }

    @Test
    fun `changes are kept and saved`() {
        val repository = FakeRepository()
        val viewModel = WorkoutSettingsViewModel(repository)

        viewModel.setWorkSeconds(60)
        viewModel.setRestSeconds(20)

        assertEquals(WorkoutSettings(60, 20), viewModel.settings.value)
        assertEquals(WorkoutSettings(60, 20), repository.stored)
    }

    @Test
    fun `values are limited to their allowed range`() {
        val viewModel = WorkoutSettingsViewModel(FakeRepository())

        viewModel.setWorkSeconds(5)
        viewModel.setRestSeconds(1)
        assertEquals(WorkoutSettings(10, 5), viewModel.settings.value)

        viewModel.setWorkSeconds(500)
        viewModel.setRestSeconds(500)
        assertEquals(WorkoutSettings(120, 60), viewModel.settings.value)
    }
}
