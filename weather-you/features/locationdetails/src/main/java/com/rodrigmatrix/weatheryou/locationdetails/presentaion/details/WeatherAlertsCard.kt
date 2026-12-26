package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.WeatherYouCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherCard
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import java.util.Locale

@Composable
fun WeatherAlertsCard(
    alerts: List<WeatherAlert>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstAlert = alerts.firstOrNull() ?: return
    val additionalAlerts = alerts.drop(1)
    val title = remember(alerts) {
        if (additionalAlerts.isEmpty()) {
            firstAlert.description
        } else {
            null
        }
    }
    val expectedTimeText = remember(firstAlert) {
        (firstAlert.eventOnsetTime ?: firstAlert.effectiveTime)?.formatAlertDateTime()
    }

    WeatherYouCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = stringResource(R.string.weather_alerts),
                    tint = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.weather_alerts).uppercase(Locale.getDefault()),
                    style = WeatherYouTheme.typography.labelLarge,
                    color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.7f),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = title ?: stringResource(
                    R.string.weather_alerts_more_format,
                    firstAlert.description,
                    additionalAlerts.size,
                ),
                style = WeatherYouTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = WeatherYouTheme.colorScheme.weatherTextColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            val summary = buildString {
                append(firstAlert.description.trimEnd('.'))
                append(".")
                if (!expectedTimeText.isNullOrBlank()) {
                    append(" ")
                    append(stringResource(R.string.weather_alert_expected_by, expectedTimeText))
                }
                if (additionalAlerts.size == 1) {
                    append(" ")
                    append(
                        stringResource(
                            R.string.weather_alert_additional,
                            additionalAlerts.first().description.trimEnd('.'),
                        )
                    )
                } else if (additionalAlerts.size > 1) {
                    append(" ")
                    append(
                        stringResource(
                            R.string.weather_alert_additional_plural,
                            additionalAlerts.joinToString(", ") { it.description.trimEnd('.') },
                        )
                    )
                }
            }
            Text(
                text = summary,
                style = WeatherYouTheme.typography.bodyMedium,
                color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.92f),
            )
            if (firstAlert.source.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = firstAlert.source,
                    style = WeatherYouTheme.typography.bodyMedium,
                    color = WeatherYouTheme.colorScheme.weatherTextColor.copy(alpha = 0.65f),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive Crimson Frosted Weather Alerts banner card.
 * Keeps a clean horizontal icon + title + non-repeating summary layout without an ALL-CAPS eyebrow.
 */
@Composable
fun ExpressiveWeatherAlertsCard(
    alerts: List<WeatherAlert>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstAlert = alerts.firstOrNull() ?: return
    val additionalAlerts = alerts.drop(1)
    val expectedTimeText = remember(firstAlert) {
        (firstAlert.eventOnsetTime ?: firstAlert.effectiveTime)?.formatAlertDateTime()
    }
    val isSkyActive = WeatherYouExpressiveTokens.isSkyBackdropActive()
    val containerColor = if (isSkyActive) {
        Color(0x6E5B222A)
    } else {
        WeatherYouTheme.colorScheme.errorContainer
    }
    val borderColor = if (isSkyActive) {
        Color(0x66FCA5A5)
    } else {
        WeatherYouTheme.colorScheme.error.copy(alpha = 0.35f)
    }
    val iconTint = if (isSkyActive) {
        Color(0xFFFCA5A5)
    } else {
        WeatherYouTheme.colorScheme.error
    }
    val titleColor = if (isSkyActive) {
        Color.White
    } else {
        WeatherYouTheme.colorScheme.onErrorContainer
    }
    val summaryColor = if (isSkyActive) {
        Color(0xE6FFE4E6)
    } else {
        WeatherYouTheme.colorScheme.onErrorContainer.copy(alpha = 0.86f)
    }
    val sourceColor = if (isSkyActive) {
        Color(0xB8FCA5A5)
    } else {
        WeatherYouTheme.colorScheme.onErrorContainer.copy(alpha = 0.68f)
    }

    val titleText = if (additionalAlerts.isEmpty()) {
        firstAlert.description
    } else {
        stringResource(
            R.string.weather_alerts_more_format,
            firstAlert.description,
            additionalAlerts.size,
        )
    }

    val expectedPart = expectedTimeText?.takeIf { it.isNotBlank() }?.let {
        stringResource(R.string.weather_alert_expected_by, it)
    }
    val additionalPart = when {
        additionalAlerts.size == 1 -> stringResource(
            R.string.weather_alert_additional,
            additionalAlerts.first().description.trimEnd('.'),
        )
        additionalAlerts.size > 1 -> stringResource(
            R.string.weather_alert_additional_plural,
            additionalAlerts.joinToString(", ") { it.description.trimEnd('.') },
        )
        else -> null
    }
    val summaryText = listOfNotNull(
        expectedPart,
        additionalPart,
    ).joinToString(" ").ifBlank { firstAlert.areaName }

    ExpressiveWeatherCard(
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
        restingCornerRadius = 24.dp,
        pressedCornerRadius = 18.dp,
        contentPaddingHorizontal = 16.dp,
        contentPaddingVertical = 14.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = stringResource(R.string.weather_alerts),
                tint = iconTint,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    color = titleColor,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (summaryText.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = summaryText,
                        color = summaryColor,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (firstAlert.source.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = firstAlert.source,
                        color = sourceColor,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherAlertsBottomSheet(
    alerts: List<WeatherAlert>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = { },
        tonalElevation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 16.dp else 0.dp,
        containerColor = WeatherYouTheme.colorScheme.background.copy(
            alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.92f else 1f,
        ),
        modifier = modifier,
    ) {
        val context = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = WeatherYouTheme.colorScheme.onBackground,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.weather_alerts),
                        style = WeatherYouTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = WeatherYouTheme.colorScheme.onBackground,
                    )
                }
                Surface(
                    color = WeatherYouTheme.colorScheme.surface,
                    onClick = onDismissRequest,
                    shape = RoundedCornerShape(50),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        tint = WeatherYouTheme.colorScheme.onSurface,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            alerts.forEachIndexed { index, alert ->
                if (index > 0) {
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(
                        color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.12f)
                    )
                    Spacer(Modifier.height(16.dp))
                }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = alert.description,
                            style = WeatherYouTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = WeatherYouTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                        )
                        if (alert.severity.isNotBlank()) {
                            Surface(
                                color = WeatherYouTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = alert.severity.replaceFirstChar { it.titlecase(Locale.getDefault()) },
                                    style = WeatherYouTheme.typography.labelMedium,
                                    color = WeatherYouTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                    if (alert.areaName.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = alert.areaName,
                            style = WeatherYouTheme.typography.bodyMedium,
                            color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        )
                    }
                    val timeText = buildString {
                        (alert.eventOnsetTime ?: alert.effectiveTime)?.let {
                            append(it.formatAlertDateTime())
                        }
                        (alert.eventEndTime ?: alert.expireTime)?.let {
                            if (isNotEmpty()) append(" — ")
                            append(stringResource(R.string.weather_alert_until, it.formatAlertDateTime()))
                        }
                    }
                    if (timeText.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = timeText,
                            style = WeatherYouTheme.typography.bodySmall,
                            color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        )
                    }
                    if (alert.responses.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${stringResource(R.string.weather_alert_responses)}: ${
                                alert.responses.joinToString(", ") {
                                    it.replaceFirstChar { c -> c.titlecase(Locale.getDefault()) }
                                }
                            }",
                            style = WeatherYouTheme.typography.bodyMedium,
                            color = WeatherYouTheme.colorScheme.onBackground,
                        )
                    }
                    if (alert.source.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = alert.source,
                            style = WeatherYouTheme.typography.bodySmall,
                            color = WeatherYouTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                        )
                    }
                    if (alert.detailsUrl.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(alert.detailsUrl))
                                    )
                                }
                            },
                        ) {
                            Text(text = stringResource(R.string.weather_alert_more_details))
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun DateTime.formatAlertDateTime(): String {
    return DateTimeFormat.forPattern("h:mm a, EEEE, MMMM d")
        .withLocale(Locale.getDefault())
        .print(this)
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeatherAlertsCardPreview() {
    WeatherYouTheme {
        WeatherAlertsCard(
            alerts = listOf(
                WeatherAlert(
                    id = "1",
                    description = "Dry Air",
                    severity = "moderate",
                    source = "Instituto Nacional de Meteorologia",
                    effectiveTime = DateTime.now(),
                    eventOnsetTime = DateTime.now().plusHours(2),
                    expireTime = DateTime.now().plusHours(12),
                ),
                WeatherAlert(
                    id = "2",
                    description = "Low Temperature",
                    severity = "minor",
                    source = "Instituto Nacional de Meteorologia",
                    effectiveTime = DateTime.now(),
                    expireTime = DateTime.now().plusHours(18),
                ),
            ),
            onClick = {},
        )
    }
}
