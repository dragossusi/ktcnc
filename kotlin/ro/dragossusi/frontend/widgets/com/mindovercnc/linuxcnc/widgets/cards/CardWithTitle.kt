package com.mindovercnc.linuxcnc.widgets.cards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CardWithTitle(
    cardTitle: String,
    contentSpacing: Dp = 12.dp,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    cardCornerRadius: Dp = 16.dp,
    cardElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(cardCornerRadius),
        modifier = modifier,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = cardElevation,
        tonalElevation = 1.dp,
        color = color,
    ) {
        CardWithTitleContent(
            cardTitle = cardTitle,
            contentSpacing = contentSpacing,
            content = content,
        )
    }
}

@Composable
fun CardWithTitle(
    cardTitle: String,
    onClick: () -> Unit,
    contentSpacing: Dp = 12.dp,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    cardCornerRadius: Dp = 16.dp,
    cardElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(cardCornerRadius),
        modifier = modifier,
        color = color,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = cardElevation,
        tonalElevation = 1.dp,
        onClick = onClick,
    ) {
        CardWithTitleContent(
            cardTitle = cardTitle,
            contentSpacing = contentSpacing,
            content = content,
        )
    }
}

@Composable
private fun CardWithTitleContent(
    cardTitle: String,
    contentSpacing: Dp = 12.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            text = cardTitle,
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Box(modifier = Modifier.fillMaxWidth().padding(contentSpacing)) { content.invoke() }
    }
}
