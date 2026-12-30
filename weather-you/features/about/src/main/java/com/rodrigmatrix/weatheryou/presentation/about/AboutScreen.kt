package com.rodrigmatrix.weatheryou.presentation.about

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices.PIXEL_C
import androidx.compose.ui.tooling.preview.Preview
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
@Composable
fun AboutScreen(
    donationContent: @Composable () -> Unit = {},
    showTvDonationNotice: Boolean = false,
    onAdPrivacyClick: (() -> Unit)? = null,
) {
    ExpressiveAboutScreen(
        donationContent = donationContent,
        showTvDonationNotice = showTvDonationNotice,
        onAdPrivacyClick = onAdPrivacyClick,
    )
}

@Preview(name = "Light Theme")
@Preview(name = "Dark Theme", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Tablet", uiMode = Configuration.UI_MODE_NIGHT_YES, device = PIXEL_C)
@Composable
fun AboutScreenPreview() {
    WeatherYouTheme {
        AboutScreen()
    }
}
