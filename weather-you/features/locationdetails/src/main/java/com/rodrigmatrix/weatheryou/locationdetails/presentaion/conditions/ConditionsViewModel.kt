package com.rodrigmatrix.weatheryou.locationdetails.presentaion.conditions

import androidx.lifecycle.ViewModel
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherDay
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.severityLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class ConditionsViewModel(private val analytics: Analytics) : ViewModel() {

    private val _viewState = MutableStateFlow(ConditionsViewState())
    val viewState: StateFlow<ConditionsViewState> = _viewState

    fun hideConditions() {
        _viewState.value = _viewState.value.copy(
            weatherLocation = null,
            day = null,
            temperatureType = TemperatureType.Actual,
        )
    }

    fun setConditions(
        weatherLocation: WeatherLocation,
        day: WeatherDay,
        type: ConditionType? = null,
        temperatureType: TemperatureType? = null,
    ) {
        val isOpening = _viewState.value.weatherLocation == null
        _viewState.value = _viewState.value.copy(
            weatherLocation = weatherLocation,
            day = day,
            isCurrentDay = weatherLocation.days.indexOf(day) == 0,
            type = type ?: _viewState.value.type,
            temperatureType = temperatureType ?: _viewState.value.temperatureType,
        )
        if (isOpening) logMetricViewed()
    }

    fun onTypeChange(type: ConditionType) {
        if (type == _viewState.value.type) return
        _viewState.update { viewState ->
            viewState.copy(
                type = type,
            )
        }
        logMetricViewed()
    }

    fun onAlertsOpened(alerts: List<WeatherAlert>) {
        val worst = alerts.maxByOrNull { it.severityLevel } ?: return
        analytics.log(AnalyticsEvent.WEATHER_ALERT_VIEWED, AnalyticsParam.SEVERITY to worst.severityLevel)
    }

    private fun logMetricViewed() =
        analytics.log(AnalyticsEvent.WEATHER_METRIC_VIEWED, AnalyticsParam.METRIC to _viewState.value.type)

    fun onTemperatureTypeChange(temperatureType: TemperatureType) {
        _viewState.value = _viewState.value.copy(
            temperatureType = temperatureType,
        )
    }
}