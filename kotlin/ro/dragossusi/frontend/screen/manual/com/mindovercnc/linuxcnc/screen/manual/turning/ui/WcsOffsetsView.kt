package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.dragossusi.format.toFixedDigitsString
import ro.dragossusi.model.WcsOffset

val offsetItemModifier = Modifier.fillMaxWidth()

@Composable
fun WcsOffsetsView(
    wcsOffsets: List<WcsOffset>,
    selected: WcsOffset?,
    onOffsetClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    itemModifier: Modifier = offsetItemModifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 172.dp),
        modifier = modifier.fillMaxWidth().heightIn(max = 420.dp),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(wcsOffsets, key = { it.coordinateSystem }) { offset ->
            WorkpieceOffset(
                item = offset,
                selected = selected?.coordinateSystem == offset.coordinateSystem,
                modifier = itemModifier,
                onSelected = { onOffsetClick(offset.coordinateSystem) },
            )
        }
    }
}

@Composable
fun WorkpieceOffset(
    item: WcsOffset,
    selected: Boolean,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    onSelected: () -> Unit,
) {
    val containerColor =
        if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainer
    val contentColor =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface
    val border =
        if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

    Surface(
        color = containerColor,
        contentColor = contentColor,
        border = border,
        modifier = modifier,
        shape = shape,
        onClick = onSelected,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    text = item.coordinateSystem,
                )
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active",
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = contentColor.copy(alpha = 0.2f),
            )

            OffsetMetricRow(
                axis = "X",
                value = item.xOffset.toFixedDigitsString(),
                contentColor = contentColor,
            )
            OffsetMetricRow(
                axis = "Z",
                value = item.zOffset.toFixedDigitsString(),
                contentColor = contentColor,
            )
        }
    }
}

@Composable
private fun OffsetMetricRow(
    axis: String,
    value: String,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$axis offset",
            style = MaterialTheme.typography.bodySmall,
            color = contentColor.copy(alpha = 0.78f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = contentColor,
        )
    }
}
