package com.rodrigmatrix.weatheryou.ads.di

import com.rodrigmatrix.weatheryou.ads.consent.AdConsent
import com.rodrigmatrix.weatheryou.ads.manager.AdsManager
import com.rodrigmatrix.weatheryou.ads.manager.AdsManagerImpl
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.loadKoinModules
import org.koin.dsl.module

object WeatherYouAdsModule {

    fun loadModules() {
        loadKoinModules(listOf(adsModule))
    }

    private val adsModule = module {
        single { AdConsent(context = androidContext(), analytics = get()) }
        factory<AdsManager> {
            AdsManagerImpl(
                remoteConfigRepository = get(),
                settingsRepository = get(),
                analytics = get(),
                adConsent = get(),
            )
        }
    }
}