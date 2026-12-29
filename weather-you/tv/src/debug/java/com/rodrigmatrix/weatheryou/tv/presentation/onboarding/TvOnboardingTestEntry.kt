package com.rodrigmatrix.weatheryou.tv.presentation.onboarding

import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingScenario
import com.rodrigmatrix.weatheryou.components.onboarding.OnboardingStore
import com.rodrigmatrix.weatheryou.tv.components.TvCard

/** Debug builds only: starts the onboarding again, as often as needed. */
internal val tvOnboardingTestEntry: (@Composable () -> Unit)? = {
    val activity = LocalActivity.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 20.dp)) {
        listOf(
            OnboardingScenario.NewUser to "Test onboarding: new user (debug only)",
            OnboardingScenario.ReturningUser to "Test onboarding: after an update (debug only)",
            OnboardingScenario.TestDenies to "Test onboarding: location refused (debug only)",
        ).forEach { (scenario, label) ->
            TvCard(
                onClick = {
                    activity?.let {
                        OnboardingStore.showOnNextLaunch(it, scenario)
                        it.startActivity(
                            Intent(it, it::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(label, color = WeatherYouTheme.colorScheme.onSurface, fontSize = 14.sp, modifier = Modifier.padding(16.dp)) }
        }
    }
}
