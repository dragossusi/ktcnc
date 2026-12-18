package com.mindovercnc.linuxcnc.listitem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.widgets.DropDownClosedItem
import com.mindovercnc.linuxcnc.widgets.DropDownView

@Composable
fun <T> DropDownSetting(
    settingName: String,
    items: List<T>,
    selectedItem: T?,
    dropDownWidth: Dp,
    nothingSelectedString: String = "Select Item",
    modifier: Modifier = Modifier,
    onValueChanged: (T) -> Unit,
) {
    ListItem(
        modifier = modifier,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = {
            Text(
                text = settingName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
        },
        trailingContent = {
            DropDownView(
                items = items,
                selected = selectedItem,
                modifier = Modifier.width(dropDownWidth),
                onSelected = onValueChanged,
                closedItemContent = { selected ->
                    DropDownClosedItem(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = selected?.toString() ?: nothingSelectedString,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color =
                                if (selected != null) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                openedItemContent = { item ->
                    Text(
                        text = item.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.width(dropDownWidth).padding(vertical = 2.dp),
                    )
                },
            )
        },
    )
}
