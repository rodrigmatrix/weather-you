@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)

package com.rodrigmatrix.weatheryou.tv.presentation.onboarding

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStepViews
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.expressive.expressiveSectionMotion
import com.rodrigmatrix.weatheryou.components.expressive.isExpressiveMotionEnabled
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingForecast
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingPermission
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingScenario
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStage
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStep
import com.rodrigmatrix.weatheryou.components.onboarding.StageScene
import com.rodrigmatrix.weatheryou.components.onboarding.SwatchShape
import com.rodrigmatrix.weatheryou.components.onboarding.onboardingSteps
import com.rodrigmatrix.weatheryou.components.onboarding.rememberOnboardingPermission
import com.rodrigmatrix.weatheryou.components.theme.RevealSpot
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.components.theme.rememberThemeRevealState
import com.rodrigmatrix.weatheryou.components.theme.revealSpot
import com.rodrigmatrix.weatheryou.components.theme.themeReveal
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppSettings
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import com.rodrigmatrix.weatheryou.tv.R
import com.rodrigmatrix.weatheryou.tv.presentation.settings.tvPreviewColorScheme
import kotlinx.coroutines.delay
import com.rodrigmatrix.weatheryou.components.R as ComponentsR
import com.rodrigmatrix.weatheryou.domain.R as DomainR

private const val HOUR_MILLIS = 2_800L
private const val COLORS_PER_ROW = 4
private val StageWidth = 380.dp
private val LogoHeight = 340.dp
private val LocationPermissions = listOf(
    Manifest.permission.ACCESS_COARSE_LOCATION,
    Manifest.permission.ACCESS_FINE_LOCATION,
)

/**
 * First-run setup for a remote. The picture on the left is the same one as on the phone, and everything that
 * can be chosen is on the right, so moving down always ends at the buttons.
 */
@Composable
internal fun TvOnboardingScreen(
    scenario: OnboardingScenario,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onFinish: (hasLocation: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onStepViewed: (OnboardingStep) -> Unit = {},
) {
    val location = rememberOnboardingPermission(scenario.permissions, LocationPermissions)
    // Decided once, so the step does not disappear the moment location is allowed.
    val stepNames = rememberSaveable(scenario) {
        ArrayList(onboardingSteps(needsLocation = !location.isGranted, needsNotifications = false).map { it.name })
    }
    val steps = stepNames.map(OnboardingStep::valueOf)
    var index by rememberSaveable(scenario) { mutableIntStateOf(0) }
    val step = steps[index]
    OnboardingStepViews(index, step, onStepViewed)
    val isSky = settings.enableWeatherAnimations
    BackHandler(enabled = index > 0) { index-- }

    // Steps with choices start on the picked one. The others start on the main button.
    val mainButton = remember { FocusRequester() }
    LaunchedEffect(index) {
        if (step != OnboardingStep.Look && step != OnboardingStep.Colors) mainButton.requestFocus()
    }

    var selectedHour by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(step) {
        if (step != OnboardingStep.Look || !isExpressiveMotionEnabled()) return@LaunchedEffect
        while (true) {
            delay(HOUR_MILLIS)
            selectedHour = (selectedHour + 1) % OnboardingForecast.hours.size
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
    val colors = WeatherYouTheme.colorScheme
    SharedTransitionLayout(
        modifier.fillMaxSize().themeReveal(reveal, edge = colors.primary).background(colors.background),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(44.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 27.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                // The picture only shows what the choices do, so the remote skips it.
                modifier = Modifier
                    .width(StageWidth)
                    .fillMaxHeight()
                    .focusProperties { onEnter = { cancelFocusChange() } }
                    .focusGroup(),
            ) {
                this@SharedTransitionLayout.OnboardingStage(
                    scene = when (step) {
                        OnboardingStep.Welcome -> StageScene.Logo
                        OnboardingStep.Look -> StageScene.Forecast
                        OnboardingStep.Colors -> StageScene.Hours
                        else -> StageScene.Location
                    },
                    isSky = isSky,
                    isDone = step == OnboardingStep.Location && location.isGranted,
                    selectedHour = selectedHour,
                    onHourSelected = { },
                    width = StageWidth,
                    logoHeight = LogoHeight,
                    logo = R.drawable.ic_launcher_foreground,
                    bounceKey = Triple(isSky, settings.appColorPreference, settings.appThemePreference),
                )
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                StepProgress(index, steps.size)
                StepPager(index, Modifier.weight(1f)) { shownIndex ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        StepBody(steps[shownIndex], scenario, settings, onSettingsChange, onThemeChange, location)
                    }
                }
                StepButtons(
                    isFirst = index == 0,
                    isLast = index == steps.lastIndex,
                    location = location.takeIf { step == OnboardingStep.Location && !it.isGranted },
                    mainButton = mainButton,
                    onBack = { index-- },
                    onNext = { if (index == steps.lastIndex) onFinish(location.isGranted) else index++ },
                )
            }
        }
    }
}

private fun AppSettings.themeKey() = appColorPreference to appThemePreference

@Composable
private fun StepPager(index: Int, modifier: Modifier, content: @Composable (Int) -> Unit) {
    val spatial = WeatherYouExpressiveTokens.defaultSpatialSpec<IntOffset>()
    AnimatedContent(
        targetState = index,
        transitionSpec = {
            val direction = if (targetState > initialState) 1 else -1
            (slideInHorizontally(spatial) { it / 5 * direction } + fadeIn(tween(280, delayMillis = 20))) togetherWith
                (slideOutHorizontally(spatial) { -it / 5 * direction } + fadeOut(tween(200))) using SizeTransform(clip = false)
        },
        label = "tvOnboardingStep",
        modifier = modifier.fillMaxWidth(),
    ) { content(it) }
}

@Composable
private fun StepProgress(current: Int, count: Int) {
    val colors = WeatherYouTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { position ->
            val width by animateDpAsState(
                if (position == current) 32.dp else 8.dp,
                WeatherYouExpressiveTokens.fastSpatialSpec(),
                label = "tvProgressWidth",
            )
            val color by animateColorAsState(
                if (position <= current) colors.primary else colors.surfaceContainerHighest,
                WeatherYouExpressiveTokens.defaultEffectsSpec(),
                label = "tvProgressColor",
            )
            Box(Modifier.width(width).height(8.dp).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun StepBody(
    step: OnboardingStep,
    scenario: OnboardingScenario,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit,
    location: OnboardingPermission,
) {
    val isSky = settings.enableWeatherAnimations
    val colors = WeatherYouTheme.colorScheme
    val picked = remember { FocusRequester() }
    if (step == OnboardingStep.Look || step == OnboardingStep.Colors) {
        LaunchedEffect(Unit) { picked.requestFocus() }
    }
    when (step) {
        OnboardingStep.Welcome -> {
            val isUpdate = scenario.isReturningUser
            StepText(
                if (isUpdate) ComponentsR.string.onboarding_welcome_update_title else ComponentsR.string.onboarding_welcome_new_title,
                if (isUpdate) ComponentsR.string.onboarding_welcome_update_text else ComponentsR.string.onboarding_welcome_new_text,
            )
            Spacer(Modifier.height(4.dp))
            WelcomePoint(1, Icons.Rounded.Palette, ComponentsR.string.onboarding_point_look)
            WelcomePoint(2, Icons.Rounded.LocationCity, R.string.tv_onboarding_point_cities)
            WelcomePoint(3, Icons.Rounded.LocationOn, ComponentsR.string.onboarding_point_local)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.tv_onboarding_remote),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.expressiveSectionMotion(index = 6, animationKey = Unit),
            )
        }
        OnboardingStep.Look -> {
            StepText(ComponentsR.string.onboarding_look_title, R.string.tv_onboarding_look_text)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
                listOf(true, false).forEach { option ->
                    LookOption(
                        title = if (option) DomainR.string.sky_mode else ComponentsR.string.onboarding_look_material,
                        text = if (option) ComponentsR.string.onboarding_look_sky_text else ComponentsR.string.onboarding_look_material_text,
                        isSelected = option == isSky,
                        modifier = if (option == isSky) Modifier.focusRequester(picked) else Modifier,
                    ) { onSettingsChange(settings.copy(enableWeatherAnimations = option)) }
                }
            }
        }
        OnboardingStep.Colors -> {
            StepText(
                ComponentsR.string.onboarding_colors_title,
                if (isSky) ComponentsR.string.onboarding_colors_sky_text else ComponentsR.string.onboarding_colors_text,
            )
            ThemePicker(settings, onThemeChange)
            ColorPicker(settings, picked, onThemeChange)
        }
        else -> {
            StepText(ComponentsR.string.onboarding_location_title, ComponentsR.string.onboarding_location_text)
            LocationStatus(location)
        }
    }
}

@Composable
private fun StepText(@StringRes title: Int, @StringRes text: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(title),
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp,
            color = WeatherYouTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(text),
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = WeatherYouTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WelcomePoint(position: Int, icon: ImageVector, @StringRes text: Int) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.expressiveSectionMotion(index = position + 2, animationKey = Unit),
    ) {
        Box(Modifier.clip(CircleShape).background(colors.secondaryContainer).padding(10.dp)) {
            Icon(icon, contentDescription = null, tint = colors.onSecondaryContainer, modifier = Modifier.size(20.dp))
        }
        Text(stringResource(text), fontSize = 18.sp, lineHeight = 24.sp, color = colors.onBackground)
    }
}

/**
 * Anything the remote can land on. It grows and gets a clear ring, because on a TV the focus is the only
 * thing that says where you are.
 */
@Composable
private fun FocusSurface(
    onClick: () -> Unit,
    corner: Dp,
    color: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    focusedCorner: Dp = corner,
    focusedColor: Color = color,
    focusedContentColor: Color = contentColor,
    focusedScale: Float = 1.03f,
    content: @Composable (isFocused: Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        if (isFocused) focusedScale else 1f,
        spring(dampingRatio = 0.5f, stiffness = 420f),
        label = "tvFocusScale",
    )
    val shownCorner by animateDpAsState(
        if (isFocused) focusedCorner else corner,
        WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "tvFocusCorner",
    )
    val container by animateColorAsState(
        if (isFocused) focusedColor else color,
        WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "tvFocusColor",
    )
    val shape: Shape = RoundedCornerShape(shownCorner.coerceAtLeast(0.dp))
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = container,
        contentColor = if (isFocused) focusedContentColor else contentColor,
        border = if (isFocused) BorderStroke(3.dp, WeatherYouTheme.colorScheme.onBackground) else null,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    ) { content(isFocused) }
}

@Composable
private fun LookOption(
    @StringRes title: Int,
    @StringRes text: Int,
    isSelected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    FocusSurface(
        onClick = onClick,
        corner = if (isSelected) 28.dp else 16.dp,
        color = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
        contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
        modifier = modifier.fillMaxWidth().semantics {
            role = Role.RadioButton
            selected = isSelected
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(title), fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp)
                Text(stringResource(text), fontSize = 14.sp, lineHeight = 20.sp)
            }
            AnimatedVisibility(
                visible = isSelected,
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

/** A TV has no light and dark of its own to follow, so there are only the two. */
@Composable
private fun ThemePicker(settings: AppSettings, onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    val isLight = settings.appThemePreference == AppThemePreference.LIGHT
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
        listOf(AppThemePreferenceOption.DARK, AppThemePreferenceOption.LIGHT).forEach { option ->
            val isSelected = isLight == (option == AppThemePreferenceOption.LIGHT)
            val spot = remember { RevealSpot() }
            FocusSurface(
                onClick = { onThemeChange(spot) { copy(appThemePreference = option.option) } },
                corner = if (isSelected) 24.dp else 12.dp,
                color = if (isSelected) colors.primaryContainer else colors.surfaceContainerHigh,
                contentColor = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
                modifier = Modifier.weight(1f).revealSpot(spot).semantics {
                    role = Role.RadioButton
                    selected = isSelected
                },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.height(48.dp).padding(horizontal = 16.dp),
                ) {
                    Icon(painterResource(option.icon), contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(stringResource(option.title), fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ColorPicker(settings: AppSettings, picked: FocusRequester, onThemeChange: (RevealSpot, AppSettings.() -> AppSettings) -> Unit) {
    // Wallpaper colors do not exist on a TV. The app shows its default colors for them.
    val options = remember { AppColorPreferenceOption.entries.filter { it != AppColorPreferenceOption.DYNAMIC } }
    val current = settings.appColorPreference.takeIf { it != AppColorPreference.DYNAMIC } ?: AppColorPreference.DEFAULT
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.selectableGroup()) {
        options.chunked(COLORS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { option ->
                    val isSelected = option.option == current
                    ColorOption(
                        option = option,
                        isSelected = isSelected,
                        modifier = Modifier.weight(1f).then(if (isSelected) Modifier.focusRequester(picked) else Modifier),
                    ) { spot -> onThemeChange(spot) { copy(appColorPreference = option.option) } }
                }
            }
        }
    }
}

@Composable
private fun ColorOption(option: AppColorPreferenceOption, isSelected: Boolean, modifier: Modifier, onClick: (RevealSpot) -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    val spot = remember { RevealSpot() }
    val scheme = option.tvPreviewColorScheme()
    val progress by animateFloatAsState(
        if (isSelected) 1f else 0f,
        spring(dampingRatio = 0.42f, stiffness = 300f),
        label = "tvColorPicked",
    )
    FocusSurface(
        onClick = { onClick(spot) },
        corner = if (isSelected) 24.dp else 16.dp,
        color = if (isSelected) colors.secondaryContainer else Color.Transparent,
        contentColor = if (isSelected) colors.onSecondaryContainer else colors.onBackground,
        focusedScale = 1.06f,
        modifier = modifier.semantics {
            role = Role.RadioButton
            selected = isSelected
        },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .revealSpot(spot)
                    .size(36.dp)
                    .graphicsLayer {
                        clip = true
                        shape = SwatchShape(progress)
                    }
                    .background(scheme.primaryContainer),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(22.dp).clip(CircleShape).background(scheme.primary),
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(16.dp).graphicsLayer {
                            alpha = progress.coerceIn(0f, 1f)
                            scaleX = progress
                            scaleY = progress
                        },
                    )
                }
            }
            Text(
                stringResource(option.title),
                fontSize = 13.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun LocationStatus(location: OnboardingPermission) {
    val colors = WeatherYouTheme.colorScheme
    when {
        location.isGranted -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.secondaryContainer)
                .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        ) {
            SelectedBadge()
            Text(
                stringResource(ComponentsR.string.onboarding_allowed),
                fontWeight = FontWeight.SemiBold,
                color = colors.onSecondaryContainer,
            )
        }
        location.isBlocked || location.isDenied -> Text(
            stringResource(if (location.isBlocked) R.string.tv_onboarding_blocked else R.string.tv_onboarding_denied),
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceContainerHigh)
                .padding(16.dp),
        )
    }
}

@Composable
private fun StepButtons(
    isFirst: Boolean,
    isLast: Boolean,
    /** Null when there is nothing left to ask for. */
    location: OnboardingPermission?,
    mainButton: FocusRequester,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val asks = location != null && !location.isDenied
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            // Down from any choice goes to the main button, not to whichever button is closest.
            .focusProperties { onEnter = { if (requestedFocusDirection == FocusDirection.Down) mainButton.requestFocus() } }
            .focusGroup(),
    ) {
        TvOnboardingButton(
            label = when {
                asks && location?.isBlocked == true -> ComponentsR.string.onboarding_open_settings
                asks -> ComponentsR.string.onboarding_location_allow
                isFirst -> ComponentsR.string.onboarding_start
                isLast -> ComponentsR.string.onboarding_finish
                else -> ComponentsR.string.onboarding_next
            },
            onClick = if (location != null && asks) location.request else onNext,
            modifier = Modifier.focusRequester(mainButton),
        )
        if (asks) TvOnboardingButton(ComponentsR.string.onboarding_not_now, onNext)
        if (!isFirst) TvOnboardingButton(ComponentsR.string.onboarding_back, onBack)
    }
}

@Composable
private fun TvOnboardingButton(@StringRes label: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = WeatherYouTheme.colorScheme
    FocusSurface(
        onClick = onClick,
        corner = 26.dp,
        focusedCorner = 18.dp,
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        focusedColor = colors.primary,
        focusedContentColor = colors.onPrimary,
        focusedScale = 1.06f,
        modifier = modifier,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.height(52.dp).widthIn(min = 112.dp).padding(horizontal = 24.dp)) {
            Text(stringResource(label), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = 1)
        }
    }
}
