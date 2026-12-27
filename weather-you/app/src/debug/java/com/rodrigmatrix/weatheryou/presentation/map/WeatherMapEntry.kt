package com.rodrigmatrix.weatheryou.presentation.map

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rodrigmatrix.weatheryou.R

/** Card that opens the rain map prototype. Debug builds only. */
@Composable
fun WeatherMapEntry() {
    val context = LocalContext.current
    Surface(
        onClick = { context.startActivity(Intent(context, WeatherMapActivity::class.java)) },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(20.dp)) {
            Icon(Icons.Rounded.Map, contentDescription = null)
            Column(Modifier.padding(start = 16.dp)) {
                Text(stringResource(R.string.weather_map_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.weather_map_card_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}