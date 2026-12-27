@file:OptIn(ExperimentalGlanceRemoteViewsApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.widgets.weather

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.viewinterop.AndroidView
import androidx.glance.GlanceTheme
import androidx.glance.action.action
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import com.rodrigmatrix.weatheryou.components.extensions.getGradientList
import com.rodrigmatrix.weatheryou.core.state.LocalWeatherYouAppSettings
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.widgets.R
import com.rodrigmatrix.weatheryou.widgets.weather.ui.LocalWidgetColors
import com.rodrigmatrix.weatheryou.widgets.weather.ui.ShapeContent
import com.rodrigmatrix.weatheryou.widgets.weather.ui.WidgetColors
import com.rodrigmatrix.weatheryou.widgets.weather.ui.fitted

private val SmallestSide = 110.dp
private val DefaultSide = 160.dp
private val LargestShape = 240.dp

/**
 * The widget behind [appWidgetId] with settings that are not saved yet. It is drawn by the same code as
 * the one on the home screen, at the same size as far as that fits.
 */
@Composable
fun WidgetPreview(
    appWidgetId: Int,
    weather: WeatherLocation,
    look: WidgetLook,
    /** Null when the widget has no shape to choose. */
    shape: WidgetShape?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val settings = LocalWeatherYouAppSettings.current
    val widget = remember(appWidgetId) { WeatherWidgets.find(context, appWidgetId) }
    val placedSize = remember(appWidgetId) { placedSize(context, appWidgetId) }
    val glance = remember { GlanceRemoteViews() }
    var views by remember { mutableStateOf<RemoteViews?>(null) }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val size = if (shape != null) {
            min(min(maxWidth, maxHeight), LargestShape).let { DpSize(it, it) }
        } else {
            DpSize(
                placedSize.width.coerceIn(SmallestSide, maxWidth.coerceAtLeast(SmallestSide)),
                placedSize.height.coerceIn(SmallestSide, maxHeight.coerceAtLeast(SmallestSide)),
            )
        }
        LaunchedEffect(size, weather, look, shape, settings) {
            views = glance.compose(context, size) {
                CompositionLocalProvider(LocalWeatherYouAppSettings provides settings) {
                    if (shape == null) {
                        widget.Preview(weather, look, action { })
                    } else {
                        CompositionLocalProvider(LocalWidgetColors provides WidgetColors.of(look, weather.isDaylight)) {
                            GlanceTheme { ShapeContent(weather, look, shape, action { }, drawsShape = false) }
                        }
                    }
                }
            }.remoteViews
        }
        Box(
            Modifier
                .size(size)
                .then(if (shape == null) Modifier else Modifier.morphingShape(shape, look, weather)),
        ) {
            AndroidView(
                factory = ::PreviewFrame,
                update = { it.show(views) },
                modifier = Modifier
                    .size(size)
                    .clearAndSetSemantics { contentDescription = weather.name },
            )
        }
    }
}

/** The outline behind the shape widget. A newly picked shape grows out of the one before it. */
@Composable
private fun Modifier.morphingShape(shape: WidgetShape, look: WidgetLook, weather: WeatherLocation): Modifier {
    val wallpaper = colorResource(R.color.widget_background)
    val colors = if (look == WidgetLook.Sky) weather.getGradientList() else listOf(wallpaper, wallpaper)
    var shown by remember { mutableStateOf(shape) }
    var morph by remember { mutableStateOf(Morph(shape.outline, shape.outline)) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(shape) {
        if (shape == shown) return@LaunchedEffect
        progress.snapTo(0f)
        morph = Morph(shown.outline, shape.outline)
        shown = shape
        progress.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
    }
    return drawBehind {
        val path = morph.toPath(progress.value, Path()).fitted(this.size.width)
        drawPath(path.asComposePath(), Brush.verticalGradient(colors))
    }
}

/** The scallops of the logo have no polygon of their own. This one is the closest. */
private val WidgetShape.outline get() = polygon ?: MaterialShapes.Cookie9Sided

private fun placedSize(context: Context, appWidgetId: Int): DpSize {
    val options = AppWidgetManager.getInstance(context).getAppWidgetOptions(appWidgetId)
    val width = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH) ?: 0
    val height = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT) ?: 0
    // A widget that is being added has no size yet.
    return DpSize(if (width > 0) width.dp else DefaultSide, if (height > 0) height.dp else DefaultSide)
}

/** Holds the widget but keeps its buttons from doing anything. */
private class PreviewFrame(context: Context) : FrameLayout(context) {
    private var shown: RemoteViews? = null

    /** The activity would swap in AppCompat views, which widget layouts are not allowed to use. */
    private val plainContext = context.applicationContext.createConfigurationContext(context.resources.configuration)

    init {
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
    }

    fun show(views: RemoteViews?) {
        if (views == null || views === shown) return
        shown = views
        removeAllViews()
        addView(views.apply(plainContext, this), LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }

    override fun onInterceptTouchEvent(event: MotionEvent) = true
}
