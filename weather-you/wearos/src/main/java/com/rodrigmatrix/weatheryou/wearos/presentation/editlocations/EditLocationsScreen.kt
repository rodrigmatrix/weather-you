package com.rodrigmatrix.weatheryou.wearos.presentation.editlocations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.dialog.Alert
import com.rodrigmatrix.weatheryou.components.particle.WeatherAnimationsBackground
import com.rodrigmatrix.weatheryou.components.preview.PreviewWeatherList
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.wearos.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditLocationsScreen(
    modifier: Modifier = Modifier,
    viewModel: EditLocationsViewModel = koinViewModel(),
    particleTick: Long,
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    EditLocationsScreen(
        viewState = viewState,
        particleTick = particleTick,
        onDeleteClicked = viewModel::showDeleteLocation,
        onMoveUpClicked = viewModel::moveLocationUp,
        onMoveDownClicked = viewModel::moveLocationDown,
        modifier = modifier,
    )
    if (viewState.deletingLocation != null) {
        Alert(
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                )
            },
            title = {
                Text(text = "Are you sure you want to delete this location?")
            },
            positiveButton = {
                Button(onClick = viewModel::deleteLocation) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = "Confirm",
                    )
                }
            },
            negativeButton = {
                Button(
                    onClick = {
                        viewModel.showDeleteLocation(null)
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = "Cancel",
                    )
                }
            }
        )
    }
}

@Composable
fun EditLocationsScreen(
    viewState: EditLocationsViewState,
    onDeleteClicked: (WeatherLocation) -> Unit,
    onMoveUpClicked: (WeatherLocation) -> Unit,
    onMoveDownClicked: (WeatherLocation) -> Unit,
    particleTick: Long,
    modifier: Modifier = Modifier,
) {
    val firstReorderableIndex = viewState.weatherLocations.indexOfFirst { !it.isCurrentLocation }
    val lastReorderableIndex = viewState.weatherLocations.indexOfLast { !it.isCurrentLocation }

    Scaffold(
        timeText = { TimeText() }
    ) {
        ScalingLazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = modifier,
        ) {
            item {
                ListHeader {
                    Text("Manage Locations")
                }
            }
            if (viewState.weatherLocations.isEmpty()) {
                item {
                    Text("No Locations Found")
                }
            } else {
                itemsIndexed(
                    items = viewState.weatherLocations,
                    key = { _, item -> item.id },
                ) { index, item ->
                    EditLocationItem(
                        weatherLocation = item,
                        particleTick = particleTick,
                        canMoveUp = !item.isCurrentLocation && index > firstReorderableIndex,
                        canMoveDown = !item.isCurrentLocation && index < lastReorderableIndex,
                        onMoveUpClicked = { onMoveUpClicked(item) },
                        onMoveDownClicked = { onMoveDownClicked(item) },
                        onDeleteClicked = onDeleteClicked,
                    )
                }
            }
        }
    }
}

@Composable
fun EditLocationItem(
    weatherLocation: WeatherLocation,
    particleTick: Long,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUpClicked: () -> Unit,
    onMoveDownClicked: () -> Unit,
    onDeleteClicked: (WeatherLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colors.surface,
                ),
                shape = CircleShape,
            )
            .height(50.dp)
    ) {
        WeatherAnimationsBackground(
            weatherLocation = weatherLocation,
            particleTick = androidx.compose.runtime.rememberUpdatedState(particleTick),
            animateParticles = false,
            modifier = Modifier.clip(CircleShape),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            Text(
                text = weatherLocation.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (canMoveUp) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_upward),
                    contentDescription = "Move up",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onMoveUpClicked),
                )
                Spacer(Modifier.width(4.dp))
            }
            if (canMoveDown) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_downward),
                    contentDescription = "Move down",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onMoveDownClicked),
                )
                Spacer(Modifier.width(4.dp))
            }
            if (!weatherLocation.isCurrentLocation) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = "Delete",
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onDeleteClicked(weatherLocation) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun EditLocationsScreenPreview() {
    WeatherYouTheme {
        EditLocationsScreen(
            viewState = EditLocationsViewState(
                weatherLocations = PreviewWeatherList
            ),
            particleTick = 0L,
            onDeleteClicked = { },
            onMoveUpClicked = { },
            onMoveDownClicked = { },
        )
    }
}
