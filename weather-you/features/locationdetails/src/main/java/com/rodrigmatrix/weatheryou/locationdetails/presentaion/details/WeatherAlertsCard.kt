package com.rodrigmatrix.weatheryou.locationdetails.presentaion.details

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.WeatherYouCard
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherCard
import com.rodrigmatrix.weatheryou.components.focusRing
import com.rodrigmatrix.weatheryou.components.sheetFocus
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.weatherTextColor
import com.rodrigmatrix.weatheryou.core.extensions.localizedPattern
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import org.joda.time.DateTime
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
    val timingText = firstAlert.timingText()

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
                if (timingText != null) {
                    append(" ")
                    append(timingText)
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
    val timingText = firstAlert.timingText()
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

    val expectedPart = timingText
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

private fun openAlertDetailsUrl(context: android.content.Context, url: String) {
    val uri = Uri.parse(url)
    runCatching {
        CustomTabsIntent.Builder().build().launchUrl(context, uri)
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    }
}

/**
 * In-window synchronized blurred Weather Alerts overlay matching [ExpressiveConditionsOverlay].
 * Features a pinned non-scrolling header (drag handle + title + 48dp Close button),
 * app-themed frosted glass over the blurred live sky, and Custom Tabs for details links.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveWeatherAlertsOverlay(
    alerts: List<WeatherAlert>,
    progress: Float,
    isOpen: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = isOpen) {
        onDismissRequest()
    }

    val colorScheme = WeatherYouTheme.colorScheme
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 90.dp.toPx() }
    var rawDragOffsetY by remember(isOpen) { mutableFloatStateOf(0f) }
    var isDraggingSheet by remember(isOpen) { mutableStateOf(false) }
    val snapBackDragY by animateFloatAsState(
        targetValue = if (isDraggingSheet) rawDragOffsetY else 0f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "alertsSwipeSnapBack",
    )
    val effectiveDragY = (if (isDraggingSheet) rawDragOffsetY else snapBackDragY).coerceAtLeast(0f)
    val clamped = progress.coerceIn(0f, 1f)

    val scrollState = rememberScrollState()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val fullHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val dismissInteraction = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080C16).copy(alpha = 0.34f * clamped))
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    enabled = isOpen,
                    onClick = onDismissRequest,
                ),
        )

        Surface(
            shape = WeatherYouExpressiveTokens.SheetTopShape,
            color = colorScheme.surfaceContainerLow.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .sheetFocus(isOpen, scrollState, scrollFirst = true)
                .graphicsLayer {
                    translationY = (1f - progress) * fullHeightPx + effectiveDragY
                },
        ) {
            WeatherAlertsSheetBody(
                alerts = alerts,
                onDismissRequest = onDismissRequest,
                onHeaderDragStart = { isDraggingSheet = true },
                onHeaderDragDelta = { delta ->
                    rawDragOffsetY = (rawDragOffsetY + delta).coerceAtLeast(0f)
                },
                onHeaderDragEnd = {
                    val shouldDismiss = rawDragOffsetY > dismissThresholdPx
                    isDraggingSheet = false
                    rawDragOffsetY = 0f
                    if (shouldDismiss) onDismissRequest()
                },
                onHeaderDragCancel = {
                    isDraggingSheet = false
                    rawDragOffsetY = 0f
                },
                scrollState = scrollState,
                modifier = Modifier.fillMaxSize(),
            )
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
        containerColor = WeatherYouTheme.colorScheme.surfaceContainerLow.copy(
            alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.88f else 1f,
        ),
        modifier = modifier,
    ) {
        WeatherAlertsSheetBody(
            alerts = alerts,
            onDismissRequest = onDismissRequest,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun WeatherAlertsSheetBody(
    alerts: List<WeatherAlert>,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onHeaderDragStart: () -> Unit = {},
    onHeaderDragDelta: (Float) -> Unit = {},
    onHeaderDragEnd: () -> Unit = {},
    onHeaderDragCancel: () -> Unit = {},
    scrollState: ScrollState = rememberScrollState(),
) {
    val context = LocalContext.current
    val colorScheme = WeatherYouTheme.colorScheme

    Column(modifier = modifier) {
        // Pinned non-scrolling top header (drag handle + title + 48dp Close button)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { onHeaderDragStart() },
                        onVerticalDrag = { _, dragAmount -> onHeaderDragDelta(dragAmount) },
                        onDragEnd = { onHeaderDragEnd() },
                        onDragCancel = { onHeaderDragCancel() },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(colorScheme.onSurfaceVariant.copy(alpha = 0.42f)),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colorScheme.error,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.weather_alerts),
                        style = WeatherYouTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                    )
                }
                Surface(
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    onClick = onDismissRequest,
                    shape = CircleShape,
                    modifier = Modifier.focusRing(CircleShape).size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            tint = colorScheme.onSurface,
                            contentDescription = stringResource(R.string.nav_close),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            HorizontalDivider(
                color = colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
        }

        // Independently scrollable alert list below the pinned header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .navigationBarsPadding(),
        ) {
            alerts.forEachIndexed { index, alert ->
                if (index > 0) {
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(
                        color = colorScheme.outlineVariant.copy(alpha = 0.45f),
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
                            color = colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (alert.severity.isNotBlank()) {
                            Surface(
                                color = colorScheme.primaryContainer,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = alertSeverityLabel(alert.severity),
                                    style = WeatherYouTheme.typography.labelMedium,
                                    color = colorScheme.onPrimaryContainer,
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
                            color = colorScheme.onSurfaceVariant,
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
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        )
                    }
                    if (alert.responses.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${stringResource(R.string.weather_alert_responses)}: ${
                                alert.responses.map { alertResponseLabel(it) }.joinToString(", ")
                            }",
                            style = WeatherYouTheme.typography.bodyMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                    if (alert.source.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = alert.source,
                            style = WeatherYouTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        )
                    }
                    if (alert.detailsUrl.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { openAlertDetailsUrl(context, alert.detailsUrl) },
                        ) {
                            Text(text = stringResource(R.string.weather_alert_more_details))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun DateTime.formatAlertDateTime(): String {
    return localizedPattern("EEEEMMMMdjmm").print(this)
}

/** Apple Weather sends fixed English codes, other sources send text that is shown as it is. */
@Composable
private fun alertSeverityLabel(severity: String): String = when (severity.lowercase(Locale.ROOT)) {
    "extreme" -> stringResource(R.string.extreme)
    "severe" -> stringResource(R.string.alert_severe)
    "moderate" -> stringResource(R.string.moderate)
    "minor" -> stringResource(R.string.alert_minor)
    else -> severity.replaceFirstChar { it.titlecase(Locale.getDefault()) }
}

@Composable
private fun alertResponseLabel(response: String): String = when (response.lowercase(Locale.ROOT)) {
    "shelter" -> stringResource(R.string.alert_action_shelter)
    "evacuate" -> stringResource(R.string.alert_action_evacuate)
    "prepare" -> stringResource(R.string.alert_action_prepare)
    "execute" -> stringResource(R.string.alert_action_execute)
    "avoid" -> stringResource(R.string.alert_action_avoid)
    "monitor" -> stringResource(R.string.alert_action_monitor)
    "assess" -> stringResource(R.string.alert_action_assess)
    "allclear" -> stringResource(R.string.alert_action_all_clear)
    else -> response.replaceFirstChar { it.titlecase(Locale.getDefault()) }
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

/** When a coming alert starts, or when one that already started ends. */
@Composable
private fun WeatherAlert.timingText(): String? {
    val start = eventOnsetTime ?: effectiveTime
    val end = eventEndTime ?: expireTime
    return when {
        start?.isAfterNow == true -> stringResource(R.string.weather_alert_starts, start.formatAlertDateTime())
        end?.isAfterNow == true -> stringResource(R.string.weather_alert_in_effect, end.formatAlertDateTime())
        else -> null
    }
}
