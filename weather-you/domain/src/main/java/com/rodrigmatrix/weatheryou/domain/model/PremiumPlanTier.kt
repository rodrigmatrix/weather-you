package com.rodrigmatrix.weatheryou.domain.model

enum class PremiumPlanTier(val defaultLocationLimit: Int) {
    FREE(4),
    LIFETIME(10),
    SUBSCRIPTION(20);

    val isPremium: Boolean get() = this != FREE
}

enum class PaywallOfferVariant(val remoteValue: String) {
    SUBSCRIPTION("subscription"),
    ONE_TIME("one_time");

    companion object {
        fun fromRemoteConfig(raw: String?): PaywallOfferVariant {
            return when (raw?.trim()?.lowercase()) {
                "one_time", "lifetime", "inapp" -> ONE_TIME
                else -> SUBSCRIPTION
            }
        }
    }
}
