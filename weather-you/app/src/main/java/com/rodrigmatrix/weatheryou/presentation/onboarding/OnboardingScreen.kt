@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.rodrigmatrix.weatheryou.presentation.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.R
import com.rodrigmatrix.weatheryou.components.WeatherIcon
import com.rodrigmatrix.weatheryou.components.expressive.ExpressiveWeatherSkyBackdrop
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.TemperaturePreference
import com.rodrigmatrix.weatheryou.domain.model.WeatherCondition
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.previewColorScheme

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
    val goNext: () -> Unit = { if (index == steps.lastIndex) onFinish() else index++ }

    BackHandler(enabled = index > 0 || onExit != null) {
        if (index > 0) index-- else onExit?.invoke()
    }

    val pending = when (step) {
        OnboardingStep.Location -> location.takeIf { !it.isGranted }
        OnboardingStep.Notifications -> notifications.takeIf { !it.isGranted }
        else -> null
    }
    val configuration = LocalConfiguration.current
    val isWide = configuration.screenWidthDp >= 600 && configuration.screenWidthDp > configuration.screenHeightDp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
    ) {
        StepProgress(current = index, count = steps.size, modifier = Modifier.padding(vertical = 16.dp))
        val spatial = WeatherYouExpressiveTokens.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
        val effects = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()
        AnimatedContent(
            targetState = index,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(spatial) { it / 4 * direction } + fadeIn(effects)) togetherWith
                    (slideOutHorizontally(spatial) { -it / 4 * direction } + fadeOut(effects))
            },
            label = "onboardingStep",
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { shownIndex ->
            StepContent(
                step = steps[shownIndex],
                scenario = scenario,
                settings = settings,
                onSettingsChange = onSettingsChange,
                location = location,
                background = background.takeIf { asksBackground },
                notifications = notifications,
                isWide = isWide,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(max = if (isWide) 1040.dp else 560.dp)
                .fillMaxWidth()
                .padding(vertical = 16.dp),
        ) {
            if (index > 0) {
                TextButton(onClick = { index-- }) { Text(stringResource(R.string.onboarding_back)) }
                Spacer(Modifier.weight(1f))
            }
            val allowLabel = if (step == OnboardingStep.Location) {
                R.string.onboarding_location_allow
            } else {
                R.string.onboarding_notifications_allow
            }
            val asks = pending != null && !pending.isDenied
            if (pending != null) {
                TextButton(onClick = if (asks) goNext else pending.request) {
                    Text(stringResource(if (asks) R.string.onboarding_not_now else allowLabel))
                }
            }
            Button(
                onClick = if (pending != null && asks) pending.request else goNext,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .widthIn(min = 112.dp)
                    .then(if (index == 0 && !isWide) Modifier.weight(1f) else Modifier),
            ) {
                Text(
                    text = stringResource(
                        when {
                            asks && pending?.isBlocked == true -> R.string.onboarding_open_settings
                            asks -> allowLabel
                            index == 0 -> R.string.onboarding_start
                            index == steps.lastIndex -> R.string.onboarding_finish
                            else -> R.string.onboarding_next
                        },
                    ),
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
private fun StepContent(
    step: OnboardingStep,
    scenario: OnboardingScenario,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    location: OnboardingPermission,
    background: OnboardingPermission?,
    notifications: OnboardingPermission,
    isWide: Boolean,
) {
    val isSky = settings.enableWeatherAnimations
    val hero: @Composable (Modifier) -> Unit = { heroModifier ->
        when (step) {
            OnboardingStep.Welcome -> WelcomeHero(heroModifier)
            OnboardingStep.Look, OnboardingStep.Colors -> ForecastPreview(
                isSky = isSky && step == OnboardingStep.Look,
                settings = settings,
                modifier = heroModifier,
            )
            OnboardingStep.Location -> IconHero(Icons.Rounded.LocationOn, location.isGranted, heroModifier)
            OnboardingStep.Notifications -> IconHero(Icons.Rounded.Notifications, notifications.isGranted, heroModifier)
        }
    }
    val body: @Composable () -> Unit = {
        when (step) {
            OnboardingStep.Welcome -> {
                StepText(
                    title = if (scenario.isReturningUser) R.string.onboarding_welcome_update_title else R.string.onboarding_welcome_new_title,
                    text = if (scenario.isReturningUser) R.string.onboarding_welcome_update_text else R.string.onboarding_welcome_new_text,
                )
                WelcomePoint(Icons.Rounded.Palette, R.string.onboarding_point_look)
                WelcomePoint(Icons.Rounded.Widgets, R.string.onboarding_point_widgets)
                WelcomePoint(Icons.Rounded.LocationOn, R.string.onboarding_point_local)
            }
            OnboardingStep.Look -> {
                StepText(R.string.onboarding_look_title, R.string.onboarding_look_change_later)
                LookPicker(isSky) { onSettingsChange(settings.copy(enableWeatherAnimations = it)) }
            }
            OnboardingStep.Colors -> {
                StepText(
                    title = R.string.onboarding_colors_title,
                    text = if (isSky) R.string.onboarding_colors_sky_text else R.string.onboarding_colors_text,
                )
                ThemePicker(settings, onSettingsChange)
                ColorPicker(settings, scenario.supportsDynamicColors, onSettingsChange)
            }
            OnboardingStep.Location -> {
                StepText(R.string.onboarding_location_title, R.string.onboarding_location_text)
                PermissionStatus(location)
                if (location.isGranted && background != null) BackgroundLocationCard(background)
            }
            OnboardingStep.Notifications -> {
                StepText(R.string.onboarding_notifications_title, R.string.onboarding_notifications_text)
                PermissionStatus(notifications)
            }
        }
    }
    if (isWide) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().wrapContentWidth().widthIn(max = 1040.dp),
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                hero(Modifier.widthIn(max = 460.dp).fillMaxWidth())
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f).widthIn(max = 520.dp).verticalScroll(rememberScrollState()),
            ) { body() }
        }
    } else {
        Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 560.dp).verticalScroll(rememberScrollState()),
            ) {
                hero(Modifier.fillMaxWidth())
                body()
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StepText(@StringRes title: Int, @StringRes text: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = stringResource(title),
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.5).sp,
            color = WeatherYouTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(text),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = WeatherYouTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WelcomeHero(modifier: Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.height(240.dp).clip(RoundedCornerShape(36.dp)),
    ) {
        ExpressiveWeatherSkyBackdrop(WeatherCondition.PartlyCloudy, isDaylight = true, modifier = Modifier.fillMaxSize())
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(148.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(Color.White.copy(alpha = 0.24f)),
        ) {
            WeatherIcon(WeatherCondition.PartlyCloudy, isDaylight = true, modifier = Modifier.size(96.dp))
        }
    }
}

@Composable
private fun WelcomePoint(icon: ImageVector, @StringRes text: Int) {
    val colors = WeatherYouTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(shape = CircleShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
            Icon(icon, contentDescription = null, modifier = Modifier.padding(10.dp).size(20.dp))
        }
        Text(stringResource(text), fontSize = 16.sp, lineHeight = 22.sp, color = colors.onBackground)
    }
}

/** A small forecast drawn the way the app will look. */
@Composable
private fun ForecastPreview(isSky: Boolean, settings: AppSettings, modifier: Modifier) {
    val colors = WeatherYouTheme.colorScheme
    val temperatures = if (settings.temperaturePreference == TemperaturePreference.METRIC) {
        listOf(24, 25, 26, 25, 23)
    } else {
        listOf(75, 77, 79, 77, 73)
    }
    Box(modifier.clip(RoundedCornerShape(36.dp)).clearAndSetSemantics { }) {
        AnimatedContent(isSky, label = "previewLook", modifier = Modifier.matchParentSize()) { sky ->
            if (sky) {
                ExpressiveWeatherSkyBackdrop(WeatherCondition.PartlyCloudy, isDaylight = true, modifier = Modifier.fillMaxSize())
            } else {
                Box(Modifier.fillMaxSize().background(colors.primaryContainer))
            }
        }
        val content = if (isSky) Color.White else colors.onPrimaryContainer
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${temperatures.first()}°",
                    fontSize = 64.sp,
                    lineHeight = 68.sp,
                    fontWeight = FontWeight.Bold,
                    color = content,
                    modifier = Modifier.weight(1f),
                )
                WeatherIcon(WeatherCondition.PartlyCloudy, isDaylight = true, modifier = Modifier.size(72.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                temperatures.forEachIndexed { position, temperature ->
                    val selected = position == 0
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(if (selected) 24.dp else 14.dp))
                            .background(
                                when {
                                    isSky -> Color.White.copy(alpha = if (selected) 0.36f else 0.16f)
                                    selected -> colors.primary
                                    else -> colors.surface.copy(alpha = 0.55f)
                                },
                            )
                            .padding(vertical = 10.dp),
                    ) {
                        WeatherIcon(WeatherCondition.PartlyCloudy, isDaylight = true, alwaysStatic = true, modifier = Modifier.size(24.dp))
                        Text(
                            "$temperature°",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                isSky -> Color.White
                                selected -> colors.onPrimary
                                else -> colors.onSurface
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconHero(icon: ImageVector, isDone: Boolean, modifier: Modifier) {
    val colors = WeatherYouTheme.colorScheme
    val container by animateColorAsState(
        if (isDone) colors.primary else colors.primaryContainer,
        WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "heroContainer",
    )
    Box(modifier.padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(168.dp)
                .clip((if (isDone) MaterialShapes.Sunny else MaterialShapes.Cookie9Sided).toShape())
                .background(container),
        ) {
            Icon(
                imageVector = if (isDone) Icons.Rounded.Check else icon,
                contentDescription = null,
                tint = if (isDone) colors.onPrimary else colors.onPrimaryContainer,
                modifier = Modifier.size(72.dp),
            )
        }
    }
}

@Composable
private fun LookPicker(isSky: Boolean, onChange: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
        LookOption(DomainR.string.sky_mode, R.string.onboarding_look_sky_text, isSky) { onChange(true) }
        LookOption(R.string.onboarding_look_material, R.string.onboarding_look_material_text, !isSky) { onChange(false) }
    }
}

@Composable
private fun LookOption(@StringRes title: Int, @StringRes text: Int, selected: Boolean, onClick: () -> Unit) {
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
    val shape = RoundedCornerShape(corner.coerceAtLeast(0.dp))
    Surface(
        shape = shape,
        color = container,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (selected) BorderStroke(2.dp, colors.primary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(18.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(title), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(stringResource(text), fontSize = 14.sp, lineHeight = 20.sp)
            }
            AnimatedVisibility(selected) { SelectedBadge() }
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
private fun ThemePicker(settings: AppSettings, onSettingsChange: (AppSettings) -> Unit) {
    val options = AppThemePreferenceOption.entries
    Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        options.forEachIndexed { position, option ->
            ToggleButton(
                checked = settings.appThemePreference == option.option,
                onCheckedChange = { onSettingsChange(settings.copy(appThemePreference = option.option)) },
                shapes = when (position) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                modifier = Modifier
                    .weight(1f)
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
    onSettingsChange: (AppSettings) -> Unit,
) {
    val options = remember(supportsDynamicColors) {
        AppColorPreferenceOption.entries.filter { supportsDynamicColors || it != AppColorPreferenceOption.DYNAMIC }
    }
    // Without wallpaper colors, the app falls back to its default colors.
    val current = settings.appColorPreference.takeIf { supportsDynamicColors || it != AppColorPreference.DYNAMIC }
        ?: AppColorPreference.DEFAULT
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 3,
        modifier = Modifier.fillMaxWidth().selectableGroup(),
    ) {
        options.forEach { option ->
            ColorOption(
                option = option,
                selected = option.option == current,
                modifier = Modifier.weight(1f),
            ) { onSettingsChange(settings.copy(appColorPreference = option.option)) }
        }
        // Keeps the last row's items the same width as the others.
        repeat((3 - options.size % 3) % 3) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun ColorOption(
    option: AppColorPreferenceOption,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val scheme = option.previewColorScheme()
    val corner by animateDpAsState(
        if (selected) 28.dp else 16.dp,
        WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "colorCorner",
    )
    val shape = RoundedCornerShape(corner.coerceAtLeast(0.dp))
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clip(shape)
            .background(if (selected) colors.secondaryContainer else colors.surfaceContainerLow)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(44.dp).clip(CircleShape).background(scheme.primaryContainer),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(26.dp).clip(CircleShape).background(scheme.primary),
            ) {
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
        Text(
            text = stringResource(option.title),
            fontSize = 13.sp,
            lineHeight = 16.sp,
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
