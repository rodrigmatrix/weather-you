package com.rodrigmatrix.weatheryou.domain.analytics

/** Firebase allows 40 characters. Renaming one starts its history again. */
object AnalyticsEvent {
    /** Firebase's own name, so its screen reports work. */
    const val SCREEN_VIEW = "screen_view"
    const val APP_OPENED = "app_opened"

    const val ONBOARDING_STEP_VIEWED = "onboarding_step_viewed"
    const val ONBOARDING_COMPLETED = "onboarding_completed"

    const val LOCATION_SEARCHED = "location_searched"
    const val LOCATION_SEARCH_FAILED = "location_search_failed"
    const val LOCATION_ADDED = "location_added"
    const val LOCATION_ADD_FAILED = "location_add_failed"
    const val LOCATION_VIEWED = "location_viewed"
    const val LOCATION_REMOVED = "location_removed"
    const val LOCATIONS_REORDERED = "locations_reordered"
    const val LOCATION_LIMIT_REACHED = "location_limit_reached"
    const val LOCATION_LIMIT_ACTION = "location_limit_action"

    const val WEATHER_METRIC_VIEWED = "weather_metric_viewed"
    const val WEATHER_ALERT_VIEWED = "weather_alert_viewed"
    const val WEATHER_MAP_OPENED = "weather_map_opened"
    const val WEATHER_MAP_LAYER_CHANGED = "weather_map_layer_changed"
    const val SETTING_CHANGED = "setting_changed"
    const val REVIEW_REQUESTED = "review_requested"

    const val WIDGET_ADDED = "widget_added"
    const val WIDGET_EDITED = "widget_edited"
    const val WIDGET_REMOVED = "widget_removed"

    const val ALERT_NOTIFICATION_SHOWN = "alert_notification_shown"
    const val ALERT_NOTIFICATION_OPENED = "alert_notification_opened"

    const val AD_NATIVE_IMPRESSION = "ad_native_impression"
    const val AD_NATIVE_REMOVE_ADS_CLICKED = "ad_native_remove_ads_clicked"
    const val AD_REWARDED_SHOWN = "ad_rewarded_shown"
    const val AD_REWARDED_DECLINED = "ad_rewarded_declined"
    const val AD_REWARDED_CLOSED = "ad_rewarded_closed"
    const val AD_LOAD_FAILED = "ad_load_failed"
    const val AD_PAID = "ad_paid"
    const val TV_AD_IMPRESSION = "tv_ad_impression"
    const val TV_AD_CLICKED = "tv_ad_clicked"
    const val TV_AD_DISMISSED = "tv_ad_dismissed"
    const val TV_UPGRADE_BANNER_VIEWED = "tv_upgrade_banner_viewed"
    const val TV_UPGRADE_BANNER_CLICKED = "tv_upgrade_banner_clicked"

    const val PAYWALL_VIEWED = "paywall_viewed"
    const val PAYWALL_PRICES_UNAVAILABLE = "paywall_prices_unavailable"
    const val PAYWALL_PLAN_SELECTED = "paywall_plan_selected"
    const val PAYWALL_PURCHASE_STARTED = "paywall_purchase_started"
    const val PAYWALL_PURCHASE_CANCELLED = "paywall_purchase_cancelled"
    const val PAYWALL_PURCHASE_COMPLETED = "paywall_purchase_completed"
    const val PAYWALL_PURCHASE_FAILED = "paywall_purchase_failed"
    const val PAYWALL_RESTORE_CLICKED = "paywall_restore_clicked"
    const val WATCH_PLUS_REQUIRED_VIEWED = "watch_plus_required_viewed"

    const val FORECAST_LOAD_FAILED = "forecast_load_failed"
    const val CURRENT_LOCATION_FAILED = "current_location_failed"
    const val TIME_ZONE_FAILED = "time_zone_failed"
}

object AnalyticsParam {
    const val SCREEN_NAME = "screen_name"
    const val SOURCE = "source"
    const val STEP = "step"
    const val RETURNING_USER = "returning_user"
    const val LOCATION_ALLOWED = "location_allowed"
    const val NOTIFICATIONS_ALLOWED = "notifications_allowed"
    const val METHOD = "method"
    const val RESULT_COUNT = "result_count"
    const val LOCATION_COUNT = "location_count"
    const val IS_CURRENT_LOCATION = "is_current_location"
    const val LIMIT = "limit"
    const val ACTION = "action"
    const val METRIC = "metric"
    const val SEVERITY = "severity"
    const val LAYER = "layer"
    const val SETTING = "setting"
    const val SETTING_VALUE = "setting_value"
    const val WIDGET_KIND = "widget_kind"
    const val LOOK = "look"
    const val REASON = "reason"

    const val PLACEMENT = "placement"
    const val AD_FORMAT = "ad_format"
    const val REWARD_EARNED = "reward_earned"
    const val CAMPAIGN_ID = "campaign_id"

    /** Always sent together, as Firebase does not count an amount without its currency. */
    const val VALUE = "value"
    const val CURRENCY = "currency"

    const val VARIANT = "variant"
    const val TRIGGER = "trigger"
    const val PLAN_TIER = "plan_tier"
    const val PRODUCT_ID = "product_id"
    const val BASE_PLAN_ID = "base_plan_id"
    const val HAS_TRIAL = "has_trial"
}

/** What someone is like, attached to all of their events. Firebase allows 24 characters. */
object UserProperty {
    const val AD_CONSENT = "ad_consent"
    const val FORM_FACTOR = "form_factor"
    const val PLAN_TIER = "plan_tier"
    const val PAYWALL_VARIANT = "paywall_variant"
    const val SAVED_LOCATIONS = "saved_locations"
    const val WIDGET_COUNT = "widget_count"
    const val LOCATION_ACCESS = "location_access"
    const val NOTIFICATIONS_ALLOWED = "notifications_allowed"
    const val WEATHER_ALERTS = "weather_alerts"
    const val SKY_MODE = "sky_mode"
    const val COLOR_THEME = "color_theme"
    const val APP_THEME = "app_theme"
    const val TEMPERATURE_UNIT = "temperature_unit"
}

/** Where the app was opened from, for [AnalyticsEvent.APP_OPENED]. */
object OpenSource {
    const val LAUNCHER = "launcher"
    const val RECENTS = "recents"
    const val WIDGET = "widget"
    const val ALERT_NOTIFICATION = "alert_notification"
    const val WATCH_SURFACE = "watch_surface"
}

/** What led to the plans, for [AnalyticsParam.TRIGGER]. */
object PlusTrigger {
    const val ABOUT = "about"
    const val HOME_AD = "home_ad"
    const val DETAILS_AD = "details_ad"
    const val LOCATION_LIMIT = "location_limit"
}
