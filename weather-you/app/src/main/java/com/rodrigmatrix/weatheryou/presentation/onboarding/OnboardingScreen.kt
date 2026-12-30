@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)

package com.rodrigmatrix.weatheryou.presentation.onboarding

import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingScenario
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStep
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStepViews
import com.rodrigmatrix.weatheryou.components.onboarding.StageScene
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStage
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingForecast
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingPermission
import com.rodrigmatrix.weatheryou.components.onboarding.SwatchShape
import com.rodrigmatrix.weatheryou.components.onboarding.rememberOnboardingPermission
import com.rodrigmatrix.weatheryou.components.onboarding.onboardingSteps
import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.view.WindowCompat
import com.rodrigmatrix.weatheryou.components.R
import com.rodrigmatrix.weatheryou.R as AppR
import com.rodrigmatrix.weatheryou.components.expressive.expressiveSectionMotion
import com.rodrigmatrix.weatheryou.components.expressive.isExpressiveMotionEnabled
import com.rodrigmatrix.weatheryou.components.theme.RevealSpot
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.rememberThemeRevealState
import com.rodrigmatrix.weatheryou.components.theme.revealSpot
import com.rodrigmatrix.weatheryou.components.theme.themeReveal
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.previewColorScheme
import kotlinx.coroutines.delay

private val LocationPermissions = listOf(
    Manifest.permission.ACCESS_COARSE_LOCATION,
    Manifest.permission.ACCESS_FINE_LOCATION,
)
private val BackgroundPermissions = listOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
private val NotificationPermissions = listOf(Manifest.permission.POST_NOTIFICATIONS)

/** First-run setup. Choices apply right away, so the screens themselves preview them. */
@Composable
internal fun OnboardingScreen(
    scenario: OnboardingScenario,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    onExit: (() -> Unit)? = null,
    onStepViewed: (OnboardingStep) -> Unit = {},
) {
    val colors = WeatherYouTheme.colorScheme
    val location = rememberOnboardingPermission(scenario.permissions, LocationPermissions)
    // Before Android 10 the location permission already covers closed apps.
    val asksBackground = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
    val background = rememberOnboardingPermission(scenario.permissions, BackgroundPermissions)
    val notifications = rememberOnboardingPermission(scenario.permissions, NotificationPermissions)

    // Decided once, so a step does not disappear the moment its permission is allowed.
    val stepNames = rememberSaveable(scenario) {
        ArrayList(
            onboardingSteps(
                needsLocation = !location.isGranted || (asksBackground && !background.isGranted),
                needsNotifications = scenario.supportsNotificationPermission && !notifications.isGranted,
            ).map { it.name },
        )
    }
    val steps = stepNames.map(OnboardingStep::valueOf)
    var index by rememberSaveable(scenario) { mutableIntStateOf(0) }
    val step = steps[index]
    OnboardingStepViews(index, step, onStepViewed)

    BackHandler(enabled = index > 0 || onExit != null) {
        if (index > 0) index-- else onExit?.invoke()
    }

    val pending = when (step) {
        OnboardingStep.Location -> location.takeIf { !it.isGranted }
        OnboardingStep.Notifications -> notifications.takeIf { !it.isGranted }
        else -> null
    }
    val isSky = settings.enableWeatherAnimations

    // The sample weather moves on by itself until an hour is picked, to show that every hour has its own sky.
    var selectedHour by rememberSaveable { mutableIntStateOf(0) }
    var hasPickedHour by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(step, hasPickedHour) {
        val cycles = step == OnboardingStep.Welcome || step == OnboardingStep.Look
        if (hasPickedHour || !cycles || !isExpressiveMotionEnabled()) return@LaunchedEffect
        while (true) {
            delay(HOUR_MILLIS)
            selectedHour = (selectedHour + 1) % OnboardingForecast.hours.size
        }
    }

    var isLeaving by remember { mutableStateOf(false) }
    val leave = remember { Animatable(0f) }
    LaunchedEffect(isLeaving) {
        if (isLeaving) {
            leave.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
            onFinish()
        }
    }
    val reveal = rememberThemeRevealState(settings.themeKey())
    // Includes choices that are not saved yet, so tapping quickly keeps all of them.
    var latestSettings by remember(settings) { mutableStateOf(settings) }
    val onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit = { spot, change ->
        val newSettings = latestSettings.change()
        latestSettings = newSettings
        reveal.play(newSettings.themeKey(), spot) { onSettingsChange(newSettings) }
    }
    SystemBarIconsEffect()
    val goNext: () -> Unit = { if (index == steps.lastIndex) isLeaving = true else index++ }

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .themeReveal(reveal, edge = colors.primary)
            .background(colors.background)
            .graphicsLayer {
                alpha = 1f - leave.value
                scaleX = 1f + 0.08f * leave.value
                scaleY = 1f + 0.08f * leave.value
            }
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
    ) {
        val isWide = maxWidth >= 600.dp && maxWidth > maxHeight
        val isLow = maxHeight < 480.dp
        // Tall enough to keep the picture in place while the choices under it scroll.
        val keepsStage = maxHeight / LocalDensity.current.fontScale >= 700.dp
        val stageWidth = if (isWide) {
            ((maxWidth.coerceAtMost(WideWidth) - 32.dp) / 2).coerceAtMost(460.dp)
        } else {
            maxWidth.coerceAtMost(NarrowWidth)
        }
        val logoHeight = if (isLow) 220.dp else 320.dp

        SharedTransitionLayout(Modifier.fillMaxSize()) {
            val stage: @Composable () -> Unit = {
                OnboardingStage(
                    scene = when (step) {
                        OnboardingStep.Welcome -> StageScene.Logo
                        OnboardingStep.Look -> if (isLow) StageScene.Hours else StageScene.Forecast
                        OnboardingStep.Colors -> StageScene.Hours
                        OnboardingStep.Location -> StageScene.Location
                        OnboardingStep.Notifications -> StageScene.Notifications
                    },
                    isSky = isSky,
                    isDone = when (step) {
                        OnboardingStep.Location -> location.isGranted
                        OnboardingStep.Notifications -> notifications.isGranted
                        else -> false
                    },
                    selectedHour = selectedHour,
                    onHourSelected = {
                        hasPickedHour = true
                        selectedHour = it
                    },
                    width = stageWidth,
                    logoHeight = logoHeight,
                    logo = AppR.drawable.ic_launcher_foreground,
                    bounceKey = Triple(isSky, settings.appColorPreference, settings.appThemePreference),
                )
            }
            val content: @Composable (Modifier, Modifier) -> Unit = { outer, inner ->
                StepPager(index, outer) { shownIndex ->
                    Column(inner, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        StepBody(
                            step = steps[shownIndex],
                            scenario = scenario,
                            settings = settings,
                            onSettingsChange = onSettingsChange,
                            onThemeChange = onThemeChange,
                            location = location,
                            background = background.takeIf { asksBackground },
                            notifications = notifications,
                            pane = this@StepPager,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
                StepProgress(current = index, count = steps.size, modifier = Modifier.padding(vertical = 16.dp))
                when {
                    isWide -> Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).widthIn(max = WideWidth).fillMaxWidth(),
                    ) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { stage() }
                        content(Modifier.weight(1f), Modifier.verticalScroll(rememberScrollState()))
                    }
                    keepsStage -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).widthIn(max = NarrowWidth).fillMaxWidth(),
                    ) {
                        stage()
                        Spacer(Modifier.height(20.dp))
                        content(Modifier.weight(1f), Modifier.fillMaxSize().verticalScroll(rememberScrollState()))
                    }
                    else -> {
                        val scroll = rememberScrollState()
                        LaunchedEffect(index) { scroll.animateScrollTo(0) }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f).widthIn(max = NarrowWidth).fillMaxWidth().verticalScroll(scroll),
                        ) {
                            stage()
                            Spacer(Modifier.height(20.dp))
                            content(Modifier, Modifier)
                        }
                    }
                }
                StepButtons(
                    step = step,
                    isFirst = index == 0,
                    isLast = index == steps.lastIndex,
                    isWide = isWide,
                    pending = pending,
                    onBack = { index-- },
                    onNext = goNext,
                )
            }
        }
    }
}

private fun AppSettings.themeKey() = appColorPreference to appThemePreference

/** The activity only follows the picked theme after the setup, so its bars are kept readable here. */
@Composable
private fun SystemBarIconsEffect() {
    val activity = LocalActivity.current
    val view = LocalView.current
    val isDarkTheme = WeatherYouTheme.isDarkTheme
    LaunchedEffect(activity, view, isDarkTheme) {
        val window = activity?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !isDarkTheme
            isAppearanceLightNavigationBars = !isDarkTheme
        }
    }
}

private const val HOUR_MILLIS = 2_800L
private val NarrowWidth = 560.dp
private val WideWidth = 1040.dp

/** Moves between steps. Everything marked as shared travels on its own instead of moving with the page. */
@Composable
private fun StepPager(index: Int, modifier: Modifier, content: @Composable AnimatedVisibilityScope.(Int) -> Unit) {
    val spatial = WeatherYouExpressiveTokens.defaultSpatialSpec<IntOffset>()
    AnimatedContent(
        targetState = index,
        transitionSpec = {
            val direction = if (targetState > initialState) 1 else -1
            (slideInHorizontally(spatial) { it / 5 * direction } + fadeIn(tween(280, delayMillis = 20))) togetherWith
                (slideOutHorizontally(spatial) { -it / 5 * direction } + fadeOut(tween(220))) using SizeTransform(clip = false)
        },
        label = "onboardingStep",
        modifier = modifier.fillMaxWidth(),
    ) { content(it) }
}

@Composable
private fun StepButtons(
    step: OnboardingStep,
    isFirst: Boolean,
    isLast: Boolean,
    isWide: Boolean,
    pending: OnboardingPermission?,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val allowLabel = if (step == OnboardingStep.Location) {
        R.string.onboarding_location_allow
    } else {
        R.string.onboarding_notifications_allow
    }
    val asks = pending != null && !pending.isDenied
    val fill = animateFloatAsState(
        if (isFirst && !isWide) 1f else 0f,
        spring(dampingRatio = 0.62f, stiffness = 300f),
        label = "buttonFill",
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .widthIn(max = if (isWide) WideWidth else NarrowWidth)
            .fillMaxWidth()
            .padding(vertical = 16.dp),
    ) {
        if (!isFirst) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.onboarding_back)) }
            Spacer(Modifier.weight(1f))
        }
        if (pending != null) {
            TextButton(onClick = if (asks) onNext else pending.request) {
                Text(stringResource(if (asks) R.string.onboarding_not_now else allowLabel))
            }
        }
        val label = when {
            asks && pending?.isBlocked == true -> R.string.onboarding_open_settings
            asks -> allowLabel
            isFirst -> R.string.onboarding_start
            isLast -> R.string.onboarding_finish
            else -> R.string.onboarding_next
        }
        Button(
            onClick = if (pending != null && asks) pending.request else onNext,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .layout { measurable, constraints ->
                    // Gives up its full width while the other buttons come in, without passing the screen edge.
                    val fraction = fill.value.coerceAtLeast(0f)
                    val placeable = if (fraction == 0f) {
                        measurable.measure(constraints)
                    } else {
                        val natural = measurable.maxIntrinsicWidth(constraints.maxHeight).coerceAtMost(constraints.maxWidth)
                        val width = lerp(natural, constraints.maxWidth, fraction).coerceIn(natural, constraints.maxWidth)
                        measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                    }
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
                .heightIn(min = 56.dp)
                .widthIn(min = 112.dp),
        ) {
            AnimatedContent(
                targetState = label,
                transitionSpec = {
                    fadeIn(tween(200, delayMillis = 60)) togetherWith fadeOut(tween(120)) using
                        SizeTransform(clip = false) { _, _ -> spring(dampingRatio = 0.7f, stiffness = 380f) }
                },
                contentAlignment = Alignment.Center,
                label = "buttonLabel",
            ) {
                Text(
                    text = stringResource(it),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun StepProgress(current: Int, count: Int, modifier: Modifier = Modifier) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(current + 1f, 1f..count.toFloat(), count - 2)
        },
    ) {
        repeat(count) { position ->
            val width by animateDpAsState(
                if (position == current) 32.dp else 8.dp,
                WeatherYouExpressiveTokens.fastSpatialSpec(),
                label = "progressWidth",
            )
            val color by animateColorAsState(
                if (position <= current) colors.primary else colors.surfaceContainerHighest,
                WeatherYouExpressiveTokens.defaultEffectsSpec(),
                label = "progressColor",
            )
            Box(Modifier.width(width).height(8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun SharedTransitionScope.StepBody(
    step: OnboardingStep,
    scenario: OnboardingScenario,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit,
    location: OnboardingPermission,
    background: OnboardingPermission?,
    notifications: OnboardingPermission,
    pane: AnimatedVisibilityScope,
) {
    val isSky = settings.enableWeatherAnimations
    val onLookChange: (Boolean) -> Unit = { onSettingsChange(settings.copy(enableWeatherAnimations = it)) }
    when (step) {
        OnboardingStep.Welcome -> {
            StepText(
                title = if (scenario.isReturningUser) R.string.onboarding_welcome_update_title else R.string.onboarding_welcome_new_title,
                text = if (scenario.isReturningUser) R.string.onboarding_welcome_update_text else R.string.onboarding_welcome_new_text,
                pane = pane,
            )
            WelcomePoint(1, Icons.Rounded.Palette, R.string.onboarding_point_look)
            WelcomePoint(2, Icons.Rounded.Widgets, R.string.onboarding_point_widgets)
            WelcomePoint(3, Icons.Rounded.LocationOn, R.string.onboarding_point_local)
        }
        OnboardingStep.Look -> {
            StepText(R.string.onboarding_look_title, R.string.onboarding_look_tap, pane)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
                LookOption(true, isSky, isCompact = false, pane, Modifier.fillMaxWidth()) { onLookChange(true) }
                LookOption(false, !isSky, isCompact = false, pane, Modifier.fillMaxWidth()) { onLookChange(false) }
            }
        }
        OnboardingStep.Colors -> {
            StepText(
                title = R.string.onboarding_colors_title,
                text = if (isSky) R.string.onboarding_colors_sky_text else R.string.onboarding_colors_text,
                pane = pane,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(IntrinsicSize.Min).selectableGroup(),
            ) {
                LookOption(true, isSky, isCompact = true, pane, Modifier.weight(1f).fillMaxHeight()) { onLookChange(true) }
                LookOption(false, !isSky, isCompact = true, pane, Modifier.weight(1f).fillMaxHeight()) { onLookChange(false) }
            }
            Box(Modifier.expressiveSectionMotion(index = 2, animationKey = Unit)) { ThemePicker(settings, onThemeChange) }
            Box(Modifier.expressiveSectionMotion(index = 4, animationKey = Unit)) {
                ColorPicker(settings, scenario.supportsDynamicColors, onThemeChange)
            }
        }
        OnboardingStep.Location -> {
            StepText(R.string.onboarding_location_title, R.string.onboarding_location_text, pane)
            PermissionStatus(location)
            AnimatedVisibility(
                visible = location.isGranted && background != null,
                enter = expandVertically(WeatherYouExpressiveTokens.defaultSpatialSpec()) + fadeIn() +
                    scaleIn(WeatherYouExpressiveTokens.defaultSpatialSpec(), initialScale = 0.85f),
                exit = shrinkVertically() + fadeOut(),
            ) {
                if (background != null) BackgroundLocationCard(background)
            }
        }
        OnboardingStep.Notifications -> {
            StepText(R.string.onboarding_notifications_title, R.string.onboarding_notifications_text, pane)
            PermissionStatus(notifications)
        }
    }
}

/** The title and the text of every step are the same two elements, so they travel with the picture above them. */
@Composable
private fun SharedTransitionScope.StepText(@StringRes title: Int, @StringRes text: Int, pane: AnimatedVisibilityScope) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(title),
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.5).sp,
            color = WeatherYouTheme.colorScheme.onBackground,
            modifier = sharedText("title", pane, dampingRatio = 0.62f, stiffness = 300f).fillMaxWidth().semantics { heading() },
        )
        // Slower than the title, so the two follow each other.
        Text(
            text = stringResource(text),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = WeatherYouTheme.colorScheme.onSurfaceVariant,
            modifier = sharedText("text", pane, dampingRatio = 0.66f, stiffness = 180f).fillMaxWidth(),
        )
    }
}

@Composable
private fun SharedTransitionScope.sharedText(
    key: String,
    pane: AnimatedVisibilityScope,
    dampingRatio: Float,
    stiffness: Float,
): Modifier = Modifier.sharedBounds(
    sharedContentState = rememberSharedContentState(key),
    animatedVisibilityScope = pane,
    enter = fadeIn(tween(260, delayMillis = 30)),
    exit = fadeOut(tween(230)),
    boundsTransform = { _, _ -> spring(dampingRatio, stiffness) },
    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
)

@Composable
private fun WelcomePoint(position: Int, icon: ImageVector, @StringRes text: Int) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.expressiveSectionMotion(index = position + 2, animationKey = Unit),
    ) {
        Surface(shape = CircleShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
            Icon(icon, contentDescription = null, modifier = Modifier.padding(10.dp).size(20.dp))
        }
        Text(stringResource(text), fontSize = 16.sp, lineHeight = 22.sp, color = colors.onBackground)
    }
}

/** A large card on the look step, which shrinks into a button on the colors step. */
@Composable
private fun SharedTransitionScope.LookOption(
    isSkyOption: Boolean,
    selected: Boolean,
    isCompact: Boolean,
    pane: AnimatedVisibilityScope,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val corner by animateDpAsState(
        if (selected) 28.dp else 16.dp,
        WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "lookCorner",
    )
    val container by animateColorAsState(
        if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "lookContainer",
    )
    val scale by animateFloatAsState(
        if (selected) 1f else 0.965f,
        spring(dampingRatio = 0.38f, stiffness = 420f),
        label = "lookScale",
    )
    val shape = RoundedCornerShape(corner.coerceAtLeast(0.dp))
    Surface(
        shape = shape,
        color = container,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (selected) BorderStroke(2.dp, colors.primary) else null,
        modifier = modifier
            .sharedBounds(
                sharedContentState = rememberSharedContentState("look$isSkyOption"),
                animatedVisibilityScope = pane,
                enter = fadeIn(tween(260)),
                exit = fadeOut(tween(260)),
                boundsTransform = { _, _ -> spring(dampingRatio = 0.7f, stiffness = 280f) },
                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp),
            modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = if (isCompact) 14.dp else 18.dp, vertical = if (isCompact) 10.dp else 14.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(if (isSkyOption) DomainR.string.sky_mode else R.string.onboarding_look_material),
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 15.sp else 18.sp,
                    lineHeight = if (isCompact) 18.sp else 24.sp,
                    modifier = Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState("lookTitle$isSkyOption"),
                        animatedVisibilityScope = pane,
                        boundsTransform = { _, _ -> spring(dampingRatio = 0.7f, stiffness = 280f) },
                    ),
                )
                if (!isCompact) {
                    Text(
                        stringResource(if (isSkyOption) R.string.onboarding_look_sky_text else R.string.onboarding_look_material_text),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                }
            }
            AnimatedVisibility(
                visible = selected,
                enter = scaleIn(spring(dampingRatio = 0.4f, stiffness = 420f)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) { SelectedBadge() }
        }
    }
}

@Composable
private fun SelectedBadge() {
    val colors = WeatherYouTheme.colorScheme
    Icon(
        Icons.Rounded.Check,
        contentDescription = null,
        tint = colors.onPrimary,
        modifier = Modifier.clip(CircleShape).background(colors.primary).padding(4.dp).size(18.dp),
    )
}

@Composable
private fun ThemePicker(settings: AppSettings, onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit) {
    val options = AppThemePreferenceOption.entries
    Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        options.forEachIndexed { position, option ->
            val spot = remember { RevealSpot() }
            ToggleButton(
                checked = settings.appThemePreference == option.option,
                onCheckedChange = { onThemeChange(spot) { copy(appThemePreference = option.option) } },
                shapes = when (position) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                modifier = Modifier
                    .weight(1f)
                    .revealSpot(spot)
                    .heightIn(min = 72.dp)
                    .semantics { role = Role.RadioButton },
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(painterResource(option.icon), contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(stringResource(option.title), fontSize = 13.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorPicker(
    settings: AppSettings,
    supportsDynamicColors: Boolean,
    onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit,
) {
    val options = remember(supportsDynamicColors) {
        AppColorPreferenceOption.entries.filter { supportsDynamicColors || it != AppColorPreferenceOption.DYNAMIC }
    }
    // Without wallpaper colors, the app falls back to its default colors.
    val current = settings.appColorPreference.takeIf { supportsDynamicColors || it != AppColorPreference.DYNAMIC }
        ?: AppColorPreference.DEFAULT
    val perRow = if (LocalDensity.current.fontScale > 1.2f) 3 else 5
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        maxItemsInEachRow = perRow,
        modifier = Modifier.fillMaxWidth().selectableGroup(),
    ) {
        options.forEach { option ->
            ColorOption(
                option = option,
                selected = option.option == current,
                modifier = Modifier.weight(1f),
            ) { spot -> onThemeChange(spot) { copy(appColorPreference = option.option) } }
        }
        // Keeps the last row's items the same width as the others.
        repeat((perRow - options.size % perRow) % perRow) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun ColorOption(
    option: AppColorPreferenceOption,
    selected: Boolean,
    modifier: Modifier,
    onClick: (RevealSpot) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val spot = remember { RevealSpot() }
    val scheme = option.previewColorScheme()
    val corner by animateDpAsState(
        if (selected) 28.dp else 16.dp,
        WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "colorCorner",
    )
    val picked = animateFloatAsState(
        if (selected) 1f else 0f,
        spring(dampingRatio = 0.42f, stiffness = 300f),
        label = "colorPicked",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(corner.coerceAtLeast(0.dp)))
            .background(if (selected) colors.secondaryContainer else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton) { onClick(spot) }
            .padding(horizontal = 2.dp, vertical = 8.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .revealSpot(spot)
                .size(48.dp)
                .graphicsLayer {
                    val scale = 0.86f + 0.14f * picked.value
                    scaleX = scale
                    scaleY = scale
                    clip = true
                    shape = SwatchShape(picked.value)
                }
                .background(scheme.primaryContainer),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(28.dp).clip(CircleShape).background(scheme.primary),
            ) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(18.dp).graphicsLayer {
                        alpha = picked.value.coerceIn(0f, 1f)
                        scaleX = picked.value
                        scaleY = picked.value
                    },
                )
            }
        }
        Text(
            text = stringResource(option.title),
            fontSize = 12.sp,
            lineHeight = 14.sp,
            minLines = 2,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = if (selected) colors.onSecondaryContainer else colors.onSurface,
        )
    }
}

@Composable
private fun PermissionStatus(permission: OnboardingPermission) {
    val colors = WeatherYouTheme.colorScheme
    when {
        permission.isGranted -> Surface(
            shape = CircleShape,
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            ) {
                SelectedBadge()
                Text(stringResource(R.string.onboarding_allowed), fontWeight = FontWeight.SemiBold)
            }
        }
        permission.isBlocked || permission.isDenied -> Text(
            text = stringResource(if (permission.isBlocked) R.string.onboarding_blocked else R.string.onboarding_denied),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceContainerHigh)
                .padding(16.dp),
        )
    }
}

/** Tells people why the app wants location while it is closed, before Android asks for it. */
@Composable
private fun BackgroundLocationCard(permission: OnboardingPermission) {
    val colors = WeatherYouTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.onboarding_background_title), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                stringResource(R.string.onboarding_background_text),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant,
            )
            PermissionStatus(permission)
            if (!permission.isGranted) {
                Button(
                    onClick = permission.request,
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.filledTonalButtonColors(),
                ) {
                    Text(
                        stringResource(
                            if (permission.isBlocked) R.string.onboarding_open_settings else R.string.onboarding_background_allow,
                        ),
                    )
                }
            }
        }
    }
}
