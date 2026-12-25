package com.rodrigmatrix.weatheryou.addlocation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.rodrigmatrix.weatheryou.addlocation.preview.PreviewFamousCities
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveStaggeredEntrance
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import com.rodrigmatrix.weatheryou.domain.R as Strings

private enum class AddLocationContentState {
    Loading,
    SearchResults,
    Empty,
    Discovery,
}

private fun SearchAutocompleteLocation.selectionKey(): String = "${name}_${lat}_${long}"

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAddLocationScreen(
    viewState: AddLocationViewState,
    onQueryChanged: (String) -> Unit,
    onLocationClick: (SearchAutocompleteLocation?) -> Unit,
    onFamousLocationClicked: (City) -> Unit,
    onClearQuery: () -> Unit,
    onSearchButtonClicked: () -> Unit,
    onDismiss: () -> Unit = onClearQuery,
    modifier: Modifier = Modifier,
) {
    val resultsFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var addingSearchLocationKey by remember { mutableStateOf<String?>(null) }
    var addingFamousCityName by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(viewState.isLoading) {
        if (!viewState.isLoading) {
            addingSearchLocationKey = null
            addingFamousCityName = null
        }
    }

    val isAddingLocation = addingSearchLocationKey != null || addingFamousCityName != null
    val isSearchLoading = viewState.isLoading && !isAddingLocation

    val contentState = when {
        isSearchLoading -> AddLocationContentState.Loading
        viewState.locationsList.isNotEmpty() && viewState.searchText.isNotEmpty() -> AddLocationContentState.SearchResults
        viewState.showEmptyState -> AddLocationContentState.Empty
        else -> AddLocationContentState.Discovery
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ExpressiveSearchHeader(
                query = viewState.searchText,
                isLoading = isSearchLoading,
                onQueryChange = onQueryChanged,
                onClearQuery = {
                    addingSearchLocationKey = null
                    addingFamousCityName = null
                    if (viewState.searchText.isNotEmpty()) {
                        onQueryChanged("")
                    } else {
                        onClearQuery()
                    }
                },
                onBackClick = {
                    keyboardController?.hide()
                    onDismiss()
                },
                onSearchClick = {
                    addingSearchLocationKey = null
                    addingFamousCityName = null
                    keyboardController?.hide()
                    onSearchButtonClicked()
                },
                onMoveFocusDown = {
                    runCatching { resultsFocusRequester.requestFocus() }
                },
                modifier = Modifier.statusBarsPadding(),
            )
        },
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) { paddingValues ->
        val spatialFloatSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
        val spatialOffsetSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<IntOffset>()
        val effectsFloatSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            ExpressiveQueryHintBanner(
                showKeepTyping = viewState.showKeepTyping && !viewState.isLoading,
                showClickToSearch = viewState.showClickToSearch && !viewState.isLoading,
                onSearchClick = {
                    addingSearchLocationKey = null
                    addingFamousCityName = null
                    keyboardController?.hide()
                    onSearchButtonClicked()
                },
            )

            AnimatedContent(
                targetState = contentState,
                transitionSpec = {
                    (fadeIn(animationSpec = effectsFloatSpec) +
                        scaleIn(initialScale = 0.96f, animationSpec = spatialFloatSpec) +
                        slideInVertically(animationSpec = spatialOffsetSpec) { it / 16 }) togetherWith
                        (fadeOut(animationSpec = effectsFloatSpec) +
                            scaleOut(targetScale = 0.98f, animationSpec = effectsFloatSpec))
                },
                label = "addLocationContentTransition",
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
            ) { state ->
                when (state) {
                    AddLocationContentState.Loading -> {
                        ExpressiveLoadingState(
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    AddLocationContentState.SearchResults -> {
                        ExpressiveSearchResultsList(
                            locations = viewState.locationsList,
                            addingLocationKey = addingSearchLocationKey,
                            onLocationClick = { location ->
                                if (addingSearchLocationKey == null && addingFamousCityName == null) {
                                    addingSearchLocationKey = location.selectionKey()
                                    keyboardController?.hide()
                                    onLocationClick(location)
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .focusRequester(resultsFocusRequester),
                        )
                    }

                    AddLocationContentState.Empty -> {
                        ExpressiveEmptySearchState(
                            query = viewState.searchText,
                            onClearQuery = { onQueryChanged("") },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    AddLocationContentState.Discovery -> {
                        ExpressiveFamousCitiesGrid(
                            cities = viewState.famousLocationsList,
                            addingCityName = addingFamousCityName,
                            onCityClick = { city ->
                                if (addingFamousCityName == null && addingSearchLocationKey == null) {
                                    addingFamousCityName = city.name
                                    keyboardController?.hide()
                                    onFamousLocationClicked(city)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveSearchHeader(
    query: String,
    isLoading: Boolean,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMoveFocusDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }

    val fastSpatialDp = WeatherYouExpressiveTokens.fastSpatialSpec<androidx.compose.ui.unit.Dp>()
    val effectsColor = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>()
    val fastSpatialFloat = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
    val effectsFloat = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()

    val cornerRadius by animateDpAsState(
        targetValue = if (isFocused) 22.dp else 30.dp,
        animationSpec = fastSpatialDp,
        label = "searchBarCorner",
    )
    val horizontalPadding by animateDpAsState(
        targetValue = if (isFocused) 12.dp else 16.dp,
        animationSpec = fastSpatialDp,
        label = "searchBarHorizontalPadding",
    )
    val tonalElevation by animateDpAsState(
        targetValue = if (isFocused) 6.dp else 2.dp,
        animationSpec = fastSpatialDp,
        label = "searchBarElevation",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = effectsColor,
        label = "searchBarContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        },
        animationSpec = effectsColor,
        label = "searchBarBorder",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
    ) {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(cornerRadius),
            tonalElevation = tonalElevation,
            border = BorderStroke(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = borderColor,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .onKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyUp && keyEvent.key == Key.DirectionDown) {
                        onMoveFocusDown()
                    }
                    false
                },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(Strings.string.back),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(Strings.string.search_location),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Search,
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { onSearchClick() },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused },
                    )
                }

                AnimatedVisibility(
                    visible = query.isNotEmpty() && !isLoading,
                    enter = fadeIn(effectsFloat) + scaleIn(initialScale = 0.7f, animationSpec = fastSpatialFloat),
                    exit = fadeOut(effectsFloat) + scaleOut(targetScale = 0.7f, animationSpec = effectsFloat),
                ) {
                    IconButton(onClick = onClearQuery) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(Strings.string.cancel),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                AnimatedContent(
                    targetState = when {
                        isLoading -> 0
                        query.isNotEmpty() -> 1
                        else -> 2
                    },
                    transitionSpec = {
                        (fadeIn(effectsFloat) + scaleIn(initialScale = 0.75f, animationSpec = fastSpatialFloat)) togetherWith
                            (fadeOut(effectsFloat) + scaleOut(targetScale = 0.75f, animationSpec = effectsFloat))
                    },
                    label = "searchBarTrailingAction",
                ) { trailingState ->
                    when (trailingState) {
                        0 -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(40.dp),
                            ) {
                                LoadingIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        1 -> {
                            Surface(
                                onClick = onSearchClick,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = stringResource(Strings.string.label_search),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }

                        else -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveQueryHintBanner(
    showKeepTyping: Boolean,
    showClickToSearch: Boolean,
    onSearchClick: () -> Unit,
) {
    val visible = showKeepTyping || showClickToSearch
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(WeatherYouExpressiveTokens.defaultEffectsSpec()) +
            expandVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()),
        exit = fadeOut(WeatherYouExpressiveTokens.defaultEffectsSpec()) +
            shrinkVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()),
    ) {
        val text = if (showClickToSearch) {
            stringResource(Strings.string.click_to_search)
        } else {
            stringResource(Strings.string.keep_typing)
        }
        val containerColor = if (showClickToSearch) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
        val contentColor = if (showClickToSearch) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            if (showClickToSearch) {
                Surface(
                    onClick = onSearchClick,
                    shape = CircleShape,
                    color = containerColor,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = contentColor,
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = containerColor,
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = contentColor,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveLoadingState(
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(32.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.size(84.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    LoadingIndicator(
                        modifier = Modifier.size(52.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(
                text = stringResource(Strings.string.updating_location),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExpressiveEmptySearchState(
    query: String,
    onClearQuery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(horizontal = 24.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(Strings.string.no_results_found),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (query.isNotBlank()) {
                    Text(
                        text = "\"$query\"",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.SansSerif,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    FilledTonalButton(
                        onClick = onClearQuery,
                        shape = CircleShape,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(Strings.string.cancel),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSearchResultsList(
    locations: List<SearchAutocompleteLocation>,
    addingLocationKey: String?,
    onLocationClick: (SearchAutocompleteLocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val isAnyAdding = addingLocationKey != null
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier.navigationBarsPadding(),
    ) {
        itemsIndexed(
            items = locations,
            key = { index, item -> "${item.name}_${item.lat}_${item.long}_$index" },
        ) { index, location ->
            val isAdding = addingLocationKey == location.selectionKey()
            val isDimmed = isAnyAdding && !isAdding
            ExpressiveStaggeredEntrance(
                index = index,
                animationKey = locations,
            ) {
                ExpressiveSegmentedLocationItem(
                    location = location,
                    index = index,
                    totalCount = locations.size,
                    isAdding = isAdding,
                    isDimmed = isDimmed,
                    enabled = !isAnyAdding,
                    onClick = { onLocationClick(location) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveSegmentedLocationItem(
    location: SearchAutocompleteLocation,
    index: Int,
    totalCount: Int,
    isAdding: Boolean,
    isDimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val fastSpatialFloat = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
    val fastSpatialDp = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>()
    val effectsFloat = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()
    val effectsColor = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed && enabled -> 0.97f
            else -> 1f
        },
        animationSpec = fastSpatialFloat,
        label = "resultItemScale",
    )
    val rowAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.55f else 1f,
        animationSpec = effectsFloat,
        label = "resultItemAlpha",
    )

    val isFirst = index == 0
    val isLast = index == totalCount - 1
    val targetTopRadius = if (isFirst) 24.dp else 8.dp
    val targetBottomRadius = if (isLast) 24.dp else 8.dp

    val topRadius by animateDpAsState(
        targetValue = when {
            isAdding -> 18.dp
            isPressed && enabled -> 16.dp
            else -> targetTopRadius
        },
        animationSpec = fastSpatialDp,
        label = "resultItemTopCorner",
    )
    val bottomRadius by animateDpAsState(
        targetValue = when {
            isAdding -> 18.dp
            isPressed && enabled -> 16.dp
            else -> targetBottomRadius
        },
        animationSpec = fastSpatialDp,
        label = "resultItemBottomCorner",
    )
    val tonalElevation by animateDpAsState(
        targetValue = if (isAdding) 4.dp else 0.dp,
        animationSpec = fastSpatialDp,
        label = "resultItemElevation",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isAdding) 1.5.dp else 0.dp,
        animationSpec = fastSpatialDp,
        label = "resultItemBorderWidth",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isAdding) {
            MaterialTheme.colorScheme.primary
        } else {
            Color.Transparent
        },
        animationSpec = effectsColor,
        label = "resultItemBorderColor",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            isAdding -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            isPressed && enabled -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = effectsColor,
        label = "resultItemContainer",
    )

    val shape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius,
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        tonalElevation = tonalElevation,
        border = if (borderWidth > 0.dp) BorderStroke(borderWidth, borderColor) else null,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .alpha(rowAlpha),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = location.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                AnimatedContent(
                    targetState = isAdding,
                    transitionSpec = {
                        fadeIn(effectsFloat) togetherWith fadeOut(effectsFloat)
                    },
                    label = "resultItemSubtitle",
                ) { adding ->
                    if (adding) {
                        Text(
                            text = stringResource(Strings.string.updating_location),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else if (location.countryCode.isNotBlank()) {
                        Text(
                            text = location.countryCode.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = isAdding,
                        transitionSpec = {
                            (fadeIn(effectsFloat) + scaleIn(initialScale = 0.65f, animationSpec = fastSpatialFloat)) togetherWith
                                (fadeOut(effectsFloat) + scaleOut(targetScale = 0.65f, animationSpec = effectsFloat))
                        },
                        label = "resultItemTrailingIcon",
                    ) { adding ->
                        if (adding) {
                            LoadingIndicator(
                                modifier = Modifier.size(28.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(Strings.string.add_x_location, location.name),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveFamousCitiesGrid(
    cities: List<City>,
    addingCityName: Int?,
    onCityClick: (City) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val isAnyAdding = addingCityName != null

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        state = gridState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.navigationBarsPadding(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(Strings.string.famous_cities),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        itemsIndexed(
            items = cities,
            key = { index, city -> "${city.name}_${city.countryCode}_$index" },
        ) { index, city ->
            val isAdding = addingCityName == city.name
            val isDimmed = isAnyAdding && !isAdding
            ExpressiveStaggeredEntrance(
                index = index,
                animationKey = "famous_cities",
            ) {
                ExpressiveFamousCityCard(
                    city = city,
                    isAdding = isAdding,
                    isDimmed = isDimmed,
                    enabled = !isAnyAdding,
                    onClick = { onCityClick(city) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveFamousCityCard(
    city: City,
    isAdding: Boolean,
    isDimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cityName = stringResource(city.name)

    val fastSpatialFloat = WeatherYouExpressiveTokens.fastSpatialSpec<Float>()
    val fastSpatialDp = WeatherYouExpressiveTokens.fastSpatialSpec<Dp>()
    val effectsFloat = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()
    val effectsColor = WeatherYouExpressiveTokens.defaultEffectsSpec<Color>()

    val scale by animateFloatAsState(
        targetValue = when {
            isAdding -> 0.97f
            isPressed && enabled -> 0.95f
            else -> 1f
        },
        animationSpec = fastSpatialFloat,
        label = "famousCityScale",
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (isDimmed) 0.55f else 1f,
        animationSpec = effectsFloat,
        label = "famousCityAlpha",
    )
    val cornerRadius by animateDpAsState(
        targetValue = when {
            isAdding -> 20.dp
            isPressed && enabled -> 16.dp
            else -> 26.dp
        },
        animationSpec = fastSpatialDp,
        label = "famousCityCorner",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isAdding) 2.dp else 1.dp,
        animationSpec = fastSpatialDp,
        label = "famousCityBorderWidth",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isAdding) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        },
        animationSpec = effectsColor,
        label = "famousCityBorderColor",
    )
    val badgeSize by animateDpAsState(
        targetValue = if (isAdding) 40.dp else 32.dp,
        animationSpec = fastSpatialDp,
        label = "famousCityBadgeSize",
    )
    val badgeContainerColor by animateColorAsState(
        targetValue = if (isAdding) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
        },
        animationSpec = effectsColor,
        label = "famousCityBadgeContainer",
    )
    val badgeShadowElevation by animateDpAsState(
        targetValue = if (isAdding) 6.dp else 0.dp,
        animationSpec = fastSpatialDp,
        label = "famousCityBadgeGlow",
    )
    val badgeBorderColor by animateColorAsState(
        targetValue = if (isAdding) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        } else {
            Color.Transparent
        },
        animationSpec = effectsColor,
        label = "famousCityBadgeBorder",
    )

    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = borderWidth,
            color = borderColor,
        ),
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.32f)
            .scale(scale)
            .alpha(cardAlpha),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Tonal gradient backdrop visible while image loads or in previews
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primaryContainer,
                            ),
                        ),
                    ),
            )

            if (city.image.isNotBlank()) {
                AsyncImage(
                    model = city.image,
                    contentScale = ContentScale.Crop,
                    contentDescription = stringResource(Strings.string.image_of_city, cityName),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                )
            }

            // Contrast scrim for legible city typography
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.08f),
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.72f),
                            ),
                        ),
                    ),
            )

            // Soft frosted overlay scrim while this city is being added
            AnimatedVisibility(
                visible = isAdding,
                enter = fadeIn(animationSpec = effectsFloat),
                exit = fadeOut(animationSpec = effectsFloat),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.30f),
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                                ),
                            ),
                        ),
                )
            }

            // Top-end tactile Add badge morphing into M3E LoadingIndicator pill
            Surface(
                shape = CircleShape,
                color = badgeContainerColor,
                shadowElevation = badgeShadowElevation,
                border = if (isAdding) BorderStroke(1.dp, badgeBorderColor) else null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(badgeSize),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = isAdding,
                        transitionSpec = {
                            (fadeIn(effectsFloat) + scaleIn(initialScale = 0.6f, animationSpec = fastSpatialFloat)) togetherWith
                                (fadeOut(effectsFloat) + scaleOut(targetScale = 0.6f, animationSpec = effectsFloat))
                        },
                        label = "famousCityBadgeContent",
                    ) { adding ->
                        if (adding) {
                            LoadingIndicator(
                                modifier = Modifier.size(28.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(Strings.string.add_x_location, cityName),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Bottom city name and country code pill
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = cityName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (city.countryCode.isNotBlank()) {
                    Text(
                        text = city.countryCode.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
            }
        }
    }
}

@Preview(name = "Discovery Light")
@Preview(name = "Discovery Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Discovery Tablet", device = Devices.PIXEL_C)
@Composable
private fun ExpressiveAddLocationDiscoveryPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.System,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveAddLocationScreen(
            viewState = AddLocationViewState(
                famousLocationsList = PreviewFamousCities,
            ),
            onQueryChanged = {},
            onLocationClick = {},
            onFamousLocationClicked = {},
            onClearQuery = {},
            onSearchButtonClicked = {},
        )
    }
}

@Preview(name = "Search Results Light")
@Preview(name = "Search Results Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExpressiveAddLocationResultsPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.System,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveAddLocationScreen(
            viewState = AddLocationViewState(
                searchText = "San",
                locationsList = listOf(
                    SearchAutocompleteLocation("San Francisco, CA, USA", 37.77, -122.41, "US", "America/Los_Angeles"),
                    SearchAutocompleteLocation("San Diego, CA, USA", 32.71, -117.16, "US", "America/Los_Angeles"),
                    SearchAutocompleteLocation("Santiago, Chile", -33.44, -70.66, "CL", "America/Santiago"),
                ),
                famousLocationsList = PreviewFamousCities,
            ),
            onQueryChanged = {},
            onLocationClick = {},
            onFamousLocationClicked = {},
            onClearQuery = {},
            onSearchButtonClicked = {},
        )
    }
}

@Preview(name = "Loading State")
@Composable
private fun ExpressiveAddLocationLoadingPreview() {
    WeatherYouTheme(
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveAddLocationScreen(
            viewState = AddLocationViewState(
                searchText = "Tokyo",
                isLoading = true,
            ),
            onQueryChanged = {},
            onLocationClick = {},
            onFamousLocationClicked = {},
            onClearQuery = {},
            onSearchButtonClicked = {},
        )
    }
}

@Preview(name = "Empty State")
@Composable
private fun ExpressiveAddLocationEmptyPreview() {
    WeatherYouTheme(
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveAddLocationScreen(
            viewState = AddLocationViewState(
                searchText = "Atlantis",
                showEmptyState = true,
            ),
            onQueryChanged = {},
            onLocationClick = {},
            onFamousLocationClicked = {},
            onClearQuery = {},
            onSearchButtonClicked = {},
        )
    }
}
