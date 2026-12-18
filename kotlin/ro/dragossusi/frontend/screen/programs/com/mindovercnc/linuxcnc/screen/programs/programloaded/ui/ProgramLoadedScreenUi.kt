package com.mindovercnc.linuxcnc.screen.programs.programloaded.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.programs.programloaded.ProgramLoadedComponent
import editor.EditorView
import editor.FileNameHeader
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.HorizontalSplitPane
import org.jetbrains.compose.splitpane.VerticalSplitPane
import org.jetbrains.compose.splitpane.rememberSplitPaneState
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import splitpane.handle.horizontalSplitter
import splitpane.handle.verticalSplitter

@OptIn(ExperimentalSplitPaneApi::class)
@Composable
internal fun ProgramLoadedScreenUi(
    component: ProgramLoadedComponent,
    modifier: Modifier = Modifier
) {
    val mainSplitState = rememberSplitPaneState(initialPositionPercentage = 0.65f)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxSize(),
    ) {
        HorizontalSplitPane(
            splitPaneState = mainSplitState,
            modifier = Modifier.fillMaxSize().padding(12.dp),
        ) {
            first(minSize = 360.dp) {
                StartContent(component, Modifier.fillMaxSize())
            }
            second(minSize = 320.dp) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    EndContent(component, Modifier.fillMaxSize())
                }
            }
            horizontalSplitter()
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSplitPaneApi::class)
@Composable
private fun StartContent(component: ProgramLoadedComponent, modifier: Modifier = Modifier) {
    val diagnostics by remember(component) {
        component.state.map { it.diagnostics }.distinctUntilChanged()
    }.collectAsState(initial = component.state.value.diagnostics)

    val editorState by remember(component) {
        component.state.map { it.editorState }.distinctUntilChanged()
    }.collectAsState(initial = component.state.value.editorState)

    val verticalSplitState = rememberSplitPaneState(initialPositionPercentage = 0.55f)

    VerticalSplitPane(
        splitPaneState = verticalSplitState,
        modifier = modifier,
    ) {
        first(minSize = 180.dp) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxSize(),
            ) {
                ProgramCanvas(component, Modifier.fillMaxSize())
            }
        }
        second(minSize = 140.dp) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 1.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (diagnostics.isNotEmpty()) {
                        DiagnosticsBanner(
                            diagnostics = diagnostics,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    val currentEditor = editorState
                    if (currentEditor != null) {
                        EditorView(
                            currentEditor,
                            showFileName = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularWavyProgressIndicator()
                        }
                    }
                }
            }
        }
        verticalSplitter()
    }
}

private data class EndContentUiState(
    val editorState: editor.EditorState?,
    val toolChangeModel: ToolChangeModel?,
    val currentWcs: String,
    val positionModel: ro.dragossusi.model.PositionModel?,
    val machineStatus: MachineStatus,
    val activeCodes: List<com.mindovercnc.linuxcnc.domain.model.ActiveCode>,
)

@Composable
private fun EndContent(
    component: ProgramLoadedComponent,
    modifier: Modifier = Modifier,
) {
    val state by remember(component) {
        component.state.map {
            EndContentUiState(
                editorState = it.editorState,
                toolChangeModel = it.toolChangeModel,
                currentWcs = it.currentWcs,
                positionModel = it.positionModel,
                machineStatus = it.machineStatus,
                activeCodes = it.activeCodes,
            )
        }.distinctUntilChanged()
    }.collectAsState(
        initial = component.state.value.let {
            EndContentUiState(
                editorState = it.editorState,
                toolChangeModel = it.toolChangeModel,
                currentWcs = it.currentWcs,
                positionModel = it.positionModel,
                machineStatus = it.machineStatus,
                activeCodes = it.activeCodes,
            )
        }
    )

    Column(modifier = modifier) {
        // file name
        state.editorState?.let { editorState ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                FileNameHeader(editorState.editor.file)
            }
        }
        state.toolChangeModel?.let {
            ToolChangeDialog(
                toolChangeModel = it,
                confirmationClick = component::confirmToolChanged,
                abortClick = component::cancelToolChange
            )
        }

        state.positionModel?.let {
            ProgramCoordinatesView(currentWcs = state.currentWcs, positionModel = it)
        }
        StatusView(
            machineStatus = state.machineStatus,
            modifier = Modifier.weight(1f).padding(8.dp)
        )
        ActiveCodesView(
            activeCodes = state.activeCodes,
            modifier = Modifier.fillMaxWidth().height(80.dp),
            onCodeClicked = component::onActiveCodeClicked
        )
    }
}

@Composable
private fun DiagnosticsBanner(
    diagnostics: List<ParseDiagnostic>,
    modifier: Modifier = Modifier,
) {
    val hasErrors = diagnostics.any { it.isError }
    val containerColor =
        if (hasErrors) MaterialTheme.colorScheme.errorContainer
        else MaterialTheme.colorScheme.secondaryContainer
    val contentColor =
        if (hasErrors) MaterialTheme.colorScheme.onErrorContainer
        else MaterialTheme.colorScheme.onSecondaryContainer

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.small,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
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
            if (diagnostics.size > 5) {
                Text(
                    text = "+${diagnostics.size - 5} more diagnostic(s)",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
