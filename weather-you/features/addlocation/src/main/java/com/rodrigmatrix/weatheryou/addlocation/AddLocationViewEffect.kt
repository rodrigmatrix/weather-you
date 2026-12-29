package com.rodrigmatrix.weatheryou.addlocation

import androidx.annotation.StringRes

sealed class AddLocationViewEffect : com.rodrigmatrix.weatheryou.core.viewmodel.ViewEffect {

    data class ShowError(@StringRes val string: Int) : AddLocationViewEffect()

    data class ShowErrorString(val string: String) : AddLocationViewEffect()

    /** The free saved-location limit is full; surface the WeatherYou Plus upgrade screen. */
    data class LocationLimitReached(val limit: Int) : AddLocationViewEffect()

    /** Carries the place that was saved, so the app can open its weather. */
    data class LocationAdded(val latitude: Double, val longitude: Double) : AddLocationViewEffect()

    object RequestInAppReview : AddLocationViewEffect()
}
