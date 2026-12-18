package com.mindovercnc.linuxcnc.screen.conversational.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.canvas.Canvas2D
import com.mindovercnc.linuxcnc.screen.conversational.ConversationalComponent
import com.mindovercnc.linuxcnc.screen.conversational.ConversationalState
import com.mindovercnc.linuxcnc.widgets.AdaptiveTwoPaneLayout
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import editor.GCodeCodeEditor
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import java.util.Locale

@Composable
fun ConversationalScreenUi(
    component: ConversationalComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()

    AdaptiveTwoPaneLayout(
        firstLabel = "Editor",
        secondLabel = "2D Preview",
        initialSplit = 0.44f,
        firstMinSize = 280.dp,
        secondMinSize = 320.dp,
        modifier = modifier,
        firstPane = {
            EditorPanel(
                state = state,
                onGcodeChanged = component::onGcodeChanged,
                onRefresh = component::refreshPreview,
                modifier = Modifier.fillMaxSize(),
            )
        },
        secondPane = {
            PreviewPanel(
                state = state,
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

@Composable
private fun EditorPanel(
    state: ConversationalState,
    onGcodeChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineCount = remember(state.gcodeText) { state.gcodeText.count { it == '\n' } + 1 }
    val errorLines = remember(state.diagnostics) {
        state.diagnostics.filter { it.isError && it.lineNumber > 0 }.map { it.lineNumber }.toSet()
    }

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Default.Code,
            title = "G-Code Editor",
            badge = "$lineCount lines",
            actions = {
                FilledTonalIconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh preview",
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
        )

        GCodeCodeEditor(
            text = state.gcodeText,
            onTextChange = onGcodeChanged,
            errorLines = errorLines,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
        )

        DiagnosticsFooter(
            diagnostics = state.diagnostics,
            errorMessage = state.errorMessage,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
    }
}

@Composable
private fun DiagnosticsFooter(
    diagnostics: List<ParseDiagnostic>,
    errorMessage: String?,
    modifier: Modifier = Modifier,
) {
    if (errorMessage == null && diagnostics.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = CircleShape,
            modifier = modifier,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Valid G-code — ready to preview",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        return
    }

    val hasErrors = errorMessage != null || diagnostics.any { it.isError }
    Surface(
        color = if (hasErrors) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (hasErrors) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (errorMessage != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(text = errorMessage, style = MaterialTheme.typography.bodySmall)
                }
            }
            diagnostics.take(5).forEach { diag ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (diag.isError) Icons.Default.Error else Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    val prefix = if (diag.lineNumber > 0) "L${diag.lineNumber}: " else ""
                    Text(
                        text = "$prefix${diag.message}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PreviewPanel(
    state: ConversationalState,
    component: ConversationalComponent,
    modifier: Modifier = Modifier,
) {
    val cursorScreenPos = remember { mutableStateOf<Offset?>(null) }

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Default.Timeline,
            title = "2D Toolpath Preview",
            badge = "G18 XZ",
            actions = {
                if (state.isLoading) {
                    CircularWavyProgressIndicator(
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalIconButton(
                        onClick = { component.zoomOut() },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = { component.zoomIn() },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = component::center,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(Icons.Default.Adjust, contentDescription = "Fit to view", modifier = Modifier.size(18.dp))
                    }
                }
            },
        )

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier.weight(1f)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                .clip(MaterialTheme.shapes.medium),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas2D(
                    modifier = Modifier.fillMaxSize()
                        .onSizeChanged { component.setViewportSize(it) }
                        .onPointerEvent(PointerEventType.Move) {
                            cursorScreenPos.value = it.changes.firstOrNull()?.position
                        }
                        .onPointerEvent(PointerEventType.Exit) {
                            cursorScreenPos.value = null
                        }
                        .onPointerEvent(PointerEventType.Scroll) {
                            val change = it.changes.first()
                            if (change.scrollDelta.y < 0) {
                                component.zoomIn(pivot = change.position)
                            } else {
                                component.zoomOut(pivot = change.position)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                component.translate(dragAmount)
                            }
                        },
                ) { drawScope ->
                    drawScope.clipRect {
                        translate(
                            left = state.camera.translate.x,
                            top = state.camera.translate.y,
                        ) {
                            with(state.pathUiState) { drawInto(this@translate) }
                        }
                    }
                }

                cursorScreenPos.value?.let { screenPos ->
                    val world = state.camera.screenToWorld(screenPos)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                        shape = CircleShape,
                        tonalElevation = 2.dp,
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                    ) {
                        Text(
                            text = String.format(Locale.US, "X %+7.3f   Z %+7.3f", world.y, world.x),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    shape = CircleShape,
                    tonalElevation = 2.dp,
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LegendChip(label = "Feed", color = MaterialTheme.colorScheme.onSurface)
                        LegendChip(label = "Rapid", color = Color.Green)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendChip(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier.width(12.dp).height(3.dp).clip(CircleShape).background(color),
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
