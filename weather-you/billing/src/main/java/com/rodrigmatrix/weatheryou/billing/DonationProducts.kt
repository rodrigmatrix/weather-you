package com.rodrigmatrix.weatheryou.billing

/** Create matching subscription and one-time non-consumable products in the Google Play Console. */
object DonationProducts {
    const val SUPPORTER = "donation_supporter"
    const val FRIEND = "donation_friend"
    const val PATRON = "donation_patron"
    val all = listOf(SUPPORTER, FRIEND, PATRON)

    const val PLUS_SUBSCRIPTION = "weatheryou_plus"
    const val BASE_PLAN_MONTHLY = "monthly"
    const val BASE_PLAN_YEARLY = "yearly"
    const val OFFER_TRIAL_7D = "free-trial-7d"
    const val PLUS_LIFETIME = "weatheryou_plus_lifetime"

    val allInAppProducts = listOf(PLUS_LIFETIME, SUPPORTER, FRIEND, PATRON)
    val allSubscriptionProducts = listOf(PLUS_SUBSCRIPTION)
    val allEntitledProducts = allInAppProducts + allSubscriptionProducts
}
