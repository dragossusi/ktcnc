package com.mindovercnc.linuxcnc.screen.manual.turning.ui.axis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ro.dragossusi.format.toFixedDigitsString
import ro.dragossusi.model.CoordinateAxis
import ro.dragossusi.model.CoordinateUiModel

@Composable
fun AxisCoordinate(
    axis: CoordinateAxis,
    uiModel: CoordinateUiModel,
    zeroPosClicked: () -> Unit,
    absRelClicked: () -> Unit,
    toolOffsetsClicked: () -> Unit,
    modifier: Modifier = Modifier,
    isDiameterMode: Boolean = false,
) {
    BoxWithConstraints(modifier = modifier) {
        val isCompact = maxWidth < 560.dp

        if (isCompact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AxisLetter(
                        uiModel = uiModel,
                        isDiameterMode = isDiameterMode,
                        onClick = toolOffsetsClicked,
                        size = 48.dp,
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        PrimaryPosition(
                            uiModel = uiModel,
                            isDiameterMode = isDiameterMode,
                            compact = true,
                        )
                        Spacer(Modifier.width(6.dp))
                        Units(
                            units = uiModel.units,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    SecondaryPosition(
                        uiModel = uiModel,
                        isDiameterMode = isDiameterMode,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ZeroPos(onClick = zeroPosClicked, size = 44.dp)
                        AbsRel(
                            onClick = absRelClicked,
                            isIncremental = uiModel.isIncremental,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AxisLetter(
                    uiModel = uiModel,
                    isDiameterMode = isDiameterMode,
                    onClick = toolOffsetsClicked,
                    size = 56.dp,
                )

                SecondaryPosition(
                    uiModel = uiModel,
                    isDiameterMode = isDiameterMode,
                    modifier = Modifier.widthIn(min = 84.dp),
                )

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    PrimaryPosition(
                        uiModel = uiModel,
                        isDiameterMode = isDiameterMode,
                        compact = false,
                    )
                    Spacer(Modifier.width(6.dp))
                    Units(
                        units = uiModel.units,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ZeroPos(onClick = zeroPosClicked, size = 52.dp)
                    AbsRel(
                        onClick = absRelClicked,
                        isIncremental = uiModel.isIncremental,
                    )
                }
            }
        }
    }
}

@Composable
private fun AxisLetter(
    uiModel: CoordinateUiModel,
    isDiameterMode: Boolean,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.size(size),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        onClick = onClick,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = uiModel.axis.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            if (uiModel.axis == CoordinateAxis.X && isDiameterMode) {
                Text(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 4.dp),
                    text = "\u2300",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun PrimaryPosition(
    uiModel: CoordinateUiModel,
    isDiameterMode: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val value = uiModel.primaryValue
    val formatted =
        (value * (if (isDiameterMode) 2 else 1)).toFixedDigitsString(uiModel.displayDigits)
    Text(
        modifier = modifier,
        text = formatted,
        style = MaterialTheme.typography.displaySmall.copy(
            fontSize = if (compact) 34.sp else 44.sp,
            lineHeight = if (compact) 38.sp else 48.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
        ),
        textAlign = TextAlign.End,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
    )
}

@Composable
private fun SecondaryPosition(
    uiModel: CoordinateUiModel,
    isDiameterMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val value = uiModel.secondaryValue
    if (value != null) {
        val formatted =
            (value * (if (isDiameterMode) 2 else 1)).toFixedDigitsString(uiModel.displayDigits)
        Text(
            modifier = modifier,
            text = formatted,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
            ),
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    } else {
        Spacer(modifier = modifier)
    }
}

@Composable
private fun Units(units: String, modifier: Modifier = Modifier) {
    Text(
        text = units.lowercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun ZeroPos(
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.size(size),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        onClick = onClick,
    ) {
        val color = LocalContentColor.current
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = ZeroPosTokens.innerPadding.toPx().coerceAtMost(this.size.minDimension * 0.25f)
            val gap = ZeroPosTokens.distanceBetweenLines.toPx() / 2
            drawLine(
                start = Offset(pad, this.size.height - pad - gap),
                end = Offset(this.size.width - pad - gap, pad),
                color = color,
                cap = ZeroPosTokens.linesCap,
                strokeWidth = ZeroPosTokens.lineThickness.toPx(),
            )
            drawLine(
                start = Offset(pad + gap, this.size.height - pad),
                end = Offset(this.size.width - pad, pad + gap),
                color = color,
                cap = ZeroPosTokens.linesCap,
                strokeWidth = ZeroPosTokens.lineThickness.toPx(),
            )
        }
    }
}

@Composable
private fun AbsRel(
    onClick: () -> Unit,
    isIncremental: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (isIncremental) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        }
    val contentColor =
        if (isIncremental) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    Surface(
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(44.dp).widthIn(min = 64.dp),
        onClick = onClick,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Text(
                text = if (isIncremental) "INC" else "ABS",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
