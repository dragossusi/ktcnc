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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.programs.programloaded.ProgramLoadedComponent
import editor.EditorView
import editor.FileNameHeader
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic

@Composable
internal fun ProgramLoadedScreenUi(
    component: ProgramLoadedComponent,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        StartContent(component, Modifier.weight(1f))

        VerticalDivider(thickness = 1.dp)

        EndContent(component)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StartContent(component: ProgramLoadedComponent, modifier: Modifier = Modifier) {
    val state by component.state.collectAsState()
    Column(modifier = modifier) {
        ProgramCanvas(component)
        if (state.diagnostics.isNotEmpty()) {
            DiagnosticsBanner(
                diagnostics = state.diagnostics,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        val editorState = state.editorState
        if (editorState != null) {
            EditorView(
                editorState,
                showFileName = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularWavyProgressIndicator(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun EndContent(component: ProgramLoadedComponent) {
    val state by component.state.collectAsState()

    Column(modifier = Modifier.width(420.dp)) {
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
