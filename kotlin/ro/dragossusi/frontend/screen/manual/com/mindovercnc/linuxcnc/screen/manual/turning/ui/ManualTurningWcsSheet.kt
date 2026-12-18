package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningComponent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualTurningWcsSheet(
    sheetState: SheetState,
    component: ManualTurningComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()
    val wcs = state.wcsUiModel
    if (wcs == null) {
        Box(modifier = modifier.fillMaxWidth().padding(24.dp)) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    } else {
        ManualTurningSheet(
            modifier = modifier.fillMaxWidth(),
            sheetState = sheetState,
            wcsUiModel = wcs,
            onOffsetClick = {
                component.setActiveWcs(it)
                component.setWcsSheetVisible(false)
            },
        )
    }
}
