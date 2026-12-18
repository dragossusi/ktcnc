package com.mindovercnc.linuxcnc.screen.conversational.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindovercnc.linuxcnc.canvas.Canvas2D
import com.mindovercnc.linuxcnc.screen.conversational.ConversationalComponent
import com.mindovercnc.linuxcnc.screen.conversational.ConversationalState
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.HorizontalSplitPane
import org.jetbrains.compose.splitpane.rememberSplitPaneState
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import splitpane.handle.horizontalSplitter
import java.util.Locale

private val GCodeTokenRegex =
    Regex(
        """(\([^)]*\)|;.*$)|(\b[Gg]\d+(?:\.\d+)?)|(\b[Mm]\d+)|(\b[XxZzYyIiJjKkRr]\s*[-+]?\d*\.?\d+)|(\b[FfSsTtPpQqLl]\s*[-+]?\d*\.?\d+)""",
        RegexOption.MULTILINE,
    )

private class GCodeVisualTransformation(
    private val commentColor: Color,
    private val gCodeColor: Color,
    private val mCodeColor: Color,
    private val axisColor: Color,
    private val paramColor: Color,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val styled = buildAnnotatedString {
            append(raw)
            for (match in GCodeTokenRegex.findAll(raw)) {
                val color = when {
                    match.groups[1] != null -> commentColor
                    match.groups[2] != null -> gCodeColor
                    match.groups[3] != null -> mCodeColor
                    match.groups[4] != null -> axisColor
                    match.groups[5] != null -> paramColor
                    else -> null
                }
                if (color != null) {
                    val weight = if (match.groups[2] != null || match.groups[3] != null) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                    addStyle(
                        SpanStyle(color = color, fontWeight = weight),
                        match.range.first,
                        match.range.last + 1,
                    )
                }
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
fun ConversationalScreenUi(
    component: ConversationalComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()
    val splitState = rememberSplitPaneState(initialPositionPercentage = 0.44f)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxSize(),
    ) {
        HorizontalSplitPane(
            splitPaneState = splitState,
            modifier = Modifier.fillMaxSize().padding(12.dp),
        ) {
            first(minSize = 280.dp) {
                EditorPanel(
                    state = state,
                    onGcodeChanged = component::onGcodeChanged,
                    onRefresh = component::refreshPreview,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            second(minSize = 320.dp) {
                PreviewPanel(
                    state = state,
                    component = component,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            horizontalSplitter()
        }
    }
}

@Composable
private fun MaterialPanelCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize(), content = content)
    }
}

@Composable
private fun PanelHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (badge != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = CircleShape,
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        actions()
    }
}

@Composable
private fun EditorPanel(
    state: ConversationalState,
    onGcodeChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lines = remember(state.gcodeText) { state.gcodeText.split("\n") }
    val errorLines = remember(state.diagnostics) {
        state.diagnostics.filter { it.isError && it.lineNumber > 0 }.map { it.lineNumber }.toSet()
    }
    val scrollState = rememberScrollState()
    val visualTransformation = remember {
        GCodeVisualTransformation(
            commentColor = Color(0xFF6A9955),
            gCodeColor = Color(0xFF4FC1FF),
            mCodeColor = Color(0xFFC586C0),
            axisColor = Color(0xFF9CDCFE),
            paramColor = Color(0xFFDCDCAA),
        )
    }

    MaterialPanelCard(modifier = modifier) {
        PanelHeader(
            icon = Icons.Default.Code,
            title = "G-Code Editor",
            badge = "${lines.size} lines",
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

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(vertical = 10.dp),
            ) {
                Column(
                    modifier = Modifier.width(44.dp).padding(end = 10.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    lines.indices.forEach { idx ->
                        val lineNo = idx + 1
                        val isError = lineNo in errorLines
                        Text(
                            text = lineNo.toString(),
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                fontFeatureSettings = "tnum",
                                color = if (isError) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                fontWeight = if (isError) FontWeight.Bold else FontWeight.Normal,
                            ),
                            textAlign = TextAlign.End,
                        )
                    }
                }

                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                )

                BasicTextField(
                    value = state.gcodeText,
                    onValueChange = onGcodeChanged,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = visualTransformation,
                    modifier = Modifier.weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                )
            }
        }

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

    MaterialPanelCard(modifier = modifier) {
        PanelHeader(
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
