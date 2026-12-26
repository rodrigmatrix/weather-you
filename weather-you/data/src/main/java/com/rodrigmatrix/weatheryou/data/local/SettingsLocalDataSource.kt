package com.rodrigmatrix.weatheryou.data.local

import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.domain.model.PremiumPlanTier
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SettingsLocalDataSource {

    fun getAppSettings(): Flow<AppSettings>

    fun setAppSettings(settings: AppSettings): Flow<Unit>

    fun getIsPremiumUser(): Flow<Boolean>

    fun setIsPremiumUser(premium: Boolean): Flow<Unit>

    fun getPremiumPlanTier(): Flow<PremiumPlanTier> = getIsPremiumUser().map { isPremium ->
        if (isPremium) PremiumPlanTier.LIFETIME else PremiumPlanTier.FREE
    }

    fun setPremiumPlanTier(tier: PremiumPlanTier): Flow<Unit> = setIsPremiumUser(tier.isPremium)
}