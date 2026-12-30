package com.rodrigmatrix.weatheryou.tv.presentation.search

import android.app.Activity
import android.content.pm.ApplicationInfo
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.tv.material3.Border
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.testing.FakeReviewManager
import com.rodrigmatrix.weatheryou.addlocation.AddLocationViewEffect
import com.rodrigmatrix.weatheryou.addlocation.AddLocationViewModel
import com.rodrigmatrix.weatheryou.addlocation.AddLocationViewState
import com.rodrigmatrix.weatheryou.components.SearchBar
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.compose.LaunchViewEffect
import com.rodrigmatrix.weatheryou.core.extensions.toast
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.R as Strings
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.tv.components.TvCard
import com.rodrigmatrix.weatheryou.tv.components.TvLocationLimitDialog
import com.rodrigmatrix.weatheryou.tv.presentation.navigation.TvRoutes
import com.rodrigmatrix.weatheryou.tv.presentation.theme.WeatherYouTvTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private fun SearchAutocompleteLocation.selectionKey(): String = "${name}_${lat}_${long}"

@Composable
internal fun SearchLocationScreen(
    navController: NavController,
    onLocationAdded: (latitude: Double, longitude: Double) -> Unit,
    viewModel: AddLocationViewModel = koinViewModel(),
    analytics: Analytics = koinInject(),
) {
    val viewState by viewModel.viewState.collectAsState()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var locationLimit by remember { mutableStateOf<Int?>(null) }

    BackHandler {
        keyboardController?.hide()
        navController.navigateUp()
    }

    LaunchViewEffect(viewModel) { viewEffect ->
        when (viewEffect) {
            is AddLocationViewEffect.LocationAdded -> {
                keyboardController?.hide()
                onLocationAdded(viewEffect.latitude, viewEffect.longitude)
            }

            is AddLocationViewEffect.ShowError -> {
                context.toast(viewEffect.string)
            }

            is AddLocationViewEffect.ShowErrorString -> {
                context.toast(viewEffect.string)
            }

            is AddLocationViewEffect.LocationLimitReached -> {
                keyboardController?.hide()
                locationLimit = viewEffect.limit
            }

            AddLocationViewEffect.RequestInAppReview -> {
                runCatching {
                    if (activity != null) {
                        val manager = if (0 != context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) {
                            FakeReviewManager(activity)
                        } else {
                            ReviewManagerFactory.create(activity)
                        }
                        viewModel.onReviewRequested()
                        val request = manager.requestReviewFlow()
                        request.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val reviewInfo = task.result
                                manager.launchReviewFlow(activity, reviewInfo)
                            }
                        }
                    }
                }
            }
        }
    }

    SearchLocationScreen(
        viewState = viewState,
        onQueryChanged = viewModel::onQueryChanged,
        onLocationClick = { location ->
            (activity ?: context as? Activity)?.let { hostActivity ->
                viewModel.addLocation(location, hostActivity, showAds = false)
            }
        },
        onClearQuery = {
            if (viewState.searchText.isNotEmpty()) {
                viewModel.onQueryChanged("")
            }
        },
        onFamousLocationClicked = { city ->
            (activity ?: context as? Activity)?.let { hostActivity ->
                viewModel.addFamousLocation(city, hostActivity, showAds = false)
            }
        },
        onSearchButtonClicked = viewModel::search,
    )

    locationLimit?.let { limit ->
        TvLocationLimitDialog(
            limit = limit,
            onDismiss = {
                locationLimit = null
                analytics.log(AnalyticsEvent.LOCATION_LIMIT_ACTION, AnalyticsParam.ACTION to "close")
            },
            onOpenUpgrade = {
                analytics.log(AnalyticsEvent.LOCATION_LIMIT_ACTION, AnalyticsParam.ACTION to "upgrade")
                locationLimit = null
                navController.navigate(TvRoutes.About)
            },
        )
    }
}

@Composable
private fun SearchLocationScreen(
    viewState: AddLocationViewState,
    onQueryChanged: (String) -> Unit,
    onSearchButtonClicked: () -> Unit,
    onLocationClick: (SearchAutocompleteLocation?) -> Unit,
    onFamousLocationClicked: (City) -> Unit,
    onClearQuery: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val resultsFocusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // Searching from the keyboard closes it and moves on to the first result.
    var goesToResults by remember { mutableStateOf(false) }
    LaunchedEffect(goesToResults, viewState.isLoading, viewState.locationsList) {
        if (!goesToResults || viewState.isLoading || viewState.locationsList.isEmpty()) return@LaunchedEffect
        withFrameNanos { }
        runCatching { resultsFocusRequester.requestFocus() }
        goesToResults = false
    }
    var addingLocationKey by remember { mutableStateOf<String?>(null) }
    var addingCityName by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(viewState.isLoading, viewState.addAttemptFinishedTick) {
        if (!viewState.isLoading) {
            addingLocationKey = null
            addingCityName = null
        }
    }

    val isSearchingQuery = viewState.isLoading && addingCityName == null && addingLocationKey == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(top = 20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WeatherYouSpacing.TvPage),
        ) {
            Text(
                text = stringResource(Strings.string.add_location),
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.5).sp,
                color = colors.onBackground,
            )

            AnimatedVisibility(
                visible = isSearchingQuery,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small),
                ) {
                    CircularProgressIndicator(
                        color = colors.primary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(Strings.string.updating_location),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // SearchBar has internal 16.dp horizontal padding; 12.dp outer padding aligns it flush at 28.dp.
        SearchBar(
            query = viewState.searchText,
            onQueryChange = { query ->
                addingLocationKey = null
                addingCityName = null
                onQueryChanged(query)
            },
            onSearchFocusChange = { moveDown ->
                if (moveDown) {
                    runCatching { resultsFocusRequester.requestFocus() }
                }
            },
            onClearQuery = {
                addingLocationKey = null
                addingCityName = null
                onClearQuery()
            },
            searching = isSearchingQuery,
            modifier = Modifier.padding(horizontal = WeatherYouSpacing.Medium),
            showBackButton = false,
            onSearchButtonClicked = onSearchButtonClicked,
            keyboardActions = KeyboardActions(
                onSearch = {
                    keyboard?.hide()
                    goesToResults = true
                    onSearchButtonClicked()
                },
            ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WeatherYouSpacing.TvPage, vertical = 6.dp)
                .height(3.dp),
        ) {
            if (isSearchingQuery) {
                LinearProgressIndicator(
                    color = colors.primary,
                    trackColor = colors.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }
        }

        if (viewState.showKeepTyping || (viewState.showClickToSearch && !viewState.isLoading) || viewState.showEmptyState) {
            val statusMessage = when {
                viewState.showEmptyState -> stringResource(Strings.string.no_results_found)
                viewState.showClickToSearch -> stringResource(Strings.string.click_to_search)
                else -> stringResource(Strings.string.keep_typing)
            }
            SearchStatusHint(
                message = statusMessage,
                isHighlight = viewState.showClickToSearch && !viewState.showEmptyState,
                modifier = Modifier.padding(horizontal = WeatherYouSpacing.TvPage, vertical = 6.dp),
            )
        }

        if (viewState.locationsList.isNotEmpty()) {
            LocationSelectList(
                locationsList = viewState.locationsList,
                addingLocationKey = addingLocationKey,
                onLocationClick = { location ->
                    if (addingLocationKey == null) {
                        addingLocationKey = location.selectionKey()
                        onLocationClick(location)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = WeatherYouSpacing.TvPage)
                    .focusRequester(resultsFocusRequester),
            )
        } else {
            LocationSuggestions(
                suggestions = viewState.famousLocationsList,
                onLocationClick = { city ->
                    if (addingCityName == null) {
                        addingCityName = city.name
                        onFamousLocationClicked(city)
                    }
                },
                addingCityName = addingCityName,
                isLoading = viewState.isLoading,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = WeatherYouSpacing.TvPage)
                    .focusRequester(resultsFocusRequester),
            )
        }
    }
}

@Composable
private fun SearchStatusHint(
    message: String,
    isHighlight: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherYouTheme.colorScheme
    val containerColor = if (isHighlight) {
        colors.primaryContainer.copy(alpha = 0.7f)
    } else {
        colors.surfaceContainerLow.takeOrElse { colors.surfaceVariant.copy(alpha = 0.55f) }
    }
    val contentColor = if (isHighlight) {
        colors.onPrimaryContainer
    } else {
        colors.onSurfaceVariant
    }

    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small),
            modifier = Modifier.padding(horizontal = WeatherYouSpacing.Large, vertical = WeatherYouSpacing.Small),
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = message,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun LocationSelectList(
    locationsList: List<SearchAutocompleteLocation>,
    addingLocationKey: String?,
    onLocationClick: (SearchAutocompleteLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberLazyListState()
    LazyColumn(
        state = scrollState,
        contentPadding = PaddingValues(top = WeatherYouSpacing.Small, bottom = WeatherYouSpacing.TvPage),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier,
    ) {
        itemsIndexed(
            items = locationsList,
            key = { index, item -> "${item.selectionKey()}_$index" },
        ) { _, item ->
            LocationItem(
                location = item,
                isAdding = addingLocationKey == item.selectionKey(),
                onLocationClick = onLocationClick,
            )
        }
    }
}

@Composable
private fun LocationItem(
    location: SearchAutocompleteLocation,
    isAdding: Boolean,
    onLocationClick: (SearchAutocompleteLocation) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val itemShape = RoundedCornerShape(20.dp)
    val restingContainer = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    val restingBorder = colors.outlineVariant.takeOrElse {
        colors.onSurfaceVariant.copy(alpha = 0.30f)
    }

    TvCard(
        onClick = { onLocationClick(location) },
        shape = CardDefaults.shape(shape = itemShape),
        colors = CardDefaults.colors(
            containerColor = if (isAdding) {
                colors.primaryContainer.copy(alpha = 0.45f)
            } else {
                restingContainer
            },
            contentColor = colors.onSurface,
            focusedContainerColor = colors.primaryContainer.copy(alpha = 0.55f),
            focusedContentColor = colors.onSurface,
        ),
        scale = CardDefaults.scale(focusedScale = 1.02f),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (isAdding) 1.5.dp else 1.dp,
                    color = if (isAdding) colors.primary else restingBorder.copy(alpha = 0.45f),
                ),
                shape = itemShape,
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, colors.primary),
                shape = itemShape,
            ),
        ),
        glow = CardDefaults.glow(
            focusedGlow = Glow(
                elevationColor = colors.primary.copy(alpha = 0.28f),
                elevation = 8.dp,
            ),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Large),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryContainer),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    tint = colors.onSecondaryContainer,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = location.name,
                    color = colors.onSurface,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isAdding) {
                    Text(
                        text = stringResource(Strings.string.updating_location),
                        color = colors.primary,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                    )
                } else if (location.countryCode.isNotBlank()) {
                    Text(
                        text = location.countryCode.uppercase(),
                        color = colors.onSurfaceVariant,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                    )
                }
            }

            if (isAdding) {
                CircularProgressIndicator(
                    color = colors.primary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AddCircleOutline,
                    tint = colors.primary,
                    contentDescription = stringResource(R.string.add_x_location, location.name),
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Preview(device = Devices.TV_1080p)
@Composable
fun AddLocationScreenPreview() {
    WeatherYouTvTheme {
        SearchLocationScreen(
            viewState = AddLocationViewState(
                famousLocationsList = PreviewFamousCities,
            ),
            onQueryChanged = { },
            onSearchButtonClicked = { },
            onLocationClick = { },
            onFamousLocationClicked = { },
            onClearQuery = { },
        )
    }
}

val PreviewFamousCities = listOf(
    City(R.string.new_york, 0.0, 0.0, "", "US", ""),
    City(R.string.los_angeles, 0.0, 0.0, "", "US", ""),
    City(R.string.toronto, 0.0, 0.0, "", "CA", ""),
    City(R.string.vancouver, 0.0, 0.0, "", "CA", ""),
    City(R.string.rio_de_janeiro, 0.0, 0.0, "", "BR", ""),
    City(R.string.sao_paulo, 0.0, 0.0, "", "BR", ""),
)
