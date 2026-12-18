package com.mindovercnc.linuxcnc.screen.tools.list.tabs.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.LatheToolsState
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.ui.DirectionItem
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.ui.TipOrientationUi
import kotlinx.datetime.LocalTime
import kotlinx.datetime.format
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.format.toFixedDigitsString

@Composable
fun LatheToolsContent(
    state: LatheToolsState,
    modifier: Modifier = Modifier,
    onDelete: (LatheTool) -> Unit,
    onEdit: (LatheTool) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxSize(),
    ) {
        if (state.latheTools.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No lathe tools yet — tap + to add one",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 310.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(state.latheTools, key = { idx, t -> t.toolId ?: idx }) { index, item ->
                    LatheToolCard(
                        index = index,
                        item = item,
                        onEditClicked = onEdit,
                        onDeleteClicked = onDelete,
                    )
                }
            }
        }
    }
}

@Composable
private fun LatheToolCard(
    index: Int,
    item: LatheTool,
    onEditClicked: (LatheTool) -> Unit,
    onDeleteClicked: (LatheTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = CircleShape,
                ) {
                    Text(
                        text = "#${item.toolId ?: (index + 1)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = item.type.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalIconButton(
                    onClick = { onEditClicked(item) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit tool", modifier = Modifier.size(18.dp))
                }
                FilledTonalIconButton(
                    onClick = { onDeleteClicked(item) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete tool", modifier = Modifier.size(18.dp))
                }
            }

            ToolSubtypeDetails(item)

            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TipOrientationUi(
                        orientation = item.tipOrientation,
                        modifier = Modifier.size(32.dp),
                        onClick = {},
                    )
                    DirectionItem(spindleDirection = item.spindleDirection)
                }
                UsageTime(seconds = item.secondsUsed)
            }
        }
    }
}

@Composable
private fun ToolSubtypeDetails(item: LatheTool) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (item) {
            is LatheTool.Turning -> {
                CutterProperties(insert = item.insert)
                DetailRow("Angles", "Front ${item.frontAngle.toFixedDigitsString(1)}° / Back ${item.backAngle.toFixedDigitsString(1)}°")
            }
            is LatheTool.Boring -> {
                CutterProperties(insert = item.insert)
                DetailRow("Min Bore / Max Z", "Ø${item.minBoreDiameter.toFixedDigitsString(1)} / ${item.maxZDepth.toFixedDigitsString(1)} mm")
            }
            is LatheTool.Drilling -> {
                DetailRow("Diameter / Max Z", "Ø${item.toolDiameter.toFixedDigitsString(1)} / ${item.maxZDepth.toFixedDigitsString(1)} mm")
            }
            is LatheTool.Reaming -> {
                DetailRow("Diameter / Max Z", "Ø${item.toolDiameter.toFixedDigitsString(1)} / ${item.maxZDepth.toFixedDigitsString(1)} mm")
            }
            is LatheTool.Parting -> {
                CutterProperties(insert = item.insert)
                DetailRow("Blade / Max X", "${item.bladeWidth.toFixedDigitsString(1)} / ${item.maxXDepth.toFixedDigitsString(1)} mm")
            }
            is LatheTool.Grooving -> {
                CutterProperties(insert = item.insert)
                DetailRow("Blade / Max X", "${item.bladeWidth.toFixedDigitsString(1)} / ${item.maxXDepth.toFixedDigitsString(1)} mm")
            }
            is LatheTool.OdThreading -> {
                CutterProperties(insert = item.insert)
                DetailRow("Pitch Range", "${item.minPitch.toFixedDigitsString(2)} – ${item.maxPitch.toFixedDigitsString(2)} mm")
            }
            is LatheTool.IdThreading -> {
                CutterProperties(insert = item.insert)
                DetailRow("Pitch Range", "${item.minPitch.toFixedDigitsString(2)} – ${item.maxPitch.toFixedDigitsString(2)} mm")
            }
            is LatheTool.Slotting -> {
                DetailRow("Blade / Max Z", "${item.bladeWidth.toFixedDigitsString(1)} / ${item.maxZDepth.toFixedDigitsString(1)} mm")
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}

@Composable
fun CutterProperties(insert: CuttingInsert, modifier: Modifier = Modifier) {
    val radiusText = remember(insert.tipRadius) { "R${insert.tipRadius.toFixedDigitsString(1)}" }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = CircleShape,
        ) {
            Text(
                text = insert.code ?: "--",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
        Text(text = insert.madeOf.name, style = MaterialTheme.typography.bodySmall)
        Text(
            text = radiusText,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun UsageTime(seconds: Double, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val secondsText = remember(seconds) {
            LocalTime.fromSecondOfDay(seconds.toInt().coerceIn(0, 86_399)).format(LocalTime.Formats.ISO)
        }
        Icon(
            Icons.Default.DateRange,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = secondsText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}
