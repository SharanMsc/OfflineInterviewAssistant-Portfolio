package com.nixelapps.offlineinterviewassistant.data.repository

import com.nixelapps.offlineinterviewassistant.data.local.datastore.AppPreferences
import com.nixelapps.offlineinterviewassistant.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val appPreferences: AppPreferences
) : SettingsRepository {

    override val isFirstLaunchCompleted: Flow<Boolean>
        get() = appPreferences.isFirstLaunchCompleted

    override suspend fun setFirstLaunchCompleted(completed: Boolean) {
        appPreferences.setFirstLaunchCompleted(completed)
    }

    override val appTheme: Flow<String>
        get() = appPreferences.appTheme

    override suspend fun setAppTheme(theme: String) {
        appPreferences.setAppTheme(theme)
    }
}
