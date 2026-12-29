package com.rodrigmatrix.weatheryou.wearos.tiles

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ActionBuilders.launchAction
import androidx.wear.protolayout.ActionBuilders.stringExtra
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.basicImage
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.layout.spacer
import androidx.wear.protolayout.material3.ColorScheme
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.tiles.Material3TileService
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.types.LayoutColor
import androidx.wear.protolayout.types.argb
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tile
import androidx.wear.tiles.timeline
import androidx.wear.tiles.timelineEntry
import com.rodrigmatrix.weatheryou.wearos.R
import com.rodrigmatrix.weatheryou.wearos.presentation.MainActivity
import com.rodrigmatrix.weatheryou.wearos.presentation.details.WearDetailSection
import com.rodrigmatrix.weatheryou.wearos.surfaces.EXTRA_SECTION
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchSurfaces
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeather
import com.rodrigmatrix.weatheryou.wearos.surfaces.WatchWeatherSource
import com.rodrigmatrix.weatheryou.wearos.theme.WearM3ColorScheme
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.minutes

/** Every tile in the manifest, to refresh them together. */
val weatherTiles: List<Class<out WeatherTileService>> = listOf(
    CurrentWeatherTileService::class.java,
    HourlyTileService::class.java,
    DailyTileService::class.java,
    PrecipitationTileService::class.java,
    ConditionsTileService::class.java,
)

/** Uses the colors of the watch when it has them, and the ones of the app otherwise. */
abstract class WeatherTileService : Material3TileService(defaultColorScheme = AppColorScheme), KoinComponent {

    private val weatherSource: WatchWeatherSource by inject()

    protected abstract fun MaterialScope.weatherLayout(weather: WatchWeather): LayoutElement

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): Tile {
        WatchSurfaces.onShown(this@WeatherTileService)
        val layout = weatherSource.load()?.let { weatherLayout(it) } ?: openAppLayout()
        return tile(timeline(timelineEntry(layout)), freshness = 30.minutes)
    }

    protected fun open(section: WearDetailSection? = null): Clickable = clickable(
        action = launchAction(
            android.content.ComponentName(this, MainActivity::class.java),
            mapOf(EXTRA_SECTION to stringExtra(section?.name.orEmpty())),
        ),
        id = section?.name ?: "home",
    )

    /** Without a city, or without WeatherYou Plus. The app explains which one it is. */
    private fun MaterialScope.openAppLayout() = primaryLayout(
        titleSlot = { text(getString(R.string.app_name).layoutString) },
        mainSlot = {
            text(
                text = getString(R.string.surface_open_app).layoutString,
                typography = Typography.BODY_LARGE,
                maxLines = 3,
            )
        },
        bottomSlot = {
            textEdgeButton(onClick = open()) { text(getString(R.string.surface_open).layoutString) }
        },
    )
}

/** Watches at least this wide have room for more, as in the Wear OS design guidance. */
private const val LARGE_SCREEN_DP = 225

internal val MaterialScope.isLargeScreen: Boolean get() = deviceConfiguration.screenWidthDp >= LARGE_SCREEN_DP

internal fun MaterialScope.weatherImage(@DrawableRes icon: Int, size: Float, tint: LayoutColor? = null) =
    protoLayoutScope.basicImage(
        resource = imageResource(androidImageResource(icon)),
        width = dp(size),
        height = dp(size),
        tintColor = tint,
    )

internal fun verticalSpace(size: Float) = spacer(height = dp(size))

internal fun horizontalSpace(size: Float) = spacer(width = dp(size))

private val Color.layoutColor: LayoutColor get() = toArgb().argb

private val AppColorScheme = with(WearM3ColorScheme) {
    ColorScheme(
        primary = primary.layoutColor,
        primaryDim = primaryDim.layoutColor,
        primaryContainer = primaryContainer.layoutColor,
        onPrimary = onPrimary.layoutColor,
        onPrimaryContainer = onPrimaryContainer.layoutColor,
        secondary = secondary.layoutColor,
        secondaryDim = secondaryDim.layoutColor,
        secondaryContainer = secondaryContainer.layoutColor,
        onSecondary = onSecondary.layoutColor,
        onSecondaryContainer = onSecondaryContainer.layoutColor,
        tertiary = tertiary.layoutColor,
        tertiaryDim = tertiaryDim.layoutColor,
        tertiaryContainer = tertiaryContainer.layoutColor,
        onTertiary = onTertiary.layoutColor,
        onTertiaryContainer = onTertiaryContainer.layoutColor,
        surfaceContainerLow = surfaceContainerLow.layoutColor,
        surfaceContainer = surfaceContainer.layoutColor,
        surfaceContainerHigh = surfaceContainerHigh.layoutColor,
        onSurface = onSurface.layoutColor,
        onSurfaceVariant = onSurfaceVariant.layoutColor,
        outline = outline.layoutColor,
        outlineVariant = outlineVariant.layoutColor,
        onBackground = onBackground.layoutColor,
    )
}
