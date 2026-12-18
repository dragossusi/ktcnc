package com.mindovercnc.linuxcnc.screen.tools.add.toolholder.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import ro.dragossusi.data.lathetools.api.model.ToolHolderType
import ro.dragossusi.resources.Res
import ro.dragossusi.resources.multifix_boring
import ro.dragossusi.resources.multifix_centered
import ro.dragossusi.resources.multifix_generic
import ro.dragossusi.resources.multifix_parting

@Composable
fun ToolHolderView(
    type: ToolHolderType,
    onClick: (ToolHolderType) -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val imageResource =
        when (type) {
            ToolHolderType.Generic -> Res.drawable.multifix_generic
            ToolHolderType.Boring -> Res.drawable.multifix_boring
            ToolHolderType.Centered -> Res.drawable.multifix_centered
            ToolHolderType.Parting -> Res.drawable.multifix_parting
        }

    val containerColor =
        if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface
    val border =
        if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        onClick = { onClick(type) },
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                painter = painterResource(imageResource),
                contentScale = ContentScale.Fit,
                contentDescription = type.name,
            )
            Text(
                text = type.name,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}
