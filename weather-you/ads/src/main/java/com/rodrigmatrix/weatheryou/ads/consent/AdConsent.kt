package com.rodrigmatrix.weatheryou.ads.consent

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.ConsentStatus
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.UserProperty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * Asks for the consent that ads need in some countries, with the message set up in AdMob. No ad may be
 * requested while [canRequestAds] is false. The choice is kept by Google's library between launches.
 */
class AdConsent(
    private val context: Context,
    private val analytics: Analytics,
) {
    private val information: ConsentInformation = UserMessagingPlatform.getConsentInformation(context)
    private var isChecked = false
    private var askingActivity: WeakReference<Activity>? = null
    private var isAdMobStarted = false

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds

    /** Whether the app has to offer a way to change the choice. */
    private val _hasPrivacyOptions = MutableStateFlow(false)
    val hasPrivacyOptions: StateFlow<Boolean> = _hasPrivacyOptions

    /**
     * Checks once per launch, and shows the message when an answer is needed. Call on the main thread.
     * Asks again after a failure, or when the activity that was asking is gone.
     */
    fun request(activity: Activity) {
        if (isChecked || askingActivity?.get()?.isDestroyed == false) return
        askingActivity = WeakReference(activity)
        information.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                if (information.consentStatus == ConsentStatus.REQUIRED) {
                    showForm(activity)
                } else {
                    finish(activity, errorCode = null)
                }
            },
            { error -> finish(activity, error.errorCode) },
        )
        // An answer from an earlier launch is enough to start with.
        update()
    }

    /** Google's own "load and show" crashes when the activity is closed while the form loads. */
    private fun showForm(activity: Activity) = UserMessagingPlatform.loadConsentForm(
        activity,
        { form ->
            if (activity.isDestroyed || activity.isFinishing) {
                if (askingActivity?.get() === activity) askingActivity = null
            } else {
                form.show(activity) { error -> finish(activity, error?.errorCode) }
            }
        },
        { error -> finish(activity, error.errorCode) },
    )

    private fun finish(activity: Activity, errorCode: Int?) {
        if (errorCode == null) isChecked = true
        if (askingActivity?.get() === activity) askingActivity = null
        update(errorCode)
    }

    fun showPrivacyOptions(activity: Activity) =
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { error -> update(error?.errorCode) }

    private fun update(errorCode: Int? = null) {
        val canRequestAds = information.canRequestAds()
        if (canRequestAds) startAdMob()
        _canRequestAds.value = canRequestAds
        _hasPrivacyOptions.value =
            information.privacyOptionsRequirementStatus == PrivacyOptionsRequirementStatus.REQUIRED
        val status = when (information.consentStatus) {
            ConsentStatus.NOT_REQUIRED -> "not_required"
            ConsentStatus.OBTAINED -> "obtained"
            ConsentStatus.REQUIRED -> "required"
            else -> null
        }
        (status ?: errorCode?.let { "failed_$it" })?.let { analytics.setUserProperty(UserProperty.AD_CONSENT, it) }
    }

    private fun startAdMob() {
        if (isAdMobStarted) return
        isAdMobStarted = true
        CoroutineScope(Dispatchers.IO).launch { MobileAds.initialize(context) }
    }
}
