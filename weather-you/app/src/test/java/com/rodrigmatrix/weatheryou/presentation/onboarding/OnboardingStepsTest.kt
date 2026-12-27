package com.rodrigmatrix.weatheryou.presentation.onboarding

import com.rodrigmatrix.weatheryou.presentation.onboarding.OnboardingStep.Colors
import com.rodrigmatrix.weatheryou.presentation.onboarding.OnboardingStep.Location
import com.rodrigmatrix.weatheryou.presentation.onboarding.OnboardingStep.Look
import com.rodrigmatrix.weatheryou.presentation.onboarding.OnboardingStep.Notifications
import com.rodrigmatrix.weatheryou.presentation.onboarding.OnboardingStep.Welcome
import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingStepsTest {

    @Test
    fun `asks for every missing permission`() = assertEquals(
        listOf(Welcome, Look, Colors, Location, Notifications),
        onboardingSteps(needsLocation = true, needsNotifications = true),
    )

    @Test
    fun `skips permissions that are already allowed`() = assertEquals(
        listOf(Welcome, Look, Colors),
        onboardingSteps(needsLocation = false, needsNotifications = false),
    )
}
