package com.rodrigmatrix.weatheryou.ads.ui

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.rodrigmatrix.weatheryou.ads.BuildConfig
import com.rodrigmatrix.weatheryou.ads.analytics.logAdLoadFailed
import com.rodrigmatrix.weatheryou.ads.analytics.logAdPaid
import com.rodrigmatrix.weatheryou.ads.consent.AdConsent
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouExpressiveTokens
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R as DomainR
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.PLUS_AVAILABLE
import com.rodrigmatrix.weatheryou.domain.repository.RemoteConfigRepository
import com.rodrigmatrix.weatheryou.domain.repository.SettingsRepository
import org.koin.compose.koinInject
import kotlin.math.roundToInt

private const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
private const val AD_FORMAT = "native"
private const val FLAG_SHOW_ADS = "show_ads"
private const val FLAG_AD_NATIVE_PLACEMENT = "ad_native_placement"
private const val FLAG_NATIVE_AD_UNIT_ID = "native_ad_unit_id"
private const val FLAG_PAYWALL_OFFER_VARIANT = "paywall_offer_variant"

enum class NativeAdPlacement(val key: String) {
    HOME("home"),
    DETAILS("details"),
}

/**
 * Non-intrusive Material 3 Expressive Native Ad card for Phone & Tablet placements only.
 * Never renders on Android TV, for premium users, while loading, or when Remote Config disables it.
 */
@Composable
fun ExpressiveNativeAdCard(
    placement: NativeAdPlacement,
    onRemoveAdsClick: () -> Unit,
    modifier: Modifier = Modifier,
    useGlassStyle: Boolean = false,
) {
    val context = LocalContext.current
    val isTvDevice = remember(context) {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }
    if (isTvDevice) return

    val remoteConfigRepository: RemoteConfigRepository = koinInject()
    val settingsRepository: SettingsRepository = koinInject()
    val analytics: Analytics = koinInject()
    val canRequestAds by koinInject<AdConsent>().canRequestAds.collectAsState()

    // Default true until persisted entitlement loads so premium users never see an ad flash.
    val isPremium by settingsRepository.getIsPremiumUser().collectAsState(initial = true)
    val showAds = remoteConfigRepository.getBoolean(FLAG_SHOW_ADS)
    val placementFlag = remoteConfigRepository.getString(FLAG_AD_NATIVE_PLACEMENT).trim().lowercase()
    val placementMatches = placementFlag == "both" || placementFlag == placement.key
    val isEnabled = canRequestAds && !isPremium && placementMatches && (showAds || BuildConfig.DEBUG)

    val adUnitId = if (BuildConfig.DEBUG) {
        TEST_NATIVE_AD_UNIT_ID
    } else {
        remoteConfigRepository.getString(FLAG_NATIVE_AD_UNIT_ID).trim()
    }

    if (!isEnabled || adUnitId.isBlank()) {
        return
    }

    var nativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(context, adUnitId) {
        var isDisposed = false
        var activeAd: NativeAd? = null

        runCatching {
            val adLoader = AdLoader.Builder(context, adUnitId)
                .forNativeAd { loadedAd ->
                    if (isDisposed) {
                        loadedAd.destroy()
                        return@forNativeAd
                    }
                    if (activeAd != null && activeAd !== loadedAd) {
                        activeAd?.destroy()
                    }
                    activeAd = loadedAd
                    loadedAd.setOnPaidEventListener { analytics.logAdPaid(AD_FORMAT, placement.key, it) }
                    nativeAd = loadedAd
                }
                .withAdListener(
                    object : AdListener() {
                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            if (!isDisposed) {
                                analytics.logAdLoadFailed(AD_FORMAT, placement.key, adError)
                                nativeAd = null
                            }
                        }
                    },
                )
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build(),
                )
                .build()

            adLoader.loadAd(AdRequest.Builder().build())
        }

        onDispose {
            isDisposed = true
            activeAd?.destroy()
            activeAd = null
            nativeAd = null
        }
    }

    val currentAd = nativeAd ?: return

    val paywallVariant = remoteConfigRepository
        .getString(FLAG_PAYWALL_OFFER_VARIANT)
        .trim()
        .ifBlank { "subscription" }

    LaunchedEffect(currentAd, placement) {
        analytics.log(
            AnalyticsEvent.AD_NATIVE_IMPRESSION,
            AnalyticsParam.PLACEMENT to placement.key,
            AnalyticsParam.VARIANT to paywallVariant,
        )
    }

    val colors = WeatherYouTheme.colorScheme
    val containerColor = if (useGlassStyle) {
        WeatherYouExpressiveTokens.cardContainerColor()
    } else {
        colors.surfaceContainerLow
    }
    val borderColor = if (useGlassStyle) {
        WeatherYouExpressiveTokens.cardBorderColor()
    } else {
        colors.outlineVariant.copy(alpha = 0.45f)
    }
    val primaryTextColor = if (useGlassStyle) {
        WeatherYouExpressiveTokens.primaryContentColor()
    } else {
        colors.onSurface
    }
    val secondaryTextColor = if (useGlassStyle) {
        WeatherYouExpressiveTokens.mutedContentColor()
    } else {
        colors.onSurfaceVariant
    }
    val badgeBgColor = if (useGlassStyle) {
        Color.White.copy(alpha = 0.16f)
    } else {
        colors.secondaryContainer
    }
    val badgeTextColor = if (useGlassStyle) {
        Color.White.copy(alpha = 0.92f)
    } else {
        colors.onSecondaryContainer
    }
    val ctaBgColor = if (useGlassStyle) {
        WeatherYouExpressiveTokens.accentColor()
    } else {
        colors.primary
    }
    val ctaTextColor = if (useGlassStyle) {
        if (ctaBgColor.luminance() > 0.5f) Color(0xFF141923) else Color.White
    } else {
        colors.onPrimary
    }
    val dividerColor = if (useGlassStyle) {
        Color.White.copy(alpha = 0.12f)
    } else {
        colors.outlineVariant.copy(alpha = 0.35f)
    }
    val removeAdsColor = if (useGlassStyle) {
        WeatherYouExpressiveTokens.accentColor()
    } else {
        colors.primary
    }

    val palette = NativeAdPalette(
        primaryTextArgb = primaryTextColor.toArgb(),
        secondaryTextArgb = secondaryTextColor.toArgb(),
        badgeBgArgb = badgeBgColor.toArgb(),
        badgeTextArgb = badgeTextColor.toArgb(),
        ctaBgArgb = ctaBgColor.toArgb(),
        ctaTextArgb = ctaTextColor.toArgb(),
    )

    Surface(
        shape = WeatherYouExpressiveTokens.CardShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            AndroidView(
                factory = { viewContext ->
                    createExpressiveNativeAdView(viewContext)
                },
                update = { adView ->
                    bindExpressiveNativeAdView(
                        adView = adView,
                        nativeAd = currentAd,
                        palette = palette,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )

            if (PLUS_AVAILABLE) {
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = dividerColor,
                    modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(DomainR.string.remove_ads),
                        color = removeAdsColor,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                analytics.log(
                                    AnalyticsEvent.AD_NATIVE_REMOVE_ADS_CLICKED,
                                    AnalyticsParam.PLACEMENT to placement.key,
                                    AnalyticsParam.VARIANT to paywallVariant,
                                )
                                onRemoveAdsClick()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

private data class NativeAdPalette(
    val primaryTextArgb: Int,
    val secondaryTextArgb: Int,
    val badgeBgArgb: Int,
    val badgeTextArgb: Int,
    val ctaBgArgb: Int,
    val ctaTextArgb: Int,
)

private class NativeAdViewHolder(
    val badgeView: TextView,
    val advertiserView: TextView,
    val iconView: ImageView,
    val headlineView: TextView,
    val bodyView: TextView,
    val ctaView: TextView,
    var boundAd: NativeAd? = null,
)

private fun createExpressiveNativeAdView(context: Context): NativeAdView {
    val adView = NativeAdView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }

    val rootColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }

    // Header row with "Ad" pill badge + optional advertiser label, leaving top-right clear for AdChoices
    val headerRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, 0, dpToPx(context, 24f), 0)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
    }

    val badgeView = TextView(context).apply {
        text = "Ad"
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        includeFontPadding = false
        setPadding(
            dpToPx(context, 7f),
            dpToPx(context, 2.5f),
            dpToPx(context, 7f),
            dpToPx(context, 2.5f),
        )
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
    }

    val advertiserView = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f,
        ).apply {
            marginStart = dpToPx(context, 8f)
        }
    }

    headerRow.addView(badgeView)
    headerRow.addView(advertiserView)

    // Main compact horizontal row: 40dp rounded icon + headline/body + compact pill CTA
    val contentRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply {
            topMargin = dpToPx(context, 10f)
        }
    }

    val iconSizePx = dpToPx(context, 40f)
    val iconRadiusPx = dpToPx(context, 12f).toFloat()
    val iconView = ImageView(context).apply {
        scaleType = ImageView.ScaleType.CENTER_CROP
        clipToOutline = true
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, iconRadiusPx)
            }
        }
        layoutParams = LinearLayout.LayoutParams(iconSizePx, iconSizePx).apply {
            marginEnd = dpToPx(context, 12f)
        }
    }

    val textColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f,
        ).apply {
            marginEnd = dpToPx(context, 10f)
        }
    }

    val headlineView = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
    }

    val bodyView = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply {
            topMargin = dpToPx(context, 2f)
        }
    }

    textColumn.addView(headlineView)
    textColumn.addView(bodyView)

    val ctaView = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        minHeight = dpToPx(context, 34f)
        setPadding(
            dpToPx(context, 14f),
            dpToPx(context, 7f),
            dpToPx(context, 14f),
            dpToPx(context, 7f),
        )
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        )
    }

    contentRow.addView(iconView)
    contentRow.addView(textColumn)
    contentRow.addView(ctaView)

    rootColumn.addView(headerRow)
    rootColumn.addView(contentRow)
    adView.addView(rootColumn)

    adView.advertiserView = advertiserView
    adView.iconView = iconView
    adView.headlineView = headlineView
    adView.bodyView = bodyView
    adView.callToActionView = ctaView

    adView.tag = NativeAdViewHolder(
        badgeView = badgeView,
        advertiserView = advertiserView,
        iconView = iconView,
        headlineView = headlineView,
        bodyView = bodyView,
        ctaView = ctaView,
    )

    return adView
}

private fun bindExpressiveNativeAdView(
    adView: NativeAdView,
    nativeAd: NativeAd,
    palette: NativeAdPalette,
) {
    val holder = adView.tag as? NativeAdViewHolder ?: return
    val pillRadiusPx = dpToPx(adView.context, 999f).toFloat()

    holder.badgeView.setTextColor(palette.badgeTextArgb)
    holder.badgeView.background = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = pillRadiusPx
        setColor(palette.badgeBgArgb)
    }

    holder.advertiserView.setTextColor(palette.secondaryTextArgb)
    holder.headlineView.setTextColor(palette.primaryTextArgb)
    holder.bodyView.setTextColor(palette.secondaryTextArgb)

    holder.ctaView.setTextColor(palette.ctaTextArgb)
    holder.ctaView.background = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = pillRadiusPx
        setColor(palette.ctaBgArgb)
    }

    if (holder.boundAd === nativeAd) return

    val advertiserText = nativeAd.advertiser?.trim()
    if (!advertiserText.isNullOrEmpty()) {
        holder.advertiserView.text = advertiserText
        holder.advertiserView.visibility = View.VISIBLE
    } else {
        holder.advertiserView.visibility = View.GONE
    }

    val iconDrawable = nativeAd.icon?.drawable
    if (iconDrawable != null) {
        holder.iconView.setImageDrawable(iconDrawable)
        holder.iconView.visibility = View.VISIBLE
    } else {
        holder.iconView.setImageDrawable(null)
        holder.iconView.visibility = View.GONE
    }

    holder.headlineView.text = nativeAd.headline.orEmpty()

    val bodyText = nativeAd.body?.trim()
    if (!bodyText.isNullOrEmpty()) {
        holder.bodyView.text = bodyText
        holder.bodyView.visibility = View.VISIBLE
    } else {
        holder.bodyView.visibility = View.GONE
    }

    val ctaText = nativeAd.callToAction?.trim()
    if (!ctaText.isNullOrEmpty()) {
        holder.ctaView.text = ctaText
        holder.ctaView.visibility = View.VISIBLE
    } else {
        holder.ctaView.visibility = View.GONE
    }

    adView.setNativeAd(nativeAd)
    holder.boundAd = nativeAd
}

private fun dpToPx(context: Context, dp: Float): Int {
    return (dp * context.resources.displayMetrics.density).roundToInt()
}
