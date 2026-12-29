package com.rodrigmatrix.weatheryou.components.temperature

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.domain.R as DomainR

/** The day's high and low, each marked with an icon that grows with the text. */
@Composable
fun HighLowTemperature(
    high: String,
    low: String,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    spacing: Dp = 10.dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        MarkedTemperature(Icons.Rounded.ArrowUpward, stringResource(DomainR.string.high), high, color, style)
        MarkedTemperature(Icons.Rounded.ArrowDownward, stringResource(DomainR.string.low), low, color, style)
    }
}

@Composable
private fun MarkedTemperature(icon: ImageVector, label: String, value: String, color: Color, style: TextStyle) {
    val iconSize = with(LocalDensity.current) { style.fontSize.toDp() }
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics { contentDescription = "$label $value" },
    ) {
        Image(icon, contentDescription = null, colorFilter = ColorFilter.tint(color), modifier = Modifier.size(iconSize))
        BasicText(value, style = style.copy(color = color), maxLines = 1, softWrap = false)
    }
}
