package com.rodrigmatrix.weatheryou.components.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** Reports each step the first time it is reached. Going back or rotating does not count again. */
@Composable
fun OnboardingStepViews(index: Int, step: OnboardingStep, onStepViewed: (OnboardingStep) -> Unit) {
    var furthestIndex by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(index) {
        if (index <= furthestIndex) return@LaunchedEffect
        furthestIndex = index
        onStepViewed(step)
    }
}
