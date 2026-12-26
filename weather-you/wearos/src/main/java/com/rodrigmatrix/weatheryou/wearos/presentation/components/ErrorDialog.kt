package com.rodrigmatrix.weatheryou.wearos.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.FailureConfirmationDialog
import androidx.wear.compose.material3.confirmationDialogCurvedText

@Composable
fun ErrorDialog(
    error: String,
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    val curvedTextStyle = ConfirmationDialogDefaults.curvedTextStyle
    FailureConfirmationDialog(
        visible = visible,
        onDismissRequest = onTimeout,
        curvedText = {
            confirmationDialogCurvedText(
                text = error,
                style = curvedTextStyle,
            )
        },
        durationMillis = 3000L,
        modifier = modifier,
    ) {
        ConfirmationDialogDefaults.FailureIcon()
    }
}
