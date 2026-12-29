package com.rodrigmatrix.weatheryou.tv.presentation.settings

import android.view.Gravity
import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouSpacing
import com.rodrigmatrix.weatheryou.components.theme.WeatherYouTheme
import com.rodrigmatrix.weatheryou.domain.R
import com.rodrigmatrix.weatheryou.domain.model.AppColorPreference
import com.rodrigmatrix.weatheryou.domain.model.AppThemePreference
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppColorPreferenceOption
import com.rodrigmatrix.weatheryou.settings.presentation.settings.model.AppThemePreferenceOption
import com.rodrigmatrix.weatheryou.tv.presentation.theme.TvDarkColorScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.TvLightColorScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.carmineDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.carmineLightScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.cinnamonDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.cinnamonLightScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.darkFernDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.darkFernLightScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.freshEggplantDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.freshEggplantLightScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.gigasDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.gigasLightScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.mosqueDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.mosqueLightScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.peruTanDarkScheme
import com.rodrigmatrix.weatheryou.tv.presentation.theme.peruTanLightScheme

@Composable
fun TvThemeAndColorModeSelector(
    themeMode: AppThemePreference,
    colorMode: AppColorPreference,
    onClose: () -> Unit,
    onColorChange: (AppColorPreferenceOption) -> Unit,
    onThemeModeChange: (AppThemePreferenceOption) -> Unit,
) {
    val colors = WeatherYouTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val themeOptions = remember { AppThemePreferenceOption.entries.drop(1) }
    val colorOptions = remember { AppColorPreferenceOption.entries.drop(1) }
    val initialThemeIndex = remember(themeOptions, themeMode) {
        themeOptions.indexOfFirst { it.option == themeMode }.coerceAtLeast(0)
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Dialog(onDismissRequest = onClose) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.setGravity(Gravity.END)

        val sheetBg = colors.surfaceContainerHigh.takeOrElse { colors.surface }
        val sheetBorder = colors.outlineVariant.takeOrElse {
            colors.onSurfaceVariant.copy(alpha = 0.40f)
        }

        Column(
            modifier = Modifier.onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN &&
                    keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                ) {
                    onClose()
                    return@onKeyEvent true
                }
                false
            },
        ) {
            Surface(
                color = sheetBg,
                contentColor = colors.onSurface,
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, sheetBorder),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(340.dp)
                    .padding(14.dp)
                    .align(Alignment.End),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Text(
                        text = stringResource(R.string.theme_and_color_mode),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = WeatherYouSpacing.XSmall),
                    )

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = sheetBorder.copy(alpha = 0.55f))
                    Spacer(Modifier.height(14.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Large),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small)) {
                                Text(
                                    text = stringResource(R.string.app_theme),
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = WeatherYouSpacing.XSmall),
                                )

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.selectableGroup(),
                                ) {
                                    themeOptions.forEachIndexed { index, option ->
                                        val isSelected = option.option == themeMode
                                        TvSheetSelectableRow(
                                            label = stringResource(option.title),
                                            selected = isSelected,
                                            onClick = { onThemeModeChange(option) },
                                            leadingContent = {
                                                Icon(
                                                    painter = painterResource(option.icon),
                                                    contentDescription = null,
                                                    tint = if (isSelected) colors.primary else colors.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                            modifier = if (index == initialThemeIndex) {
                                                Modifier.focusRequester(focusRequester)
                                            } else {
                                                Modifier
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(WeatherYouSpacing.Small)) {
                                Text(
                                    text = stringResource(R.string.color_mode),
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = WeatherYouSpacing.XSmall),
                                )

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.selectableGroup(),
                                ) {
                                    colorOptions.forEach { option ->
                                        val isSelected = colorMode == option.option
                                        val optionScheme = option.tvPreviewColorScheme()
                                        TvSheetSelectableRow(
                                            label = stringResource(option.title),
                                            selected = isSelected,
                                            onClick = { onColorChange(option) },
                                            leadingContent = {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(optionScheme.primaryContainer)
                                                        .border(
                                                            width = if (isSelected) 2.dp else 1.dp,
                                                            color = if (isSelected) {
                                                                optionScheme.primary
                                                            } else {
                                                                sheetBorder
                                                            },
                                                            shape = CircleShape,
                                                        ),
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(optionScheme.primary),
                                                    )
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AppColorPreferenceOption.tvPreviewColorScheme(): ColorScheme {
    val isDark = WeatherYouTheme.isDarkTheme
    return when (this) {
        AppColorPreferenceOption.DYNAMIC -> if (isDark) TvDarkColorScheme else TvLightColorScheme
        AppColorPreferenceOption.DEFAULT -> if (isDark) TvDarkColorScheme else TvLightColorScheme
        AppColorPreferenceOption.MOSQUE -> if (isDark) mosqueDarkScheme else mosqueLightScheme
        AppColorPreferenceOption.DARK_FERN -> if (isDark) darkFernDarkScheme else darkFernLightScheme
        AppColorPreferenceOption.FRESH_EGGPLANT -> if (isDark) freshEggplantDarkScheme else freshEggplantLightScheme
        AppColorPreferenceOption.CARMINE -> if (isDark) carmineDarkScheme else carmineLightScheme
        AppColorPreferenceOption.CINNAMON -> if (isDark) cinnamonDarkScheme else cinnamonLightScheme
        AppColorPreferenceOption.PERU_TAN -> if (isDark) peruTanDarkScheme else peruTanLightScheme
        AppColorPreferenceOption.GIGAS -> if (isDark) gigasDarkScheme else gigasLightScheme
    }
}
