package com.mindovercnc.linuxcnc.widgets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun <T> DropDownView(
    items: List<T>,
    selected: T?,
    onSelected: (T) -> Unit,
    closedItemContent: @Composable (T?) -> Unit,
    openedItemContent: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
    dropDownListModifier: Modifier = Modifier,
) {
    var isOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            onClick = { isOpen = true },
        ) {
            closedItemContent(selected)
        }
        DropDownList(
            modifier = dropDownListModifier,
            requestToOpen = isOpen,
            list = items,
            onDismiss = { isOpen = false },
            onSelected = onSelected,
            itemContent = openedItemContent,
        )
    }
}

@Composable
fun DropDownClosedItem(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.weight(1f, fill = false)) {
            content.invoke()
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun <T> DropDownList(
    modifier: Modifier = Modifier,
    columnModifier: Modifier = Modifier,
    requestToOpen: Boolean = false,
    list: List<T>,
    onDismiss: () -> Unit,
    onSelected: (T) -> Unit,
    itemContent: @Composable (T) -> Unit,
) {
    DropdownMenu(
        modifier = columnModifier,
        expanded = requestToOpen,
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        list.forEach { content ->
            DropdownMenuItem(
                modifier = modifier,
                onClick = {
                    onDismiss()
                    onSelected(content)
                },
                text = { itemContent(content) },
            )
        }
    }
}
