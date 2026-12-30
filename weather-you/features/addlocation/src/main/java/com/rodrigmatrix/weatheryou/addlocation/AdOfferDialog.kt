package com.rodrigmatrix.weatheryou.addlocation

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as Strings

/** Google requires this before a rewarded ad: what it gives, and a way out before it starts. */
@Composable
internal fun AdOfferDialog(city: String, onAccept: () -> Unit, onDecline: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDecline,
        icon = { Icon(Icons.Rounded.PlayCircle, contentDescription = null) },
        title = { Text(stringResource(Strings.string.ad_offer_title, city)) },
        text = { Text(stringResource(Strings.string.ad_offer_message)) },
        confirmButton = { Button(onClick = onAccept) { Text(stringResource(Strings.string.ad_offer_watch)) } },
        dismissButton = { TextButton(onClick = onDecline) { Text(stringResource(Strings.string.cancel)) } },
    )
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AdOfferDialogPreview() {
    WeatherYouTheme { AdOfferDialog(city = "Lisbon", onAccept = {}, onDecline = {}) }
}
