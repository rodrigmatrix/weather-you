package com.rodrigmatrix.weatheryou.data.analytics

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.os.bundleOf
import com.google.firebase.analytics.FirebaseAnalytics
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.analytics.UserProperty
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val MAX_PARAM_LENGTH = 100
private const val MAX_USER_PROPERTY_LENGTH = 36
private const val TABLET_WIDTH_DP = 600

class FirebaseAnalyticsLogger(
    private val firebaseAnalytics: FirebaseAnalytics,
    context: Context,
) : Analytics {

    init {
        // The phone, TV and watch apps share one app in Firebase, so nothing else tells them apart.
        setUserProperty(UserProperty.FORM_FACTOR, context.formFactor())
    }

    override fun log(event: String, vararg params: Pair<String, Any?>) {
        val values = params.mapNotNull { (name, value) -> value?.let { name to it.toParamValue() } }
        firebaseAnalytics.logEvent(event, bundleOf(*values.toTypedArray()))
    }

    override fun logError(event: String, error: Throwable, vararg params: Pair<String, Any?>) =
        log(event, AnalyticsParam.REASON to error.analyticsReason(), *params)

    override fun setUserProperty(name: String, value: Any) {
        firebaseAnalytics.setUserProperty(name, value.toParamValue().toString().take(MAX_USER_PROPERTY_LENGTH))
    }
}

/** Firebase only takes text, whole numbers and decimals. It drops anything else, booleans too. */
internal fun Any.toParamValue(): Any = when (this) {
    is Int -> toLong()
    is Long, is Double -> this
    is Float -> toDouble()
    is Enum<*> -> name.toSnakeCase()
    else -> toString().take(MAX_PARAM_LENGTH)
}

internal fun String.toSnakeCase(): String =
    replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), "_").lowercase()

/** A few fixed words, because messages can contain addresses and coordinates. */
internal fun Throwable.analyticsReason(): String {
    val causes = generateSequence(this) { it.cause }.take(5).toList()
    return causes.firstNotNullOfOrNull { error ->
        when (error) {
            is HttpException -> "http_${error.code()}"
            is UnknownHostException, is ConnectException -> "offline"
            is SocketTimeoutException -> "timeout"
            is SerializationException -> "bad_response"
            is SecurityException -> "no_permission"
            else -> null
        }
    } ?: if (causes.any { it is IOException }) "network" else "other"
}

private fun Context.formFactor(): String = when {
    packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH) -> "watch"
    packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) -> "tv"
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
        packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE) -> "foldable"
    resources.configuration.smallestScreenWidthDp >= TABLET_WIDTH_DP -> "tablet"
    else -> "phone"
}
