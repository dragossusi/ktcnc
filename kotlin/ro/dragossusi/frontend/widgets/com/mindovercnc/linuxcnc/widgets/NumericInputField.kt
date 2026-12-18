package com.mindovercnc.linuxcnc.widgets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.numpad.InputDialogView
import com.mindovercnc.linuxcnc.numpad.NumPadState
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.numpad.data.UnitType
import ro.dragossusi.format.toFixedDigitsString

@Composable
fun NumericInputField(
    numericValue: String,
    inputType: InputType,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    showUnit: Boolean = false,
    enabled: Boolean = true,
) {
    var numPadState by remember { mutableStateOf<NumPadState?>(null) }

    val parsedValue = numericValue.toDoubleOrNull() ?: 0.0
    val formattedValue = parsedValue.toFixedDigitsString(inputType.maxDecimalPlaces)
    val unit = inputType.unit

    val containerColor =
        if (enabled) MaterialTheme.colorScheme.surfaceContainerHighest
        else MaterialTheme.colorScheme.surfaceContainerLow
    val contentColor =
        if (enabled) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val borderColor =
        if (enabled) MaterialTheme.colorScheme.outlineVariant
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)

    Surface(
        modifier = modifier.widthIn(min = 96.dp).heightIn(min = 44.dp),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        enabled = enabled,
        onClick = {
            numPadState = NumPadState(parsedValue, inputType)
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = formattedValue,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (unit != null && showUnit) {
                UnitText(unit)
            }
        }
    }

    numPadState?.let {
        InputDialogView(
            numPadState = it,
            onCancel = { numPadState = null },
            onSubmit = { value ->
                onValueChanged(value.toString())
                numPadState = null
            },
        )
    }
}

@Composable
private fun UnitText(unit: UnitType) {
    Text(
        text = unit.value,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}
