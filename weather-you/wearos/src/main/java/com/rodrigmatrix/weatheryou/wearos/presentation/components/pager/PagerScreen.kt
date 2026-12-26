package com.rodrigmatrix.weatheryou.wearos.presentation.components.pager

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.material3.AnimatedPage
import androidx.wear.compose.material3.HorizontalPageIndicator
import androidx.wear.compose.material3.HorizontalPagerScaffold
import androidx.wear.compose.material3.PagerScaffoldDefaults

@Composable
fun PagerScreen(
    modifier: Modifier = Modifier,
    state: PagerState,
    content: @Composable (Int) -> Unit,
) {
    HorizontalPagerScaffold(
        pagerState = state,
        modifier = modifier.fillMaxSize(),
        pageIndicator = {
            HorizontalPageIndicator(pagerState = state)
        },
        pageIndicatorAnimationSpec = PagerScaffoldDefaults.FadeOutAnimationSpec,
    ) {
        HorizontalPager(
            state = state,
            flingBehavior = PagerScaffoldDefaults.snapWithSpringFlingBehavior(state = state),
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            AnimatedPage(
                pageIndex = page,
                pagerState = state,
            ) {
                content(page)
            }
        }
    }
}
