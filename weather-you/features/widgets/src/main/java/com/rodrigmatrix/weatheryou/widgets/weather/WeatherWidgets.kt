package com.rodrigmatrix.weatheryou.widgets.weather

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.Action
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.compose
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.currentState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.weather.animated.CurrentAnimatedWeatherWidget
import com.rodrigmatrix.weatheryou.widgets.weather.ui.MoonContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.RainContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ShapeContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.SunContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.TomorrowContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.UvContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WindContent

class RainWidget : WeatherGlanceWidget() {
    override val kind = "rain"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = RainContent(weather)
}

class ShapeWidget : WeatherGlanceWidget() {
    override val kind = "shape"
    override val hasOwnBackground = true

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) =
        ShapeContent(weather, look, ShapeStyle.from(currentState<Preferences>()), onClick)
}

class TomorrowWidget : WeatherGlanceWidget() {
    override val kind = "tomorrow"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = TomorrowContent(weather)
}

class SunWidget : WeatherGlanceWidget() {
    override val kind = "sun"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = SunContent(weather)
}

class WindWidget : WeatherGlanceWidget() {
    override val kind = "wind"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = WindContent(weather)
}

class UvWidget : WeatherGlanceWidget() {
    override val kind = "uv"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = UvContent(weather)
}

class MoonWidget : WeatherGlanceWidget() {
    override val kind = "moon"

    @Composable
    override fun Content(weather: WeatherLocation, look: WidgetLook, onClick: Action) = MoonContent(weather)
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

class SunWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SunWidget()
}

class WindWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WindWidget()
}

class UvWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = UvWidget()
}

class MoonWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MoonWidget()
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
            SunWidget(),
            WindWidget(),
            UvWidget(),
            MoonWidget(),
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

    internal suspend fun update(context: Context, id: GlanceId) {
        val manager = GlanceAppWidgetManager(context)
        all.find { id in manager.getGlanceIds(it.javaClass) }?.update(context, id)
    }

    /** Draws the saved weather right away, without the background job that [update] starts. */
    internal suspend fun drawNow(context: Context, appWidgetId: Int) {
        val manager = android.appwidget.AppWidgetManager.getInstance(context)
        val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        val views = find(context, appWidgetId).compose(
            context = context,
            id = id,
            options = manager.getAppWidgetOptions(appWidgetId),
            state = getAppWidgetState(context, PreferencesGlanceStateDefinition, id),
        )
        manager.updateAppWidget(appWidgetId, views)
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

    /** Whether its settings page was saved before. False while a new widget is being placed. */
    suspend fun isSetUp(context: Context, appWidgetId: Int): Boolean =
        isSetUp(context, GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId))

    internal suspend fun isSetUp(context: Context, id: GlanceId): Boolean =
        WidgetLook.from(getAppWidgetState(context, PreferencesGlanceStateDefinition, id)) != null

    /** The name in analytics of the widget behind [appWidgetId]. */
    fun kind(context: Context, appWidgetId: Int): String = find(context, appWidgetId).kind

    /** The kind of widget behind [appWidgetId], or the forecast when Android does not know it. */
    internal fun find(context: Context, appWidgetId: Int): WeatherGlanceWidget =
        when (android.appwidget.AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider?.className) {
            RainWidgetReceiver::class.java.name -> RainWidget()
            ShapeWidgetReceiver::class.java.name -> ShapeWidget()
            TomorrowWidgetReceiver::class.java.name -> TomorrowWidget()
            SunWidgetReceiver::class.java.name -> SunWidget()
            WindWidgetReceiver::class.java.name -> WindWidget()
            UvWidgetReceiver::class.java.name -> UvWidget()
            MoonWidgetReceiver::class.java.name -> MoonWidget()
            CurrentWeatherWidgetReceiver::class.java.name -> CurrentWeatherWidget()
            else -> CurrentAnimatedWeatherWidget()
        }

    /** Null for widgets that have no shape to choose. */
    suspend fun getShapeStyle(context: Context, appWidgetId: Int): ShapeStyle? {
        val provider = android.appwidget.AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider
        if (provider?.className != ShapeWidgetReceiver::class.java.name) return null
        val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        return ShapeStyle.from(getAppWidgetState(context, PreferencesGlanceStateDefinition, id))
    }

    suspend fun setShapeStyle(context: Context, appWidgetId: Int, style: ShapeStyle) {
        val id = GlanceAppWidgetManager(context).getGlanceIdBy(appWidgetId)
        updateAppWidgetState(context, id) { style.save(it) }
    }
}
