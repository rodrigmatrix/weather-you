package com.rodrigmatrix.weatheryou.home.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/**
 * Shared measurements. The search button on the home screen and the city button on the weather
 * screen have the same size, corner, color and place, so one turns into the other.
 */
internal val FloatingControlSize = 64.dp
internal val FloatingControlCorner = 22.dp
internal val FloatingControlOpenCorner = 32.dp
internal val FloatingControlEdge = 16.dp
internal val FloatingControlBottom = 12.dp
internal val FloatingControlGap = 8.dp
internal val FloatingItemSize = 48.dp
internal val FloatingControlElevation = 6.dp

private val LogoBackground = Color(0xFFDFE5FF)

@Composable
internal fun FloatingSearchButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (isPressed) FloatingControlSize / 2 else FloatingControlCorner,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "searchCorner",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "searchScale",
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)),
        color = WeatherYouTheme.colorScheme.primaryContainer,
        contentColor = WeatherYouTheme.colorScheme.onPrimaryContainer,
        shadowElevation = FloatingControlElevation,
        modifier = modifier
            .size(FloatingControlSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { role = Role.Button },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(DomainR.string.search_location),
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

/** The app logo. It spins and turns into an X while the options are open. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AppOptionsButton(
    @DrawableRes logo: Int,
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val open by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultSpatialSpec(),
        label = "optionsOpen",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = WeatherYouExpressiveTokens.fastSpatialSpec(),
        label = "optionsPress",
    )
    val container by animateColorAsState(
        targetValue = if (isOpen) WeatherYouTheme.colorScheme.primary else LogoBackground,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "optionsColor",
    )
    val label = stringResource(if (isOpen) DomainR.string.nav_close else DomainR.string.nav_app_options)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(FloatingItemSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(interactionSource = interactionSource, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = open * 160f }
                .background(container, MaterialShapes.Cookie9Sided.toShape()),
        )
        // The launcher art has a wide safe margin, so it is drawn larger than the button.
        Image(
            painter = painterResource(logo),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val shown = (1f - open).coerceAtLeast(0f)
                    scaleX = 1.4f * (0.3f + 0.7f * shown)
                    scaleY = scaleX
                    alpha = (shown * 2f - 0.6f).coerceIn(0f, 1f)
                },
        )
        CloseIcon(open = { open }, tint = WeatherYouTheme.colorScheme.onPrimary)
    }
}

@Composable
internal fun CloseIcon(open: () -> Float, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Rounded.Close,
        contentDescription = null,
        tint = tint,
        modifier = modifier
            .size(26.dp)
            .graphicsLayer {
                val shown = open()
                rotationZ = (shown - 1f) * 90f
                scaleX = (0.3f + 0.7f * shown).coerceAtLeast(0f)
                scaleY = scaleX
                alpha = (shown * 2f - 0.6f).coerceIn(0f, 1f)
            },
    )
}

/** Dims what is behind an open control. A tap anywhere on it closes the control. */
@Composable
internal fun FloatingScrim(isOpen: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val dim by animateFloatAsState(
        targetValue = if (isOpen) 0.5f else 0f,
        animationSpec = WeatherYouExpressiveTokens.defaultEffectsSpec(),
        label = "scrim",
    )
    Box(
        modifier
            .fillMaxSize()
            .drawBehind { if (dim > 0f) drawRect(Color.Black, alpha = dim.coerceIn(0f, 1f)) }
            .then(
                if (isOpen) Modifier.pointerInput(onDismiss) { detectTapGestures { onDismiss() } } else Modifier,
            ),
    )
}

/** Entrance of the item at [index] while a control grows, taken from the control's own progress. */
internal fun Modifier.growIn(index: Int, open: () -> Float): Modifier = graphicsLayer {
    val progress = open()
    val delay = (index * 0.07f).coerceAtMost(0.35f)
    val shown = ((progress - delay) / 0.65f).coerceIn(0f, 1f) + (progress - 1f).coerceAtLeast(0f) * 2f
    alpha = shown.coerceIn(0f, 1f)
    scaleX = 0.8f + 0.2f * shown
    scaleY = scaleX
    translationY = (1f - shown) * 36.dp.toPx()
}
