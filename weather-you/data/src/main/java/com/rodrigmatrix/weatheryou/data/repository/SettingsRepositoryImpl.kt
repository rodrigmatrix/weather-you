package com.rodrigmatrix.weatheryou.data.repository

import com.rodrigmatrix.weatheryou.data.analytics.CARD_ORDER
import com.rodrigmatrix.weatheryou.data.analytics.RepeatLimiter
import com.rodrigmatrix.weatheryou.data.analytics.settingChanges
import com.rodrigmatrix.weatheryou.data.local.SettingsLocalDataSource
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach

// Dragging a card saves the order each time it passes another one. Outside the class because each
// user of the repository can get its own instance.
private val cardOrderLimiter = RepeatLimiter(intervalMillis = 30_000L)

class SettingsRepositoryImpl(
    private val settingsLocalDataSource: SettingsLocalDataSource,
    private val analytics: Analytics,
) : SettingsRepository {

    override fun getAppSettings(): Flow<AppSettings> {
        return settingsLocalDataSource.getAppSettings()
    }

    override fun setAppSettings(settings: AppSettings): Flow<Unit> {
        return flow {
            val oldSettings = settingsLocalDataSource.getAppSettings().first()
            emitAll(
                // Before the value goes on, as whoever waits for it may stop listening right there.
                settingsLocalDataSource.setAppSettings(settings).onEach { logChanges(oldSettings, settings) },
            )
        }
    }

    override fun getIsPremiumUser(): Flow<Boolean> {
        return settingsLocalDataSource.getIsPremiumUser()
    }

    override fun setIsPremiumUser(premium: Boolean): Flow<Unit> {
        return settingsLocalDataSource.setIsPremiumUser(premium)
    }

    override fun getPremiumPlanTier(): Flow<PremiumPlanTier> {
        return settingsLocalDataSource.getPremiumPlanTier()
    }

    override fun setPremiumPlanTier(tier: PremiumPlanTier): Flow<Unit> {
        return settingsLocalDataSource.setPremiumPlanTier(tier)
    }

    private fun logChanges(old: AppSettings, new: AppSettings) = settingChanges(old, new).forEach { (setting, value) ->
        if (setting == CARD_ORDER && !cardOrderLimiter.allows(CARD_ORDER)) return@forEach
        analytics.log(
            AnalyticsEvent.SETTING_CHANGED,
            AnalyticsParam.SETTING to setting,
            AnalyticsParam.SETTING_VALUE to value,
        )
    }
}