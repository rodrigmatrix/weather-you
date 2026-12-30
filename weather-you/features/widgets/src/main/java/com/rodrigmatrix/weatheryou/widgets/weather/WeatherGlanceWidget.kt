package com.rodrigmatrix.weatheryou.widgets.weather

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.usecase.DeleteWidgetLocationUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetAppSettingsUseCase
import com.rodrigmatrix.weatheryou.domain.usecase.GetWidgetTemperatureUseCase
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.ui.LocalWidgetColors
import com.rodrigmatrix.weatheryou.widgets.weather.ui.Message
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetBackground
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val FIRST_LOAD_MILLIS = 20_000L

/** Loads the weather of one widget and draws it. Each kind of widget only adds its content. */
abstract class WeatherGlanceWidget(val defaultLook: WidgetLook = WidgetLook.Sky) : GlanceAppWidget(), KoinComponent {

    /** Its name in analytics. */
    abstract val kind: String

    // The layouts count hours and days from the real size, so they need it exactly.
    override val sizeMode: SizeMode = SizeMode.Exact

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    private val getWidgetTemperatureUseCase by inject<GetWidgetTemperatureUseCase>()
    private val getAppSettingsUseCase by inject<GetAppSettingsUseCase>()
    private val deleteWidgetLocationUseCase by inject<DeleteWidgetLocationUseCase>()
    private val analytics by inject<Analytics>()

    /** Whether the content draws its own background shape. */
    protected open val hasOwnBackground: Boolean = false

    @Composable
    protected abstract fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action)

    /** The widget as the home screen shows it, for the settings page. */
    @Composable
    internal fun Preview(weather: WeatherLocation, look: WidgetLook, onClick: Action) {
        CompositionLocalProvider(LocalWidgetColors provides WidgetColors.of(look, weather.isDaylight)) {
            GlanceTheme {
                if (hasOwnBackground) {
                    Content(weather, look, onClick)
                } else {
                    WidgetBackground(look, weather, onClick) { Content(weather, look, onClick) }
                }
            }
        }
    }

    private sealed interface State {
        data object Loading : State
        data class Loaded(val weather: WeatherLocation?) : State
    }

    override suspend fun provideGlance(context: Context, id: GlanceId): Unit = coroutineScope {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(id).toString()
        val state = MutableStateFlow<State>(State.Loading)
        val attempt = MutableStateFlow(WeatherWidgets.attempt(context, id))
        launch {
            attempt.collectLatest {
                getWidgetTemperatureUseCase(widgetId)
                    .onEach { WeatherWidgets.setEmpty(context, id, isEmpty = it == null) }
                    .catch {
                        WeatherWidgets.setEmpty(context, id, isEmpty = true)
                        emit(null)
                    }
                    .collect { weather ->
                        // Keep showing the last weather when a refresh finds nothing.
                        if (weather != null || state.value == State.Loading) state.value = State.Loaded(weather)
                    }
            }
        }
        val settings = getAppSettingsUseCase().catch { emit(AppSettings.DEFAULT) }
        val firstSettings = settings.firstOrNull() ?: AppSettings.DEFAULT
        // Until this returns the home screen keeps the previous picture instead of flashing "Loading".
        withTimeoutOrNull(FIRST_LOAD_MILLIS) { state.first { it != State.Loading } }
        provideContent {
            val current by state.collectAsState()
            val appSettings by settings.collectAsState(firstSettings)
            val preferences = currentState<Preferences>()
            val look = WidgetLook.from(preferences) ?: defaultLook
            // This runs for a while after drawing, so a new attempt has to reach the loader above.
            val latestAttempt = preferences[WeatherWidgets.AttemptKey] ?: 0
            LaunchedEffect(latestAttempt) { attempt.value = latestAttempt }
            val weather = (current as? State.Loaded)?.weather
            val onClick = openMainActivity(context, weather, kind)
            val previewHour = weather?.previewHour(preferences)
            val shownWeather = weather?.at(previewHour)
            // Without weather there is no sky to draw, so messages use the wallpaper colours.
            val shownLook = if (weather == null) WidgetLook.Wallpaper else look
            CompositionLocalProvider(
                LocalWeatherYouAppSettings provides appSettings,
                LocalWidgetColors provides WidgetColors.of(shownLook, shownWeather?.isDaylight ?: true),
                LocalPreviewHour provides previewHour,
                LocalAppWidgetId provides widgetId.toInt(),
            ) {
                GlanceTheme {
                    when {
                        weather == null -> WidgetBackground(shownLook, null, onClick) {
                            val text = if (current == State.Loading) R.string.widget_loading else R.string.widget_no_data
                            Message(context.getString(text))
                        }
                        hasOwnBackground -> Content(weather, look, onClick)
                        else -> WidgetBackground(look, shownWeather, onClick) { Content(weather, look, onClick) }
                    }
                }
            }
        }
    }

    override suspend fun onDelete(context: Context, glanceId: GlanceId) {
        val widgetId = GlanceAppWidgetManager(context).getAppWidgetId(glanceId).toString()
        // Leaving the settings page of a new widget deletes it too, but it was never added.
        if (runCatching { WeatherWidgets.isSetUp(context, glanceId) }.getOrDefault(false)) {
            analytics.log(AnalyticsEvent.WIDGET_REMOVED, AnalyticsParam.WIDGET_KIND to kind)
        }
        runCatching { deleteWidgetLocationUseCase(widgetId).firstOrNull() }
        super.onDelete(context, glanceId)
    }
}
