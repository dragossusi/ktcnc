package com.mindovercnc.linuxcnc.numpad

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NumPadView(
    state: NumPadState,
    modifier: Modifier = Modifier,
) {
    var numPadValue by state.stringValueState
    val signKey = state.signKey
    val dotKey = state.dotKey

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        NumPadRow(
            "1", "2", "3",
            onClick = { numPadValue += it },
            modifier = Modifier.fillMaxWidth(),
        )
        NumPadRow(
            "4", "5", "6",
            onClick = { numPadValue += it },
            modifier = Modifier.fillMaxWidth(),
        )
        NumPadRow(
            "7", "8", "9",
            onClick = { numPadValue += it },
            modifier = Modifier.fillMaxWidth(),
        )
        NumPadRow(
            signKey, "0", dotKey,
            onClick = {
                when (it) {
                    "+/-" -> state.toggleSign()
                    "." -> state.addDecimalPlace()
                    else -> numPadValue += it
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun NumPadRow(
    vararg keys: String,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        keys.forEach { key ->
            val keyModifier = Modifier.weight(1f).height(58.dp)
            if (key.isNotEmpty()) {
                val isAction = key == "+/-" || key == "."
                NumPadKey(
                    key = key,
                    onClick = onClick,
                    isAction = isAction,
                    modifier = keyModifier,
                )
            } else {
                Spacer(modifier = keyModifier)
            }
        }
    }
}
