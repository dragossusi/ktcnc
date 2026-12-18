package com.mindovercnc.linuxcnc.screen.programs.programloaded

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.arkivanov.decompose.ComponentContext
import ro.dragossusi.data.common.api.TaskStatusRepository
import ro.dragossusi.data.linuxcnc.api.IniFileRepository
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.editor.impl.EditorLoaderImpl
import com.mindovercnc.linuxcnc.canvas.Camera2D
import com.mindovercnc.linuxcnc.domain.*
import com.mindovercnc.linuxcnc.domain.model.ActiveCode
import com.mindovercnc.linuxcnc.domain.model.PathUiState
import com.mindovercnc.linuxcnc.domain.model.ZoomRange
import com.mindovercnc.linuxcnc.screen.BaseScreenModel
import com.mindovercnc.linuxcnc.screen.programs.programloaded.ui.ToolChangeModel
import ro.dragossusi.model.MachineLimits
import editor.EditorState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.io.files.Path
import org.jetbrains.skia.Point
import org.kodein.di.DI
import org.kodein.di.instance

class ProgramLoadedScreenModel(di: DI, componentContext: ComponentContext) :
    BaseScreenModel<ProgramLoadedState>(ProgramLoadedState(), componentContext),
    ProgramLoadedComponent {

    private val file: Path by di.instance()
    private val gCodeUseCase: GCodeUseCase by di.instance()
    private val offsetsUseCase: OffsetsUseCase by di.instance()
    private val positionUseCase: PositionUseCase by di.instance()
    private val activeCodesUseCase: ActiveCodesUseCase by di.instance()
    private val programsUseCase: ProgramsUseCase by di.instance()
    private val editorLoader: EditorLoaderImpl by di.instance()
    private val spindleUseCase: SpindleUseCase by di.instance()
    private val feedUseCase: FeedUseCase by di.instance()
    private val iniFileRepository: IniFileRepository by di.instance()
    private val taskStatusRepository: TaskStatusRepository by di.instance()
    private val manualToolChangeUseCase: ManualToolChangeUseCase by di.instance()
    private val ioDispatcher: IoDispatcher by di.instance()

    // how much free space to have around the drawing
    private val viewportPadding = 70 // px
    private val toolTrace = mutableListOf<Point>()
    private var hasFittedProgram = false

    init {
        coroutineScope.launch(ioDispatcher.dispatcher) {
            val editor = editorLoader.loadEditor(file)
            mutableState.update { it.copy(editorState = EditorState(editor)) }
        }

        // programsUseCase.loadProgram(file)
        val machineLimits =
            with(iniFileRepository.getActiveLimits()) {
                MachineLimits(
                    xMin = xMinLimit ?: 0.0,
                    xMax = xMaxLimit ?: 0.0,
                    zMin = zMinLimit ?: 0.0,
                    zMax = zMaxLimit ?: 0.0
                )
            }
        mutableState.update {
            it.copy(visualTurningState = it.visualTurningState.copy(machineLimits = machineLimits))
        }

        offsetsUseCase.currentOffset
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { wcs ->
                mutableState.update {
                    it.copy(
                        currentWcs = wcs.coordinateSystem,
                        visualTurningState = it.visualTurningState.copyWithWcs(wcs)
                    )
                }
            }
            .launchIn(coroutineScope)

        coroutineScope.launch {
            val initialPathActor = gCodeUseCase.getPathActor(file)
            mutableState.update { currentState ->
                val turning = currentState.visualTurningState
                val activeLine = turning.pathUiState.pathActor.activeLine
                val hasBounds = initialPathActor.worldBounds != Rect.Zero
                val hasViewport = turning.viewportSize.width > 0 && turning.viewportSize.height > 0
                if (hasBounds && hasViewport) {
                    hasFittedProgram = true
                }
                val fittedCamera =
                    Camera2D.fitBounds(
                        worldBounds = initialPathActor.worldBounds,
                        viewportSize = turning.viewportSize,
                        paddingPx = viewportPadding.toFloat(),
                    )
                val pathActor =
                    initialPathActor
                        .rescaled(fittedCamera.pixelsPerUnit)
                        .withActiveLine(activeLine)
                val pathUiState = PathUiState(pathActor)
                val rulers = turning.programRulers.rescaled(fittedCamera.pixelsPerUnit)
                currentState.copy(
                    diagnostics = initialPathActor.diagnostics,
                    visualTurningState =
                    turning.copy(
                        pathUiState = pathUiState,
                        programRulers = rulers,
                        defaultPixelsPerUnit = fittedCamera.pixelsPerUnit,
                        scale = 1f,
                        translate = fittedCamera.translate,
                    )
                )
            }
        }

        taskStatusRepository.taskStatusFlow
            .map { it.motionLine.takeIf { line -> line > 0 } }
            .distinctUntilChanged()
            .onEach { activeLine ->
                mutableState.update { currentState ->
                    val updatedPath =
                        currentState.visualTurningState.pathUiState.withActiveLine(activeLine)
                    if (updatedPath === currentState.visualTurningState.pathUiState) {
                        currentState
                    } else {
                        currentState.copy(
                            visualTurningState =
                            currentState.visualTurningState.copy(pathUiState = updatedPath)
                        )
                    }
                }
            }
            .launchIn(coroutineScope)

        positionUseCase
            .getToolPosition()
            .distinctUntilChanged()
            .onEach { point ->
                if (toolTrace.size >= 2_000) {
                    toolTrace.removeAt(0)
                }
                toolTrace.add(point)
                mutableState.update { currentState ->
                    currentState.copy(
                        visualTurningState =
                        currentState.visualTurningState.copy(toolPosition = point)
                    )
                }
            }
            .launchIn(coroutineScope)

        activeCodesUseCase
            .getActiveCodes()
            .distinctUntilChanged()
            .onEach { codes -> mutableState.update { it.copy(activeCodes = codes) } }
            .launchIn(coroutineScope)

        programsUseCase.uiModel
            .distinctUntilChanged()
            .onEach { model -> mutableState.update { it.copy(positionModel = model) } }
            .launchIn(coroutineScope)

        spindleUseCase
            .spindleFlow()
            .distinctUntilChanged()
            .onEach { model ->
                mutableState.update {
                    it.copy(
                        machineStatus =
                        it.machineStatus.copy(
                            spindleOverride = model.spindleOverride,
                            actualSpindleSpeed = model.actualRpm
                        )
                    )
                }
            }
            .launchIn(coroutineScope)

        feedUseCase
            .feedFlow()
            .distinctUntilChanged()
            .onEach { model ->
                mutableState.update {
                    it.copy(
                        machineStatus =
                        it.machineStatus.copy(
                            feedOverride = model.feedOverride,
                        )
                    )
                }
            }
            .launchIn(coroutineScope)

        manualToolChangeUseCase.toolToChange
            .onEach { toolNo ->
                println("---update state: $toolNo")
                mutableState.update {
                    val toolChangeModel = when {
                        toolNo != null -> ToolChangeModel(toolNo)
                        else -> null
                    }
                    it.copy(toolChangeModel = toolChangeModel)
                }
            }
            .launchIn(coroutineScope)
    }

    override fun zoomOut(pivot: Offset?) = setNewScale(pivot) { it * 0.8f }

    override fun zoomIn(pivot: Offset?) = setNewScale(pivot) { it * 1.25f }

    override fun zoomBy(factor: Float, pivot: Offset?) = setNewScale(pivot) { it * factor }

    override fun center() {
        mutableState.update { currentState ->
            val turning = currentState.visualTurningState
            val fittedCamera =
                Camera2D.fitBounds(
                    worldBounds = turning.pathUiState.pathActor.worldBounds,
                    viewportSize = turning.viewportSize,
                    paddingPx = viewportPadding.toFloat(),
                )
            val pathUiState = turning.pathUiState.rescaled(fittedCamera.pixelsPerUnit)
            val rulers = turning.programRulers.rescaled(fittedCamera.pixelsPerUnit)
            currentState.copy(
                visualTurningState =
                turning.copy(
                    defaultPixelsPerUnit = fittedCamera.pixelsPerUnit,
                    scale = 1f,
                    translate = fittedCamera.translate,
                    pathUiState = pathUiState,
                    programRulers = rulers,
                )
            )
        }
    }

    override fun translate(offset: Offset) {
        mutableState.update {
            val turning = it.visualTurningState
            it.copy(
                visualTurningState =
                turning.copy(
                    translate = turning.camera.panBy(offset).translate
                )
            )
        }
    }

    override fun setViewportSize(size: IntSize) {
        mutableState.update { currentState ->
            val turning = currentState.visualTurningState
            val hasBounds = turning.pathUiState.pathActor.worldBounds != Rect.Zero
            if (!hasFittedProgram && size.width > 0 && size.height > 0 && hasBounds) {
                hasFittedProgram = true
                val fittedCamera =
                    Camera2D.fitBounds(
                        worldBounds = turning.pathUiState.pathActor.worldBounds,
                        viewportSize = size,
                        paddingPx = viewportPadding.toFloat(),
                    )
                currentState.copy(
                    visualTurningState =
                    turning.copy(
                        viewportSize = size,
                        defaultPixelsPerUnit = fittedCamera.pixelsPerUnit,
                        scale = 1f,
                        translate = fittedCamera.translate,
                        pathUiState = turning.pathUiState.rescaled(fittedCamera.pixelsPerUnit),
                        programRulers = turning.programRulers.rescaled(fittedCamera.pixelsPerUnit),
                    )
                )
            } else {
                currentState.copy(
                    visualTurningState = turning.copy(viewportSize = size)
                )
            }
        }
    }

    override fun runProgram() {
        programsUseCase.runProgram()
    }

    override fun stopProgram() {
        programsUseCase.stopProgram()
    }

    override fun confirmToolChanged() {
        coroutineScope.launch { manualToolChangeUseCase.confirmToolChange() }
    }

    override fun cancelToolChange() {
        manualToolChangeUseCase.cancelToolChange()
    }

    override fun onActiveCodeClicked(activeCode: ActiveCode) {
        activeCodesUseCase.getCodeDescription(activeCode)
    }

    private fun setNewScale(pivot: Offset? = null, block: (Float) -> Float) {
        mutableState.update { currentState ->
            val turning = currentState.visualTurningState
            val newScale =
                block(turning.scale)
                    .coerceIn(ZoomRange.start.toFloat(), ZoomRange.endInclusive.toFloat())

            if (newScale == turning.scale) {
                return@update currentState
            }

            val newPixelsPerUnit = turning.defaultPixelsPerUnit * newScale
            val zoomedCamera = turning.camera.zoomTo(
                newPixelsPerUnit = newPixelsPerUnit,
                pivot = pivot ?: turning.camera.viewportCenter(),
            )
            val pathUiState = turning.pathUiState.rescaled(zoomedCamera.pixelsPerUnit)
            val rulers = turning.programRulers.rescaled(zoomedCamera.pixelsPerUnit)
            currentState.copy(
                visualTurningState =
                turning.copy(
                    scale = newScale,
                    translate = zoomedCamera.translate,
                    pathUiState = pathUiState,
                    programRulers = rulers,
                )
            )
        }
    }
}
