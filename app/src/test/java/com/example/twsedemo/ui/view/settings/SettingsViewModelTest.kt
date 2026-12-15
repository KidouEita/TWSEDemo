package com.example.twsedemo.ui.view.settings

import app.cash.turbine.test
import com.example.twsedemo.MainDispatcherRule
import com.example.twsedemo.data.model.ThemeMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSettingsRepository()

    @Test
    fun `defaults to System theme mode`() = runTest {
        val viewModel = SettingsViewModel(repository)

        viewModel.themeMode.test {
            assertEquals(ThemeMode.System, awaitItem())
        }
    }

    @Test
    fun `setThemeMode stores the choice and updates the exposed state`() = runTest {
        val viewModel = SettingsViewModel(repository)

        viewModel.themeMode.test {
            assertEquals(ThemeMode.System, awaitItem())
            viewModel.setThemeMode(ThemeMode.Dark)
            assertEquals(ThemeMode.Dark, awaitItem())
        }

        assertEquals(1, repository.setThemeModeCallCount)
    }
}
