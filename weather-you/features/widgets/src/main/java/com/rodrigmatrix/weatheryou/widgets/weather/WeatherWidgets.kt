package com.rodrigmatrix.weatheryou.widgets.weather

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.animated.CurrentAnimatedWeatherWidget
import com.rodrigmatrix.weatheryou.widgets.weather.ui.RainContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ShapeContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.TomorrowContent

class RainWidget : WeatherGlanceWidget() {
    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = RainContent(weather)
}

class ShapeWidget : WeatherGlanceWidget() {
    override val hasOwnBackground = true

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) =
        ShapeContent(weather, look, onClick)
}

class TomorrowWidget : WeatherGlanceWidget() {
    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = TomorrowContent(weather)
}

class RainWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RainWidget()
}

class ShapeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ShapeWidget()
}

class TomorrowWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TomorrowWidget()
}

/** Everything the app needs to know about the widgets on the home screen. */
object WeatherWidgets {

    private val all: List<WeatherGlanceWidget>
        get() = listOf(
            CurrentAnimatedWeatherWidget(),
            CurrentWeatherWidget(),
            RainWidget(),
            ShapeWidget(),
            TomorrowWidget(),
        )

    internal val AttemptKey = intPreferencesKey("attempt")
    private val EmptyKey = booleanPreferencesKey("empty")

    internal suspend fun attempt(context: Context, id: GlanceId): Int =
        getAppWidgetState(context, PreferencesGlanceStateDefinition, id)[AttemptKey] ?: 0

    internal suspend fun setEmpty(context: Context, id: GlanceId, isEmpty: Boolean) {
        if (getAppWidgetState(context, PreferencesGlanceStateDefinition, id)[EmptyKey] == isEmpty) return
        updateAppWidgetState(context, id) { it[EmptyKey] = isEmpty }
    }

    /**
     * Loads widgets that have no weather yet, for example because they were added before the first city.
     * Widgets that already show weather are left alone, so this costs nothing for most people.
     */
    suspend fun retryEmpty(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        all.forEach { widget ->
            manager.getGlanceIds(widget.javaClass).forEach { id ->
                val state = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
                if (state[EmptyKey] == true) {
                    updateAppWidgetState(context, id) { it[AttemptKey] = (it[AttemptKey] ?: 0) + 1 }
                    widget.update(context, id)
                }
            }
        }
    }

    internal fun appWidgetId(context: Context, id: GlanceId): Int = GlanceAppWidgetManager(context).getAppWidgetId(id)

    internal suspend fun update(context: Context, appWidgetId: Int) =
        update(context, GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId))

    internal suspend fun update(context: Context, id: GlanceId) {
        val manager = GlanceAppWidgetManager(context)
        all.find { id in manager.getGlanceIds(it.javaClass) }?.update(context, id)
    }

    suspend fun updateAll(context: Context) = all.forEach { it.updateAll(context) }

    suspend fun getLook(context: Context, appWidgetId: Int): WidgetLook {
        val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        val saved = WidgetLook.from(getAppWidgetState(context, PreferencesGlanceStateDefinition, id))
        val provider = android.appwidget.AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider
        val isWallpaperByDefault = provider?.className == CurrentWeatherWidgetReceiver::class.java.name
        return saved ?: if (isWallpaperByDefault) WidgetLook.Wallpaper else WidgetLook.Sky
    }

    suspend fun setLook(context: Context, appWidgetId: Int, look: WidgetLook) {
        val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        updateAppWidgetState(context, id) { it[WidgetLook.Key] = look.name }
    }
}
