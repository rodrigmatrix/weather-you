package com.rodrigmatrix.weatheryou.domain.analytics

/**
 * Sends what people do in the app. Names come from [AnalyticsEvent], [AnalyticsParam] and
 * [UserProperty], and `ANALYTICS.md` explains each of them.
 *
 * Never send a city name, search text, coordinates or an error message: they can tell who or where
 * someone is.
 */
interface Analytics {

    /** Values can be text, whole numbers, decimals, booleans or enums. Null ones are left out. */
    fun log(event: String, vararg params: Pair<String, Any?>)

    /** Logs [event] with a short [AnalyticsParam.REASON] instead of the message of [error]. */
    fun logError(event: String, error: Throwable, vararg params: Pair<String, Any?>)

    fun setUserProperty(name: String, value: Any)
}

fun Analytics.logScreen(name: String) = log(AnalyticsEvent.SCREEN_VIEW, AnalyticsParam.SCREEN_NAME to name)
