package com.rodrigmatrix.weatheryou.wearos.presentation.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.delay
import kotlin.coroutines.coroutineContext

/** One-shot 0 -> 1 spring for watch instruments. Read `value` in the draw phase; it may overshoot 1. */
@Composable
internal fun rememberWearReveal(key: Any?, index: Int = 0): Animatable<Float, AnimationVector1D> {
    val reveal = remember(key) { Animatable(0f) }
    LaunchedEffect(reveal) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor != 0f) delay(120L + index * 60L)
        reveal.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 160f))
    }
    return reveal
}
