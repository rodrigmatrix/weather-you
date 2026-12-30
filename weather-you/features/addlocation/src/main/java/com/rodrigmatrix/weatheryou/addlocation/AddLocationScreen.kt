package com.rodrigmatrix.weatheryou.addlocation

import android.app.Activity
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.review.testing.FakeReviewManager
import com.rodrigmatrix.weatheryou.addlocation.preview.PreviewFamousCities
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.core.compose.LaunchViewEffect
import com.rodrigmatrix.weatheryou.core.extensions.toast
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.R as Strings
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddLocationScreen(
    navController: NavController,
    viewModel: AddLocationViewModel = koinViewModel(),
    onLocationLimitReached: ((limit: Int) -> Unit)? = null,
    onLocationAdded: (latitude: Double, longitude: Double) -> Unit = { _, _ -> navController.navigateUp() },
) {
    val viewState by viewModel.viewState.collectAsState()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    BackHandler {
        keyboardController?.hide()
        navController.navigateUp()
    }
    LaunchViewEffect(viewModel) { viewEffect ->
        when (viewEffect) {
            is AddLocationViewEffect.LocationAdded -> {
                keyboardController?.hide()
                onLocationAdded(viewEffect.latitude, viewEffect.longitude)
            }
            is AddLocationViewEffect.ShowError -> {
                context.toast(viewEffect.string)
            }

            is AddLocationViewEffect.ShowErrorString -> {
                context.toast(viewEffect.string)
            }

            is AddLocationViewEffect.LocationLimitReached -> {
                keyboardController?.hide()
                if (onLocationLimitReached != null) {
                    onLocationLimitReached(viewEffect.limit)
                } else {
                    context.toast(Strings.string.add_location_limit_error)
                }
            }

            AddLocationViewEffect.RequestInAppReview -> {
                runCatching {
                    val activity = context as? Activity
                    if (activity != null) {
                        val manager = if (0 != context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) {
                            FakeReviewManager(activity)
                        } else {
                            ReviewManagerFactory.create(activity)
                        }
                        viewModel.onReviewRequested()
                        val request = manager.requestReviewFlow()
                        request.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val reviewInfo = task.result
                                manager.launchReviewFlow(activity, reviewInfo)
                            }
                        }
                    }
                }
            }
        }
    }
    viewState.adOfferCity?.let { city ->
        AdOfferDialog(
            city = city,
            onAccept = { viewModel.onAdAccepted(context as Activity) },
            onDecline = viewModel::onAdDeclined,
        )
    }
    AddLocationScreen(
        viewState,
        onQueryChanged = viewModel::onQueryChanged,
        onLocationClick = { location ->
            viewModel.addLocation(location, context as Activity)
        },
        onClearQuery = {
            if (viewState.searchText.isNotEmpty()) {
                viewModel.onQueryChanged("")
            } else {
                keyboardController?.hide()
                navController.navigateUp()
            }
        },
        onFamousLocationClicked = { city ->
            viewModel.addFamousLocation(city, context as Activity)
        },
        onSearchButtonClicked = viewModel::search,
        onDismiss = {
            keyboardController?.hide()
            navController.navigateUp()
        },
    )
}

@Composable
fun AddLocationScreen(
    viewState: AddLocationViewState,
    onQueryChanged: (String) -> Unit,
    onLocationClick: (SearchAutocompleteLocation?) -> Unit,
    onFamousLocationClicked: (City) -> Unit,
    onClearQuery: () -> Unit,
    onSearchButtonClicked: () -> Unit,
    onDismiss: () -> Unit = onClearQuery,
) {
    ExpressiveAddLocationScreen(
        viewState = viewState,
        onQueryChanged = onQueryChanged,
        onLocationClick = onLocationClick,
        onFamousLocationClicked = onFamousLocationClicked,
        onClearQuery = onClearQuery,
        onSearchButtonClicked = onSearchButtonClicked,
        onDismiss = onDismiss,
    )
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(device = Devices.PIXEL_C)
@Preview(device = Devices.PIXEL_C, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AddLocationScreenPreview() {
    WeatherYouTheme {
        AddLocationScreen(
            viewState = AddLocationViewState(
                famousLocationsList = PreviewFamousCities
            ),
            { },
            { },
            { _ -> },
            { },
            {},
        )
    }
}
