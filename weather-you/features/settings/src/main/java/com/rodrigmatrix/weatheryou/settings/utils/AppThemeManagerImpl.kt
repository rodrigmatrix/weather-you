package com.rodrigmatrix.weatheryou.settings.utils

import androidx.appcompat.app.AppCompatDelegate.*
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class AppThemeManagerImpl(
    private val getAppSettingsUseCase: GetAppSettingsUseCase,
    private val coroutineDispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AppThemeManager {

    override suspend fun setAppTheme(enableFollowSystem: Boolean) {
        val preference = withContext(ioDispatcher) {
            getAppSettingsUseCase().firstOrNull()?.appThemePreference
        }
        val targetNightMode = when (preference) {
            AppThemePreference.DARK -> MODE_NIGHT_YES
            AppThemePreference.LIGHT -> MODE_NIGHT_NO
            else -> if (enableFollowSystem) {
                MODE_NIGHT_FOLLOW_SYSTEM
            } else {
                MODE_NIGHT_YES
            }
        }
        withContext(coroutineDispatcher) {
            if (getDefaultNightMode() != targetNightMode) {
                setDefaultNightMode(targetNightMode)
            }
        }
    }
}