package com.mindovercnc.linuxcnc.screen.programs.programloaded.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.programs.programloaded.ProgramLoadedComponent
import com.mindovercnc.linuxcnc.widgets.ZoomControls
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ProgramCanvas(
    component: ProgramLoadedComponent,
    modifier: Modifier = Modifier
) {
    val turningState = remember(component) {
        component.state.map { it.visualTurningState }.distinctUntilChanged()
    }.collectAsState(initial = component.state.value.visualTurningState)

    val cursorScreenPos = remember { mutableStateOf<Offset?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            VisualTurning(
                stateProvider = { turningState.value },
                modifier =
                    Modifier.fillMaxSize()
                        .onSizeChanged { component.setViewportSize(it) }
                        .onPointerEvent(PointerEventType.Move) {
                            cursorScreenPos.value = it.changes.firstOrNull()?.position
                        }
                        .onPointerEvent(PointerEventType.Exit) {
                            cursorScreenPos.value = null
                        }
                        .onPointerEvent(PointerEventType.Scroll) {
                            val change = it.changes.first()
                            val zoomIn = change.scrollDelta.y < 0
                            if (zoomIn) {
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
                        }
            )

            CursorCoordinatesOverlay(
                cursorPosState = cursorScreenPos,
                cameraProvider = { turningState.value.camera },
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
            )

            PathLegendPill(
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            )

            ZoomControlsOverlay(
                component = component,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
            )

            CenterButton(
                onClick = component::center,
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
            )
        }
    }
}

@Composable
private fun ZoomControlsOverlay(
    component: ProgramLoadedComponent,
    modifier: Modifier = Modifier,
) {
    val zoomState by remember(component) {
        component.state
            .map { Triple(it.visualTurningState.scale, it.visualTurningState.canZoomIn, it.visualTurningState.canZoomOut) }
            .distinctUntilChanged()
    }.collectAsState(
        initial = Triple(
            component.state.value.visualTurningState.scale,
            component.state.value.visualTurningState.canZoomIn,
            component.state.value.visualTurningState.canZoomOut,
        )
    )

    ZoomControls(
        value = zoomState.first,
        onZoomIn = { component.zoomIn() },
        onZoomOut = { component.zoomOut() },
        zoomInEnabled = zoomState.second,
        zoomOutEnabled = zoomState.third,
        modifier = modifier,
    )
}

@Composable
private fun CursorCoordinatesOverlay(
    cursorPosState: State<Offset?>,
    cameraProvider: () -> com.mindovercnc.linuxcnc.canvas.Camera2D,
    modifier: Modifier = Modifier,
) {
    val screenPos = cursorPosState.value ?: return
    val world = cameraProvider().screenToWorld(screenPos)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier,
    ) {
        Text(
            text = String.format(Locale.US, "X %+7.3f   Z %+7.3f", world.y, world.x),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun PathLegendPill(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendItem(label = "Feed", color = MaterialTheme.colorScheme.onSurface)
            LegendItem(label = "Rapid", color = Color.Green)
            LegendItem(label = "Active", color = Color.Yellow)
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .width(12.dp)
                .height(2.5.dp)
                .background(color),
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun CenterButton(onClick: () -> Unit, modifier: Modifier) {
    IconButton(onClick = onClick, modifier) {
        Icon(imageVector = Icons.Default.Adjust, contentDescription = "Center view")
    }
}
