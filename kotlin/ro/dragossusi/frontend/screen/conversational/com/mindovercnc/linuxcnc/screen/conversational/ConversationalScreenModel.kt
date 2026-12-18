package com.mindovercnc.linuxcnc.screen.conversational

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.arkivanov.decompose.ComponentContext
import com.mindovercnc.linuxcnc.canvas.Camera2D
import com.mindovercnc.linuxcnc.domain.GCodeUseCase
import com.mindovercnc.linuxcnc.domain.model.PathUiState
import com.mindovercnc.linuxcnc.screen.BaseScreenModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kodein.di.DI
import org.kodein.di.instance

class ConversationalScreenModel(di: DI, componentContext: ComponentContext) :
    BaseScreenModel<ConversationalState>(ConversationalState(), componentContext),
    ConversationalComponent {

    private val gCodeUseCase: GCodeUseCase by di.instance()
    private val viewportPadding = 60f
    private var previewJob: Job? = null

    init {
        schedulePreview(mutableState.value.gcodeText, debounceMs = 0L)
    }

    override fun onGcodeChanged(text: String) {
        mutableState.update { it.copy(gcodeText = text) }
        schedulePreview(text, debounceMs = 300L)
    }

    override fun refreshPreview() {
        schedulePreview(mutableState.value.gcodeText, debounceMs = 0L)
    }

    override fun setViewportSize(size: IntSize) {
        mutableState.update { current ->
            val wasEmpty = current.camera.viewportSize == IntSize.Zero
            val hasBounds = current.pathUiState.pathActor.worldBounds != Rect.Zero
            if (wasEmpty && size.width > 0 && size.height > 0 && hasBounds) {
                val fitted = Camera2D.fitBounds(
                    worldBounds = current.pathUiState.pathActor.worldBounds,
                    viewportSize = size,
                    paddingPx = viewportPadding,
                )
                current.copy(
                    camera = fitted,
                    pathUiState = current.pathUiState.rescaled(fitted.pixelsPerUnit),
                )
            } else {
                current.copy(camera = current.camera.copy(viewportSize = size))
            }
        }
    }

    override fun zoomIn(pivot: Offset?) = zoomByFactor(1.25f, pivot)

    override fun zoomOut(pivot: Offset?) = zoomByFactor(0.8f, pivot)

    override fun translate(offset: Offset) {
        mutableState.update { current ->
            current.copy(camera = current.camera.panBy(offset))
        }
    }

    override fun center() {
        mutableState.update { current ->
            val fitted = Camera2D.fitBounds(
                worldBounds = current.pathUiState.pathActor.worldBounds,
                viewportSize = current.camera.viewportSize,
                paddingPx = viewportPadding,
            )
            current.copy(
                camera = fitted,
                pathUiState = current.pathUiState.rescaled(fitted.pixelsPerUnit),
            )
        }
    }

    private fun zoomByFactor(factor: Float, pivot: Offset?) {
        mutableState.update { current ->
            val newPpu = (current.camera.pixelsPerUnit * factor).coerceIn(0.05f, 50_000f)
            val zoomed = current.camera.zoomTo(
                newPixelsPerUnit = newPpu,
                pivot = pivot ?: current.camera.viewportCenter(),
            )
            current.copy(
                camera = zoomed,
                pathUiState = current.pathUiState.rescaled(zoomed.pixelsPerUnit),
            )
        }
    }

    private fun schedulePreview(gcode: String, debounceMs: Long) {
        previewJob?.cancel()
        previewJob = coroutineScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            mutableState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val actor = gCodeUseCase.previewContent(gcode)
                mutableState.update { current ->
                    val fitted = Camera2D.fitBounds(
                        worldBounds = actor.worldBounds,
                        viewportSize = current.camera.viewportSize,
                        paddingPx = viewportPadding,
                    )
                    current.copy(
                        pathUiState = PathUiState(actor.rescaled(fitted.pixelsPerUnit)),
                        camera = fitted,
                        diagnostics = actor.diagnostics,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            } catch (e: Exception) {
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Preview failed",
                    )
                }
            }
        }
    }
}
