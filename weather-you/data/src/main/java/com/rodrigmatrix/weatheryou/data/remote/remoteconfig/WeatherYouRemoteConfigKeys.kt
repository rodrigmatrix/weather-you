package com.rodrigmatrix.weatheryou.data.remote.remoteconfig

object WeatherYouRemoteConfigKeys {

    const val OPEN_WEATHER_API_KEY = "open_weather_api_key"
    const val VISUAL_CROSSING_API_KEY = "visual_crossing_api_key"
    const val NINJAS_API_KEY = "ninjas_api_key"
    const val LOCATION_IQ_API_KEY = "location_iq_api_key"

    const val WEATHER_PROVIDER = "weather_provider"

    const val PAYWALL_OFFER_VARIANT = "paywall_offer_variant"
    const val SUBSCRIPTION_LOCATIONS_LIMIT = "subscription_locations_limit"
    const val LIFETIME_LOCATIONS_LIMIT = "lifetime_locations_limit"
    const val AD_NATIVE_PLACEMENT = "ad_native_placement"
    const val NATIVE_AD_UNIT_ID = "native_ad_unit_id"
    const val TV_SHOW_UPGRADE_BANNER = "tv_show_upgrade_banner"

    /**
     * Kill switch for the TV-native sponsored card. Only the literal boolean `true` enables
     * remote campaigns; unset/false keeps TV ad-free.
     */
    const val TV_SHOW_ADS = "tv_show_ads"

    /**
     * JSON array of TV ad campaigns rendered by the TV-native ad slot. See
     * `TvAdCampaignsParser` in the `:tv` module for the schema.
     */
    const val TV_AD_CAMPAIGNS = "tv_ad_campaigns"
}