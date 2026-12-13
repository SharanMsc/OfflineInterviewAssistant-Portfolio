package com.nixelapps.offlineinterviewassistant.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val isFirstLaunchCompleted: Flow<Boolean>
    suspend fun setFirstLaunchCompleted(completed: Boolean)
    val appTheme: Flow<String>
    suspend fun setAppTheme(theme: String)
}
