package com.example.twsedemo.ui.view.settings

import com.example.twsedemo.data.model.ThemeMode
import com.example.twsedemo.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository : SettingsRepository {

    private val themeModeFlow = MutableStateFlow(ThemeMode.System)

    var setThemeModeCallCount = 0
        private set

    override fun observeThemeMode(): Flow<ThemeMode> = themeModeFlow

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        setThemeModeCallCount++
        themeModeFlow.value = themeMode
    }
}
