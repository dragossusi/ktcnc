package com.mindovercnc.linuxcnc.screen.programs.programloaded.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.canvas.Camera2D
import com.mindovercnc.linuxcnc.domain.model.ZoomRange
import com.mindovercnc.linuxcnc.screen.programs.programloaded.ProgramLoadedComponent
import com.mindovercnc.linuxcnc.widgets.ZoomControls
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.pow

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
    val liveCamera = remember { mutableStateOf<Camera2D?>(null) }
    var isInteracting by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    var zoomCommitJob by remember { mutableStateOf<Job?>(null) }

    fun commitLiveCamera() {
        val cam = liveCamera.value ?: return
        val base = turningState.value.camera
        liveCamera.value = null
        isInteracting = false
        val basePpu = base.pixelsPerUnit.takeIf { it > 0f } ?: 1f
        val factor = cam.pixelsPerUnit / basePpu
        if (factor != 1f) {
            component.zoomBy(factor = factor, pivot = Offset.Zero)
        }
        val expectedTranslate = Offset(base.translate.x * factor, base.translate.y * factor)
        val deltaTranslate = cam.translate - expectedTranslate
        if (deltaTranslate != Offset.Zero) {
            component.translate(deltaTranslate)
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxSize(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            VisualTurning(
                stateProvider = { turningState.value },
                liveCameraProvider = { liveCamera.value },
                modifier =
                    Modifier.fillMaxSize()
                        .onSizeChanged { component.setViewportSize(it) }
                        .onPointerEvent(PointerEventType.Move) {
                            if (!isInteracting) {
                                cursorScreenPos.value = it.changes.firstOrNull()?.position
                            }
                        }
                        .onPointerEvent(PointerEventType.Exit) {
                            cursorScreenPos.value = null
                        }
                        .onPointerEvent(PointerEventType.Scroll) {
                            val change = it.changes.first()
                            val dy = change.scrollDelta.y
                            if (dy == 0f) return@onPointerEvent
                            val turning = turningState.value
                            val currentCam = liveCamera.value ?: turning.camera
                            val defaultPpu = turning.defaultPixelsPerUnit.takeIf { p -> p > 0f } ?: 1f
                            val minPpu = defaultPpu * ZoomRange.start.toFloat()
                            val maxPpu = defaultPpu * ZoomRange.endInclusive.toFloat()
                            val factor = 1.25f.pow((-dy).coerceIn(-3f, 3f))
                            val newPpu = (currentCam.pixelsPerUnit * factor).coerceIn(minPpu, maxPpu)
                            if (newPpu != currentCam.pixelsPerUnit) {
                                isInteracting = true
                                liveCamera.value = currentCam.zoomTo(newPpu, pivot = change.position)
                                zoomCommitJob?.cancel()
                                zoomCommitJob = coroutineScope.launch {
                                    delay(120L)
                                    commitLiveCamera()
                                }
                            }
                        }
                        .pointerInput(component) {
                            detectDragGestures(
                                onDragStart = {
                                    zoomCommitJob?.cancel()
                                    isInteracting = true
                                    if (liveCamera.value == null) {
                                        liveCamera.value = turningState.value.camera
                                    }
                                },
                                onDragEnd = { commitLiveCamera() },
                                onDragCancel = { commitLiveCamera() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val current = liveCamera.value ?: turningState.value.camera
                                    liveCamera.value = current.panBy(dragAmount)
                                },
                            )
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

            PreviewDiagnosticsOverlay(
                component = component,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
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

@Composable
private fun PreviewDiagnosticsOverlay(
    component: ProgramLoadedComponent,
    modifier: Modifier = Modifier,
) {
    val overlayState by remember(component) {
        component.state
            .map {
                Pair(
                    it.visualTurningState.pathUiState.pathActor.worldBounds == Rect.Zero,
                    it.diagnostics.filter { diag -> diag.isError },
                )
            }
            .distinctUntilChanged()
    }.collectAsState(
        initial = Pair(
            component.state.value.visualTurningState.pathUiState.pathActor.worldBounds == Rect.Zero,
            component.state.value.diagnostics.filter { it.isError },
        )
    )

    val (isEmptyBounds, errors) = overlayState
    if (!isEmptyBounds || errors.isEmpty()) return

    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
        modifier = modifier.widthIn(max = 460.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "2D Preview Unavailable",
                    style = MaterialTheme.typography.titleSmall,
                )
                errors.take(3).forEach { diag ->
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
