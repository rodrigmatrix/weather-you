package com.rodrigmatrix.weatheryou.wearos.presentation.location

import android.app.RemoteInput
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.input.RemoteInputIntentHelper
import androidx.wear.input.wearableExtender
import com.rodrigmatrix.weatheryou.components.theme.formatExpressiveLocationName
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation

private const val SearchInputKey = "location_search_input"

@Composable
fun SearchLocationScreen(
    viewModel: AddLocationViewModel,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val remoteInputs: List<RemoteInput> = listOf(
        RemoteInput.Builder(SearchInputKey)
            .setLabel("Location")
            .wearableExtender {
                setEmojisAllowed(false)
                setInputActionType(EditorInfo.IME_ACTION_SEARCH)
            }.build(),
    )

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.data == null && viewState.searchedLocations.isEmpty()) {
            navController.navigateUp()
        }
        it.data?.let { data ->
            val results: Bundle = RemoteInput.getResultsFromIntent(data)
            val newInputText: CharSequence? = results.getCharSequence(SearchInputKey)
            val input = newInputText?.toString().orEmpty()
            if (input.isEmpty()) {
                navController.navigateUp()
            } else {
                viewModel.onQueryChanged(input)
                viewModel.search()
            }
        }
    }
    val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
    RemoteInputIntentHelper.putRemoteInputsExtra(intent, remoteInputs)
    SearchLocationScreen(
        viewState = viewState,
        onSearchButtonClicked = {
            launcher.launch(intent)
        },
        onLocationClicked = {
            viewModel.addLocation(it)
            navController.navigateUp()
        },
        modifier = modifier,
    )
    LaunchedEffect(Unit) {
        launcher.launch(intent)
    }
}

@Composable
fun SearchLocationScreen(
    viewState: AddLocationViewState,
    onSearchButtonClicked: () -> Unit,
    onLocationClicked: (SearchAutocompleteLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(top = 28.dp, bottom = 36.dp, start = 12.dp, end = 12.dp),
        edgeButton = {
            EdgeButton(
                onClick = onSearchButtonClicked,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                )
            }
        },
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
                        text = if (viewState.searchedLocations.isNotEmpty()) "Results" else "Search",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            when {
                viewState.isLoadingLocations -> {
                    item(key = "loading") {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                }
                viewState.searchedLocations.isEmpty() -> {
                    item(key = "empty") {
                        Text(
                            text = "Tap search to find a city",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 16.dp),
                        )
                    }
                }
                else -> {
                    items(
                        items = viewState.searchedLocations,
                        key = { "${it.name}_${it.lat}_${it.long}" },
                    ) { item ->
                        LocationItem(
                            searchAutocompleteLocation = item,
                            onClick = onLocationClicked,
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
}

@Composable
fun LocationItem(
    searchAutocompleteLocation: SearchAutocompleteLocation,
    onClick: (SearchAutocompleteLocation) -> Unit,
    modifier: Modifier = Modifier,
    transformation: SurfaceTransformation? = null,
) {
    val (primaryName, secondaryName) = formatExpressiveLocationName(searchAutocompleteLocation.name)
    Button(
        onClick = { onClick(searchAutocompleteLocation) },
        colors = ButtonDefaults.filledTonalButtonColors(),
        transformation = transformation,
        modifier = modifier,
        icon = {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        label = {
            Text(
                text = primaryName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        secondaryLabel = secondaryName?.let { region ->
            {
                Text(
                    text = region,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    )
}
