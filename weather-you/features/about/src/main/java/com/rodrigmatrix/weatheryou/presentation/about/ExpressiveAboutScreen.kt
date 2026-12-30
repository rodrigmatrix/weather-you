package com.rodrigmatrix.weatheryou.presentation.about

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices.PIXEL_C
import androidx.compose.ui.tooling.preview.Devices.TV_1080p
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.pm.PackageInfoCompat
import com.rodrigmatrix.weatheryou.about.R
import com.rodrigmatrix.weatheryou.components.theme.ColorMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeMode
import com.rodrigmatrix.weatheryou.components.theme.ThemeSettings
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as Strings
import com.rodrigmatrix.weatheryou.domain.model.PLUS_AVAILABLE
import com.rodrigmatrix.weatheryou.presentation.about.model.SocialNetwork
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AboutSegmentedPosition {
    Single,
    Top,
    Middle,
    Bottom,
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveAboutScreen(
    donationContent: @Composable () -> Unit = {},
    showTvDonationNotice: Boolean = false,
    onAdPrivacyClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val colors = WeatherYouTheme.colorScheme
    val fallbackAppName = stringResource(Strings.string.app_name)
    val appDisplayName = remember(context, fallbackAppName) {
        val resolvedLabel = runCatching {
            context.applicationInfo.loadLabel(context.packageManager)
                .toString()
                .trim()
                .takeIf { it.isNotBlank() }
        }.getOrNull() ?: fallbackAppName
        val isDebugPackage = runCatching {
            context.packageName.endsWith(".debug")
        }.getOrDefault(false)
        if (isDebugPackage && !resolvedLabel.contains("Debug", ignoreCase = true)) {
            "(Debug) $resolvedLabel"
        } else {
            resolvedLabel
        }
    }
    val versionLabel = remember(context) {
        runCatching {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName
                ?.substringBefore("_")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { "$it (${PackageInfoCompat.getLongVersionCode(info)})" }
        }.getOrNull().orEmpty()
    }.takeIf { it.isNotEmpty() }?.let { stringResource(Strings.string.about_version, it) }.orEmpty()

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    if (showTvDonationNotice) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 20.dp),
        ) {
            AboutStaggeredSection(index = 0) {
                Text(
                    text = stringResource(Strings.string.about),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.5).sp,
                    color = colors.onBackground,
                    modifier = Modifier.padding(bottom = 20.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.weight(1.15f),
                ) {
                    if (PLUS_AVAILABLE) {
                        AboutStaggeredSection(index = 1) {
                            TvWeatherYouPlusHeroCard(isTvLayout = true)
                            donationContent()
                        }
                    }
                    AboutStaggeredSection(index = 2) {
                        DeveloperInfoCard(
                            appDisplayName = appDisplayName,
                            versionLabel = versionLabel,
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.weight(0.85f),
                ) {
                    AboutStaggeredSection(index = 3) {
                        AboutConnectGroup(openUrl = openUrl)
                    }
                    AboutStaggeredSection(index = 4) {
                        AboutProjectAndDataGroup(openUrl = openUrl)
                    }
                }
            }
        }
        return
    }

    val versionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
                ?.substringBefore("_")
                ?.trim()
        }.getOrNull().orEmpty()
    }
    val bottomSpace = 120.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    BoxWithConstraints(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
    ) {
        if (maxWidth > maxHeight && maxWidth >= 600.dp) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.widthIn(max = 1000.dp).padding(horizontal = 24.dp),
            ) {
                Box(Modifier.weight(0.8f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    AboutStaggeredSection(index = 0) { AboutHero(appDisplayName, versionName) }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 24.dp),
                ) { AboutCards(donationContent, openUrl, onAdPrivacyClick) }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .widthIn(max = 600.dp)
                    .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = bottomSpace),
            ) {
                AboutStaggeredSection(index = 0) {
                    AboutHero(appDisplayName, versionName, Modifier.padding(bottom = 12.dp))
                }
                AboutCards(donationContent, openUrl, onAdPrivacyClick)
            }
        }
    }
}

private val LogoBackground = Color(0xFFDFE5FF)
private const val LOGO_TURN_MILLIS = 40_000

/** The logo, whose scalloped edge turns slowly around the still weather icon, with the name and version. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutHero(appName: String, versionName: String, modifier: Modifier = Modifier) {
    val colors = WeatherYouTheme.colorScheme
    val turn = rememberInfiniteTransition(label = "logo").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(LOGO_TURN_MILLIS, easing = LinearEasing)),
        label = "logoTurn",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(Modifier.size(176.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = turn.value }
                    .background(LogoBackground, MaterialShapes.Cookie9Sided.toShape()),
            )
            Image(
                painter = painterResource(R.drawable.ic_about_logo),
                contentDescription = null,
                modifier = Modifier.size(92.dp),
            )
        }
        Text(
            text = appName,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.8).sp,
            textAlign = TextAlign.Center,
            color = colors.onBackground,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp).semantics { heading() },
        )
        if (versionName.isNotEmpty()) {
            Surface(shape = CircleShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
                Text(
                    text = stringResource(Strings.string.about_version, versionName),
                    style = WeatherYouTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun AboutCards(
    donationContent: @Composable () -> Unit,
    openUrl: (String) -> Unit,
    onAdPrivacyClick: (() -> Unit)?,
) {
    val colors = WeatherYouTheme.colorScheme
    if (PLUS_AVAILABLE) AboutStaggeredSection(index = 1) { donationContent() }
    AboutStaggeredSection(index = 2) { DeveloperRow() }
    AboutStaggeredSection(index = 3) { SocialButtons(openUrl) }
    AboutStaggeredSection(index = 4) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            AboutSegmentedVectorRow(
                title = stringResource(Strings.string.about_open_source),
                subtitle = stringResource(Strings.string.about_open_source_description),
                iconContent = { Icon(Icons.Rounded.Code, null, Modifier.size(24.dp)) },
                iconContainerColor = colors.secondaryContainer,
                iconTint = colors.onSecondaryContainer,
                position = AboutSegmentedPosition.Top,
                onClick = { openUrl("https://github.com/rodrigmatrix/weather-you") },
            )
            AboutSegmentedVectorRow(
                title = stringResource(Strings.string.apple_weather),
                subtitle = stringResource(Strings.string.about_forecast_source),
                iconContent = { Icon(Icons.Rounded.Cloud, null, Modifier.size(22.dp)) },
                iconContainerColor = colors.secondaryContainer,
                iconTint = colors.onSecondaryContainer,
                position = AboutSegmentedPosition.Middle,
                onClick = { openUrl("https://weatherkit.apple.com/legal-attribution.html") },
            )
            AboutSegmentedVectorRow(
                title = stringResource(Strings.string.about_privacy_policy),
                subtitle = stringResource(Strings.string.about_privacy_policy_description),
                iconContent = { Icon(Icons.Rounded.PrivacyTip, null, Modifier.size(22.dp)) },
                iconContainerColor = colors.secondaryContainer,
                iconTint = colors.onSecondaryContainer,
                position = if (onAdPrivacyClick == null) AboutSegmentedPosition.Bottom else AboutSegmentedPosition.Middle,
                onClick = { openUrl("https://rodrigmatrix.github.io/weather-you/") },
            )
            if (onAdPrivacyClick != null) {
                AboutSegmentedVectorRow(
                    title = stringResource(Strings.string.ad_privacy_title),
                    subtitle = stringResource(Strings.string.ad_privacy_description),
                    iconContent = { Icon(Icons.Rounded.Tune, null, Modifier.size(22.dp)) },
                    iconContainerColor = colors.secondaryContainer,
                    iconTint = colors.onSecondaryContainer,
                    position = AboutSegmentedPosition.Bottom,
                    onClick = onAdPrivacyClick,
                )
            }
        }
    }
}

@Composable
private fun DeveloperRow() {
    val colors = WeatherYouTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_about),
                contentDescription = stringResource(Strings.string.image_of_developer),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(CircleShape),
            )
            Column {
                Text(DEVELOPER_NAME, style = WeatherYouTheme.typography.titleMedium)
                Text(
                    text = stringResource(Strings.string.about_developer),
                    style = WeatherYouTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

private const val DEVELOPER_NAME = "Rodrigo Gomes"

/** A joined group. The pressed button gets rounder. */
@Composable
private fun SocialButtons(openUrl: (String) -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    val socials = SocialNetwork.entries
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        socials.forEachIndexed { index, social ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val inner by animateDpAsState(
                targetValue = if (isPressed) 32.dp else 12.dp,
                animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
                label = "socialCorner",
            )
            val innerCorner = inner.coerceAtLeast(0.dp)
            val start = if (index == 0) 32.dp else innerCorner
            val end = if (index == socials.lastIndex) 32.dp else innerCorner
            val label = when (social) {
                SocialNetwork.GITHUB -> "GitHub"
                SocialNetwork.TWITTER -> "X / Twitter"
                SocialNetwork.LINKEDIN -> "LinkedIn"
            }
            Surface(
                onClick = { openUrl(social.link) },
                shape = RoundedCornerShape(topStart = start, topEnd = end, bottomEnd = end, bottomStart = start),
                color = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
                interactionSource = interactionSource,
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .semantics { role = Role.Button },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(social.icon), label, Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
private fun AboutConnectGroup(
    openUrl: (String) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    AboutSectionHeader(title = stringResource(Strings.string.about_connect))
    val socials = SocialNetwork.entries
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        socials.forEachIndexed { index, social ->
            val position = when {
                socials.size == 1 -> AboutSegmentedPosition.Single
                index == 0 -> AboutSegmentedPosition.Top
                index == socials.lastIndex -> AboutSegmentedPosition.Bottom
                else -> AboutSegmentedPosition.Middle
            }
            val (label, subtitle, badgeBg, badgeFg) = when (social) {
                SocialNetwork.GITHUB -> Quad(
                    "GitHub",
                    "@rodrigmatrix",
                    colors.primaryContainer,
                    colors.onPrimaryContainer,
                )
                SocialNetwork.TWITTER -> Quad(
                    "X / Twitter",
                    "@rodrigmatrix",
                    colors.secondaryContainer,
                    colors.onSecondaryContainer,
                )
                SocialNetwork.LINKEDIN -> Quad(
                    "LinkedIn",
                    "in/rodrigmatrix",
                    colors.tertiaryContainer,
                    colors.onTertiaryContainer,
                )
            }
            AboutSegmentedDrawableRow(
                title = label,
                subtitle = subtitle,
                iconRes = social.icon,
                iconContainerColor = badgeBg,
                iconTint = badgeFg,
                position = position,
                onClick = { openUrl(social.link) },
            )
        }
    }
}

@Composable
private fun AboutProjectAndDataGroup(
    openUrl: (String) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    AboutSectionHeader(title = stringResource(Strings.string.about_project_and_data))
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        AboutSegmentedDrawableRow(
            title = stringResource(Strings.string.about_open_source),
            subtitle = "github.com/rodrigmatrix/weather-you",
            iconRes = R.drawable.ic_github,
            iconContainerColor = colors.primaryContainer,
            iconTint = colors.onPrimaryContainer,
            position = AboutSegmentedPosition.Top,
            onClick = { openUrl("https://github.com/rodrigmatrix/weather-you") },
        )
        AboutSegmentedVectorRow(
            title = stringResource(Strings.string.apple_weather),
            subtitle = stringResource(Strings.string.visit_apple_weather),
            iconContent = {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            iconContainerColor = colors.secondaryContainer,
            iconTint = colors.onSecondaryContainer,
            position = AboutSegmentedPosition.Middle,
            onClick = { openUrl("https://weatherkit.apple.com/legal-attribution.html") },
        )
        AboutSegmentedVectorRow(
            title = stringResource(Strings.string.about_privacy_policy),
            subtitle = "rodrigmatrix.github.io/weather-you",
            iconContent = { Icon(Icons.Rounded.PrivacyTip, null, Modifier.size(20.dp)) },
            iconContainerColor = colors.secondaryContainer,
            iconTint = colors.onSecondaryContainer,
            position = AboutSegmentedPosition.Bottom,
            onClick = { openUrl("https://rodrigmatrix.github.io/weather-you/") },
        )
    }
}

@Composable
private fun TvWeatherYouPlusHeroCard(
    isTvLayout: Boolean = false,
) {
    val colors = WeatherYouTheme.colorScheme
    val surfaceLow = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = surfaceLow,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.34f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.primaryContainer.copy(alpha = 0.62f),
                            surfaceLow,
                        ),
                    ),
                )
                .padding(if (isTvLayout) 24.dp else 20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (isTvLayout) 16.dp else 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primary,
                        contentColor = colors.onPrimary,
                        modifier = Modifier.size(if (isTvLayout) 50.dp else 46.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                modifier = Modifier.size(if (isTvLayout) 26.dp else 24.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = stringResource(Strings.string.plus_brand_name),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isTvLayout) 23.sp else 21.sp,
                            lineHeight = if (isTvLayout) 28.sp else 26.sp,
                            letterSpacing = (-0.3).sp,
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(Strings.string.tv_plus_sync_note),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (isTvLayout) 14.sp else 13.sp,
                            lineHeight = 20.sp,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                Text(
                    text = stringResource(Strings.string.tv_plus_hero_description),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = if (isTvLayout) 15.sp else 14.sp,
                    lineHeight = if (isTvLayout) 22.sp else 21.sp,
                    color = colors.onSurface,
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvPlusHighlightRow(
                        icon = Icons.Rounded.LocationOn,
                        text = stringResource(Strings.string.tv_plus_tier_subscription),
                    )
                    TvPlusHighlightRow(
                        icon = Icons.Rounded.Verified,
                        text = stringResource(Strings.string.tv_plus_tier_lifetime),
                    )
                    TvPlusHighlightRow(
                        icon = Icons.Rounded.Devices,
                        text = stringResource(Strings.string.plus_benefit_multi_device),
                    )
                }
            }
        }
    }
}

@Composable
private fun TvPlusHighlightRow(
    icon: ImageVector,
    text: String,
) {
    val colors = WeatherYouTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            modifier = Modifier.size(30.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(
            text = text,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.onSurface,
        )
    }
}

@Composable
private fun DeveloperInfoCard(
    appDisplayName: String,
    versionLabel: String,
) {
    val colors = WeatherYouTheme.colorScheme
    val surfaceLow = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    val outlineColor = colors.outlineVariant.takeOrElse {
        colors.onSurfaceVariant.copy(alpha = 0.35f)
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = surfaceLow,
        border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer)
                    .border(
                        width = 2.dp,
                        color = colors.primary,
                        shape = CircleShape,
                    )
                    .padding(3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_about),
                    contentDescription = stringResource(Strings.string.image_of_developer),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = appDisplayName,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        letterSpacing = (-0.2).sp,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    ) {
                        Text(
                            text = versionLabel,
                            style = WeatherYouExpressiveTokens.TelemetryMonoStyle.copy(
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Text(
                    text = stringResource(Strings.string.developed_by),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AboutSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.2.sp,
        color = WeatherYouTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
    )
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutStaggeredSection(
    index: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(24f) }
    val spatialSpec = WeatherYouExpressiveTokens.defaultSpatialSpec<Float>()
    val effectsSpec = WeatherYouExpressiveTokens.defaultEffectsSpec<Float>()

    LaunchedEffect(Unit) {
        delay(index * 45L)
        launch { alpha.animateTo(1f, animationSpec = effectsSpec) }
        launch { offsetY.animateTo(0f, animationSpec = spatialSpec) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha.value
                translationY = offsetY.value
            },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun aboutSegmentedShape(
    position: AboutSegmentedPosition,
    isPressed: Boolean,
): RoundedCornerShape {
    val outerTarget: Dp = if (isPressed) 18.dp else 24.dp
    val innerTarget: Dp = if (isPressed) 14.dp else 6.dp
    val outer by animateDpAsState(
        targetValue = outerTarget,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "aboutOuterCorner",
    )
    val inner by animateDpAsState(
        targetValue = innerTarget,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "aboutInnerCorner",
    )
    return when (position) {
        AboutSegmentedPosition.Single -> RoundedCornerShape(outer)
        AboutSegmentedPosition.Top -> RoundedCornerShape(
            topStart = outer,
            topEnd = outer,
            bottomStart = inner,
            bottomEnd = inner,
        )
        AboutSegmentedPosition.Middle -> RoundedCornerShape(inner)
        AboutSegmentedPosition.Bottom -> RoundedCornerShape(
            topStart = inner,
            topEnd = inner,
            bottomStart = outer,
            bottomEnd = outer,
        )
    }
}

@Composable
private fun AboutSegmentedDrawableRow(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconContainerColor: Color,
    iconTint: Color,
    position: AboutSegmentedPosition,
    onClick: () -> Unit,
) {
    AboutSegmentedVectorRow(
        title = title,
        subtitle = subtitle,
        iconContent = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        iconContainerColor = iconContainerColor,
        iconTint = iconTint,
        position = position,
        onClick = onClick,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutSegmentedVectorRow(
    title: String,
    subtitle: String,
    iconContent: @Composable () -> Unit,
    iconContainerColor: Color,
    iconTint: Color,
    position: AboutSegmentedPosition,
    onClick: () -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.97f
            isFocused -> 1.02f
            else -> 1f
        },
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "aboutRowScale",
    )
    val surfaceLow = colors.surfaceContainerLow.takeOrElse {
        colors.surfaceVariant.copy(alpha = 0.55f)
    }
    val surfaceHigh = colors.surfaceContainerHigh.takeOrElse { colors.surface }
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            colors.primaryContainer.copy(alpha = 0.25f).compositeOver(surfaceHigh)
        } else {
            surfaceLow
        },
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "aboutRowContainer",
    )
    val shape = aboutSegmentedShape(position = position, isPressed = isPressed)

    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = colors.onSurface,
        border = if (isFocused) BorderStroke(2.dp, colors.primary) else null,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isFocused) 1f else 0f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = iconContainerColor,
                contentColor = iconTint,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    iconContent()
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Preview(name = "Expressive About TV", device = TV_1080p, uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expressive About Light", showBackground = true)
@Composable
private fun ExpressiveAboutLightPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Light,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveAboutScreen(showTvDonationNotice = true)
    }
}

@Preview(name = "Expressive About Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(name = "Expressive About Tablet", uiMode = Configuration.UI_MODE_NIGHT_YES, device = PIXEL_C)
@Composable
private fun ExpressiveAboutDarkPreview() {
    WeatherYouTheme(
        themeMode = ThemeMode.Dark,
        colorMode = ColorMode.Default,
        themeSettings = ThemeSettings(enableExpressiveUi = true),
    ) {
        ExpressiveAboutScreen()
    }
}
