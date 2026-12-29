package com.rodrigmatrix.weatheryou.wearos.presentation.location

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import coil.compose.AsyncImage
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.wearos.presentation.components.ErrorDialog
import com.rodrigmatrix.weatheryou.wearos.presentation.navigation.WeatherYouNavigation

private val TwilightBadgeBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF1A2A4A),
        Color(0xFF355C8C),
        Color(0xFF698EC4),
    ),
)

@Composable
fun AddLocationScreen(
    viewModel: AddLocationViewModel,
    navController: NavController,
    onLocationAdded: (latitude: Double, longitude: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    var errorTitle by remember { mutableStateOf("") }

    AddLocationScreen(
        viewState = viewState,
        onVoiceSearchClicked = {
            navController.navigate(WeatherYouNavigation.SearchLocation.route)
        },
        onTypeLocationClicked = {
            navController.navigate(WeatherYouNavigation.SearchLocation.route)
        },
        onAddFamousLocationClicked = {
            viewModel.addFamousLocation(it, context)
        },
        modifier = modifier,
    )
    ErrorDialog(
        visible = errorTitle.isNotEmpty(),
        error = errorTitle,
        onTimeout = {
            errorTitle = ""
        },
    )
    LaunchedEffect(Unit) {
        viewModel.viewEffect.collect { viewEffect ->
            when (viewEffect) {
                is AddLocationViewEffect.LocationAdded -> onLocationAdded(viewEffect.latitude, viewEffect.longitude)
                is AddLocationViewEffect.ShowError -> {
                    errorTitle = context.getString(viewEffect.string)
                }
                is AddLocationViewEffect.ShowErrorString -> {
                    errorTitle = viewEffect.string
                }
            }
        }
    }
}

@Composable
fun AddLocationScreen(
    viewState: AddLocationViewState,
    onTypeLocationClicked: () -> Unit,
    onVoiceSearchClicked: () -> Unit,
    onAddFamousLocationClicked: (City) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (viewState.isAddingLocation) {
        ScreenScaffold(modifier = modifier) { contentPadding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Adding city…",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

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
                        text = "Add Location",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            item(key = "search_actions") {
                AddLocationButtons(
                    onTypeLocationClicked = onTypeLocationClicked,
                    onVoiceSearchClicked = onVoiceSearchClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                )
            }
            if (viewState.famousLocations.isNotEmpty()) {
                item(key = "famous_cities_subheader") {
                    ListSubHeader(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        transformation = SurfaceTransformation(transformationSpec),
                    ) {
                        Text(
                            text = "Famous Cities",
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                items(
                    items = viewState.famousLocations,
                    key = { "${it.countryCode}_${it.lat}_${it.long}" },
                ) { city ->
                    FamousLocationItem(
                        city = city,
                        onClick = onAddFamousLocationClicked,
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
fun AddLocationButtons(
    onTypeLocationClicked: () -> Unit,
    onVoiceSearchClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        FilledTonalIconButton(
            onClick = onVoiceSearchClicked,
            modifier = Modifier.size(52.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Voice search location",
                modifier = Modifier.size(24.dp),
            )
        }
        FilledTonalIconButton(
            onClick = onTypeLocationClicked,
            modifier = Modifier.size(52.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = "Keyboard search location",
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun FamousLocationItem(
    city: City,
    onClick: (City) -> Unit,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation? = null,
) {
    Button(
        onClick = { onClick(city) },
        colors = ButtonDefaults.filledTonalButtonColors(),
        transformation = transformation,
        modifier = modifier,
        icon = {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(TwilightBadgeBrush),
            ) {
                AsyncImage(
                    model = city.image,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
        label = {
            Text(
                text = stringResource(city.name),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        secondaryLabel = {
            Text(
                text = city.countryCode,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Preview
@Composable
private fun AddLocationScreenPreview() {
    MaterialTheme {
        AddLocationScreen(
            viewState = AddLocationViewState(),
            onTypeLocationClicked = {},
            onVoiceSearchClicked = {},
            onAddFamousLocationClicked = {},
        )
    }
}
