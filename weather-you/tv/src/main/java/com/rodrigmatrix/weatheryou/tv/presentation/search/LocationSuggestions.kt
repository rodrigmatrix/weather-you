package com.rodrigmatrix.weatheryou.tv.presentation.search

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.tv.components.TvCard
import com.rodrigmatrix.weatheryou.tv.presentation.theme.WeatherYouTvTheme

private val TvCityCardShape = RoundedCornerShape(24.dp)

private val TvCityTwilightGradients: List<List<Color>> = listOf(
    listOf(Color(0xFF10254D), Color(0xFF1F4B8A), Color(0xFF3E7CB8)), // Deep cobalt twilight
    listOf(Color(0xFF3B1E3D), Color(0xFF8A3E4B), Color(0xFFD97E4A)), // Warm amber dusk
    listOf(Color(0xFF0E2C36), Color(0xFF1A5666), Color(0xFF3E8E9E)), // Alpine teal
    listOf(Color(0xFF1F1B42), Color(0xFF4B3372), Color(0xFF9C5D8A)), // Sakura indigo
    listOf(Color(0xFF142230), Color(0xFF28425C), Color(0xFF4C7294)), // Ocean slate
    listOf(Color(0xFF102924), Color(0xFF1F5447), Color(0xFF458775)), // Misty emerald
    listOf(Color(0xFF2C1E2E), Color(0xFF6E3B42), Color(0xFFB86B43)), // Golden terracotta
    listOf(Color(0xFF141736), Color(0xFF2B2F66), Color(0xFF565896)), // Midnight violet
)

@Composable
fun LocationSuggestions(
    suggestions: List<City>,
    onLocationClick: (City) -> Unit,
    modifier: Modifier = Modifier,
    addingCityName: Int? = null,
    isLoading: Boolean = false,
) {
    val colors = WeatherYouTheme.colorScheme

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.famous_cities),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = colors.primary,
            modifier = Modifier.padding(top = WeatherYouSpacing.Small, bottom = 10.dp),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Large),
            contentPadding = PaddingValues(top = 10.dp, bottom = WeatherYouSpacing.TvPage),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(
                items = suggestions,
                key = { index, city -> "${city.name}_${city.countryCode}_$index" },
            ) { index, location ->
                val gradient = remember(location.name, index) {
                    TvCityTwilightGradients[index % TvCityTwilightGradients.size]
                }
                LocationRow(
                    location = location,
                    gradient = gradient,
                    isAdding = addingCityName == location.name && isLoading,
                    onLocationClick = onLocationClick,
                )
            }
        }
    }
}

@Composable
fun LocationRow(
    location: City,
    gradient: List<Color>,
    onLocationClick: (City) -> Unit,
    modifier: Modifier = Modifier,
    isAdding: Boolean = false,
) {
    val colors = WeatherYouTheme.colorScheme
    val cityName = stringResource(location.name)

    TvCard(
        onClick = { onLocationClick(location) },
        shape = CardDefaults.shape(shape = TvCityCardShape),
        colors = CardDefaults.colors(
            containerColor = gradient.first(),
            contentColor = Color.White,
            focusedContainerColor = gradient.first(),
            focusedContentColor = Color.White,
        ),
        scale = CardDefaults.scale(focusedScale = 1.04f),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (isAdding) 2.dp else 1.dp,
                    color = if (isAdding) colors.primary else Color.White.copy(alpha = 0.16f),
                ),
                shape = TvCityCardShape,
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, colors.primary),
                shape = TvCityCardShape,
            ),
        ),
        glow = CardDefaults.glow(
            focusedGlow = Glow(
                elevationColor = colors.primary.copy(alpha = 0.35f),
                elevation = 10.dp,
            ),
        ),
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.65f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(TvCityCardShape),
        ) {
            // Curated atmospheric twilight backdrop so cards never show broken or blank rectangles
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(colors = gradient)),
            )

            if (location.image.isNotBlank()) {
                AsyncImage(
                    model = location.image,
                    contentScale = ContentScale.Crop,
                    contentDescription = stringResource(R.string.image_of_city, cityName),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Smooth bottom dark scrim for rock-solid white text & pill contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.38f to Color.Transparent,
                            0.74f to Color(0x8A060C18),
                            1.0f to Color(0xCC060C18),
                        ),
                    ),
            )

            // Subtle translucent overlay when this city is being added
            androidx.compose.animation.AnimatedVisibility(
                visible = isAdding,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x52060C18)),
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = WeatherYouSpacing.CardHorizontal, vertical = WeatherYouSpacing.CardVertical),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = cityName,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (location.countryCode.isNotBlank()) {
                        Text(
                            text = location.countryCode.uppercase(),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isAdding) colors.primaryContainer else Color(0x99060C18),
                        )
                        .border(
                            width = 1.dp,
                            color = if (isAdding) {
                                colors.primary
                            } else {
                                Color.White.copy(alpha = 0.30f)
                            },
                            shape = CircleShape,
                        ),
                ) {
                    if (isAdding) {
                        CircularProgressIndicator(
                            color = colors.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.add_x_location, cityName),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview(device = Devices.TV_1080p, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LocationSuggestionsPreview() {
    WeatherYouTvTheme {
        LocationSuggestions(
            suggestions = PreviewFamousCities,
            onLocationClick = { },
            modifier = Modifier.padding(horizontal = WeatherYouSpacing.TvPage),
        )
    }
}
