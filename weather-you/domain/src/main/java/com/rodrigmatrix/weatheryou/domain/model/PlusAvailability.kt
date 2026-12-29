package com.rodrigmatrix.weatheryou.domain.model

/**
 * Whether WeatherYou Plus is offered to people. While this is false nothing in the phone, tablet
 * or TV app mentions Plus, plans or purchases, and Google Play Billing is not contacted.
 *
 * To offer Plus again: set this to true, delete `app/src/googlePlayRelease/AndroidManifest.xml`
 * (it removes the billing permission) and translate `plus_strings.xml`.
 */
const val PLUS_AVAILABLE = false
