package com.example.twsedemo.data.repository

import com.example.twsedemo.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/** 使用者偏好設定的單一真實來源，以 DataStore 持久化保存。 */
interface SettingsRepository {

    /** 觀察目前儲存的深色/淺色模式，預設為 [ThemeMode.System]。 */
    fun observeThemeMode(): Flow<ThemeMode>

    /** 儲存使用者選擇的深色/淺色模式。 */
    suspend fun setThemeMode(themeMode: ThemeMode)
}
