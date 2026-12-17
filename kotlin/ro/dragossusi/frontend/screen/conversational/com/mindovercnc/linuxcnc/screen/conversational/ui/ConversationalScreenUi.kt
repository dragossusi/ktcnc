package com.mindovercnc.linuxcnc.screen.conversational.ui

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.canvas.Canvas2D
import com.mindovercnc.linuxcnc.screen.conversational.ConversationalComponent

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ConversationalScreenUi(
    component: ConversationalComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()

    Row(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.gcodeText,
                onValueChange = component::onGcodeChanged,
                label = { Text("G-Code (Live 2D Preview)") },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )

            if (state.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }

            if (state.diagnostics.isNotEmpty()) {
                val hasErrors = state.diagnostics.any { it.isError }
                Surface(
                    color = if (hasErrors) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (hasErrors) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        state.diagnostics.take(5).forEach { diag ->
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
        }

        VerticalDivider(thickness = 1.dp)

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Canvas2D(
                modifier = Modifier.fillMaxSize()
                    .onSizeChanged { component.setViewportSize(it) }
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

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(20.dp),
                    strokeWidth = 2.dp,
                )
            }

            IconButton(
                onClick = component::center,
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
            ) {
                Icon(imageVector = Icons.Default.Adjust, contentDescription = "Center preview")
            }
        }
    }
}
