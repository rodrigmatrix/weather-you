package com.rodrigmatrix.weatheryou.wearos.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.Typography

private val BaseWearTypography = Typography()

val WearM3Typography: Typography = BaseWearTypography.copy(
    displayLarge = BaseWearTypography.displayLarge.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    ),
    displayMedium = BaseWearTypography.displayMedium.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    ),
    displaySmall = BaseWearTypography.displaySmall.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum",
    ),
    titleLarge = BaseWearTypography.titleLarge.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
    ),
    titleMedium = BaseWearTypography.titleMedium.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = BaseWearTypography.titleSmall.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
    ),
    labelLarge = BaseWearTypography.labelLarge.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = BaseWearTypography.labelMedium.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
    ),
    labelSmall = BaseWearTypography.labelSmall.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
    ),
    bodyLarge = BaseWearTypography.bodyLarge.copy(
        fontFamily = FontFamily.SansSerif,
    ),
    bodyMedium = BaseWearTypography.bodyMedium.copy(
        fontFamily = FontFamily.SansSerif,
    ),
    bodySmall = BaseWearTypography.bodySmall.copy(
        fontFamily = FontFamily.SansSerif,
    ),
    bodyExtraSmall = BaseWearTypography.bodyExtraSmall.copy(
        fontFamily = FontFamily.SansSerif,
    ),
    numeralExtraLarge = BaseWearTypography.numeralExtraLarge.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    ),
    numeralLarge = BaseWearTypography.numeralLarge.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    ),
    numeralMedium = BaseWearTypography.numeralMedium.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum",
    ),
    numeralSmall = BaseWearTypography.numeralSmall.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum",
    ),
    numeralExtraSmall = BaseWearTypography.numeralExtraSmall.copy(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum",
    ),
)
