# Analytics

Events go to Firebase Analytics through the `Analytics` interface in `domain/analytics`. Names live in
`AnalyticsNames.kt`; add new ones there and here.

Rules:

- Never send a city name, search text, coordinates or an error message.
- Do not rename an event. Its history starts again.
- Firebase drops what breaks its limits without an error: 40 characters for events and parameters, 24 for user
  properties, 100 for a text value (36 for a user property).

## Who the user is

User properties, attached to every event. Kept current by `UserPropertiesTracker` while the app is on screen.

| Property | Values |
| --- | --- |
| `form_factor` | `phone`, `tablet`, `foldable`, `tv`, `watch`. All apps share one Firebase app, so filter by this |
| `plan_tier` | `free`, `lifetime`, `subscription`. On the watch `free` or `plus`, because the phone does not send which plan |
| `paywall_variant` | Offer shown on the plans screen: `subscription`, `one_time` |
| `saved_locations` | Number of saved cities, without the current location |
| `widget_count` | Widgets on the home screen |
| `location_access` | `none`, `while_in_use`, `always` |
| `notifications_allowed` | `true`, `false` |
| `ad_consent` | `not_required`, `obtained`, `required` (not answered) or `failed_<code>`. Only phones, and not with Plus. No ads load for `required` and `failed` |
| `weather_alerts` | Alert notifications turned on in the app |
| `sky_mode`, `color_theme`, `app_theme`, `temperature_unit` | Current setting |

## Events

### Opening and setup

| Event | Parameters | When |
| --- | --- | --- |
| `screen_view` | `screen_name` | A screen opens. Same names on phone, TV and watch |
| `app_opened` | `source`, `widget_kind` | Started from `launcher`, `recents`, `widget`, `alert_notification` or `watch_surface` (tile or complication). A tapped alert, widget, tile or complication also counts while the app is running. Going back to a running app, or to one Android closed in the background, does not. Use `session_start` for totals |
| `onboarding_step_viewed` | `step`, `returning_user` | First time each setup step is reached |
| `onboarding_completed` | `returning_user`, `location_allowed`, `notifications_allowed` (phone) | Setup finished |

### Cities

| Event | Parameters | When |
| --- | --- | --- |
| `location_searched` | `result_count` | Search finished. 0 means nothing was found |
| `location_search_failed` | `reason` | |
| `location_added` | `method`, `location_count` (phone, TV) | `search` or `suggestion` |
| `location_add_failed` | `reason` | |
| `location_viewed` | `is_current_location` | A city stays on screen for a second (phone, TV). TV does not count the city it starts with |
| `location_removed`, `locations_reordered` | | |
| `location_limit_reached` | `limit` | Tried to add a city with a full plan |
| `location_limit_action` | `action` | Button used after that: `close`, `manage`, `upgrade` (TV). Leaving the phone screen with the back gesture is not counted |

### Features

| Event | Parameters | When |
| --- | --- | --- |
| `weather_metric_viewed` | `metric` | Detail page opened, or another metric chosen in it |
| `weather_alert_viewed` | `severity` | Alert opened in the app |
| `weather_map_opened` | `layer` | Full map opened (phone) |
| `weather_map_layer_changed` | `layer` | On the card or the full map |
| `setting_changed` | `setting`, `setting_value` | Any setting, also during setup |
| `widget_added`, `widget_edited` | `widget_kind`, `look` | Saved from the widget's settings page, for the first time or again. Widgets from before the look could be chosen count as added once |
| `widget_removed` | `widget_kind` | Only widgets whose settings page was saved |
| `alert_notification_shown`, `alert_notification_opened` | `severity` | |
| `review_requested` | | The app asked Google Play for the review card. Play decides whether it appears |

### Ads

| Event | Parameters | When |
| --- | --- | --- |
| `ad_native_impression` | `placement`, `variant` | Ad card shown in `home` or `details` |
| `ad_native_remove_ads_clicked` | `placement`, `variant` | |
| `ad_rewarded_declined` | `placement` | Chose not to watch the ad, so the city was not added |
| `ad_rewarded_shown` | `placement` | Full-screen ad before adding a city |
| `ad_rewarded_closed` | `placement`, `reward_earned` | `false` means the ad was closed early and the city was not added |
| `ad_load_failed` | `ad_format`, `placement`, `reason` | `no_fill` means Google had no ad to show, `not_shown_<code>` that a loaded ad could not open, `timeout` that the ad for a new city took over 10 seconds |
| `ad_paid` | `ad_format`, `placement`, `value`, `currency` | What one ad earned, as estimated by AdMob |
| `tv_ad_impression`, `tv_ad_clicked`, `tv_ad_dismissed` | `campaign_id`, `placement` | Own campaigns on TV |

`ad_paid` compares placements. For total ad revenue use Firebase's own `ad_impression`, and never add the two.

### Weather You Plus

Not sent while `PLUS_AVAILABLE` is false, except `watch_plus_required_viewed`.

| Event | Parameters | When |
| --- | --- | --- |
| `paywall_viewed` | `variant`, `trigger` | Plans shown to someone without Plus. `trigger`: `about`, `home_ad`, `details_ad`, `location_limit` |
| `paywall_prices_unavailable` | same | Google Play returned no prices, so nothing can be bought |
| `paywall_plan_selected` | same, `product_id`, `base_plan_id`, `has_trial` | |
| `paywall_purchase_started` | same as plan selected, `value`, `currency` | Buy tapped. The value is the price, not income |
| `paywall_purchase_cancelled` | `variant`, `trigger` | Google Play sheet closed |
| `paywall_purchase_completed` | same, `plan_tier` | |
| `paywall_purchase_failed` | same, `reason` | |
| `paywall_restore_clicked` | same | |
| `tv_upgrade_banner_viewed`, `tv_upgrade_banner_clicked` | `variant` | |
| `watch_plus_required_viewed` | `reason` | Watch app opened without Plus, so it stayed locked |

For income use Firebase's `in_app_purchase`, which needs the Google Play link.

### Problems

`forecast_load_failed`, `current_location_failed` and `time_zone_failed`, each with `reason`: `offline`, `timeout`,
`network`, `http_<code>`, `bad_response`, `no_permission`, `not_found` or `other`. Widgets refresh in the background, so
`offline` is common and harmless. The same forecast reason counts at most once a minute, not once per city. A current
location that is `not_found` counts at most once an hour.

## Firebase console

Parameters and user properties only appear in reports after they are registered in Admin > Custom definitions. Nothing
is filled in for earlier dates.

- User scope: every property in the first table.
- Event scope: `source`, `widget_kind`, `step`, `returning_user`, `method`, `action`, `metric`, `layer`, `setting`,
  `setting_value`, `placement`, `ad_format`, `reward_earned`, `variant`, `trigger`, `base_plan_id`, `reason`,
  `severity`.
- Custom metrics: `result_count`, `location_count`.
- Key events: `onboarding_completed`, `location_added`, `widget_added`, `location_limit_reached`,
  `paywall_purchase_started`, `paywall_purchase_completed`.

## Replaced names

| Until 6.1.0 | Now |
| --- | --- |
| `ADDED_LOCATION`, `ADDED_FAMOUS_LOCATION` | `location_added` |
| `SEARCHED_LOCATION`, `ERROR_SEARCHED_LOCATION` | `location_searched`, `location_search_failed` |
| `ADD_LOCATION_ERROR`, `ADD_FAMOUS_LOCATION_ERROR` | `location_add_failed` |
| `REQUEST_IN_APP_REVIEW` | `review_requested` |
| `FETCH_LOCATION_ERROR`, `UPDATE_LOCATIONS_ERROR` | `forecast_load_failed` |
| `CURRENT_LOCATION_NULL`, `CURRENT_LOCATION_RETRY_FAILED`, `LOCATION_SERVICES_ERROR` | `current_location_failed` |
| `RESOLVE_TIMEZONE_ERROR` | `time_zone_failed` |
| `LOADED_LOCATIONS` | `saved_locations` user property |
| `UPDATED_LOCATIONS` | Removed |
