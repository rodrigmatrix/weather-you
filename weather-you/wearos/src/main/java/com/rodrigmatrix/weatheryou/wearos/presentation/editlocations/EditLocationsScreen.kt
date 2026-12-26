package com.rodrigmatrix.weatheryou.wearos.presentation.editlocations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.components.theme.expressiveSkyPalette
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.core.extensions.temperatureString
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditLocationsScreen(
    modifier: Modifier = Modifier,
    viewModel: EditLocationsViewModel = koinViewModel(),
    particleTick: Long = 0L,
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    EditLocationsScreen(
        viewState = viewState,
        onDeleteClicked = viewModel::showDeleteLocation,
        modifier = modifier,
    )

    val deletingLocation = viewState.deletingLocation
    AlertDialog(
        visible = deletingLocation != null,
        onDismissRequest = { viewModel.showDeleteLocation(null) },
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(
                text = "Delete location?",
                textAlign = TextAlign.Center,
            )
        },
        text = {
            if (deletingLocation != null) {
                Text(
                    text = formatExpressiveLocationName(deletingLocation.name).first,
                    textAlign = TextAlign.Center,
                )
            }
        },
        confirmButton = {
            AlertDialogDefaults.ConfirmButton(
                onClick = viewModel::deleteLocation,
            )
        },
        dismissButton = {
            AlertDialogDefaults.DismissButton(
                onClick = { viewModel.showDeleteLocation(null) },
            )
        },
    )
}

@Composable
fun EditLocationsScreen(
    viewState: EditLocationsViewState,
    onDeleteClicked: (WeatherLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(top = 28.dp, bottom = 36.dp, start = 12.dp, end = 12.dp),
        modifier = modifier,
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(
                        text = "Locations",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (viewState.weatherLocations.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = "No saved locations",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 20.dp),
                    )
                }
            } else {
                items(
                    items = viewState.weatherLocations,
                    key = { it.id },
                ) { item ->
                    EditLocationItem(
                        weatherLocation = item,
                        onDeleteClicked = onDeleteClicked,
                        transformation = SurfaceTransformation(transformationSpec),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                    )
                }
            }
        }
    }
}

@Composable
fun EditLocationItem(
    weatherLocation: WeatherLocation,
    onDeleteClicked: (WeatherLocation) -> Unit,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation? = null,
) {
    val cityName = formatExpressiveLocationName(weatherLocation.name).first
    val skyStops = expressiveSkyPalette(
        condition = weatherLocation.currentCondition,
        isDaylight = weatherLocation.isDaylight,
    )
    val tintedContainer = skyStops.first()
        .copy(alpha = 0.28f)
        .compositeOver(MaterialTheme.colorScheme.surfaceContainer)

    Card(
        onClick = {
            if (!weatherLocation.isCurrentLocation) {
                onDeleteClicked(weatherLocation)
            }
        },
        colors = CardDefaults.cardColors(
            containerColor = tintedContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        transformation = transformation,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = weatherLocation.currentWeather.temperatureString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                    if (weatherLocation.isCurrentLocation) {
                        Text(
                            text = "Current",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (weatherLocation.isCurrentLocation) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Current location",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                FilledTonalIconButton(
                    onClick = { onDeleteClicked(weatherLocation) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier.size(38.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete $cityName",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun EditLocationsScreenPreview() {
    MaterialTheme {
        EditLocationsScreen(
            viewState = EditLocationsViewState(
                weatherLocations = PreviewWeatherList,
            ),
            onDeleteClicked = {},
        )
    }
}
