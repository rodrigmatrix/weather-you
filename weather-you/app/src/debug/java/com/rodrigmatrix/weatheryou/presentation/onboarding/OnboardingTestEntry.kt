package com.rodrigmatrix.weatheryou.presentation.onboarding

import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingScenario
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.extensions.toast

/** Debug builds only: starts the onboarding in any state, as often as needed. */
internal val onboardingTestSection: (@Composable () -> Unit)? = { OnboardingTestSection() }

private data class TestRow(val scenario: OnboardingScenario, val title: String, val text: String)

private val rows = listOf(
    TestRow(OnboardingScenario.NewUser, "New user", "Real permission dialogs. Steps already allowed on this phone are skipped."),
    TestRow(OnboardingScenario.ReturningUser, "Existing user", "The \"new look\" welcome, with real permission dialogs."),
    TestRow(OnboardingScenario.TestAllows, "Allows everything", "Pretends every permission is allowed when asked."),
    TestRow(OnboardingScenario.TestDenies, "Denies everything", "Pretends every permission is denied when asked."),
    TestRow(OnboardingScenario.TestBlocked, "Permissions blocked", "Pretends Android no longer asks, so it offers the phone's settings."),
    TestRow(OnboardingScenario.TestAlreadyAllowed, "Everything already allowed", "Existing user, no permission steps."),
    TestRow(OnboardingScenario.TestOlderAndroid, "Older Android", "No wallpaper colors and no notifications step."),
)

@Composable
private fun OnboardingTestSection() {
    val context = LocalContext.current
    val colors = WeatherYouTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            "Test onboarding (debug only)",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = colors.primary,
            modifier = Modifier.padding(start = 12.dp, bottom = 4.dp),
        )
        Text(
            "Look, theme and color choices made here are saved for real.",
            fontSize = 13.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
        )
        rows.forEach { row ->
            TestItem(row.title, row.text) { context.startActivity(OnboardingTestActivity.intent(context, row.scenario)) }
        }
        TestItem("Next launch: new user", "Close and reopen the app to see it.") {
            OnboardingStore.showOnNextLaunch(context, OnboardingScenario.NewUser)
            context.toast("Close and reopen the app")
        }
        TestItem("Next launch: existing user", "Close and reopen the app to see it.") {
            OnboardingStore.showOnNextLaunch(context, OnboardingScenario.ReturningUser)
            context.toast("Close and reopen the app")
        }
    }
}

@Composable
private fun TestItem(title: String, text: String, onClick: () -> Unit) {
    val colors = WeatherYouTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(text, fontSize = 13.sp, lineHeight = 18.sp, color = colors.onSurfaceVariant)
        }
    }
}
