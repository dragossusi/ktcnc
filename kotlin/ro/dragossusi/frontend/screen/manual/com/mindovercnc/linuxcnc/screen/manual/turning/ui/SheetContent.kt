package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import kotlinx.coroutines.launch
import ro.dragossusi.model.WcsUiModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManualTurningSheet(
    sheetState: SheetState,
    wcsUiModel: WcsUiModel,
    onOffsetClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.MyLocation,
            title = "Workpiece Coordinate Systems",
            badge = wcsUiModel.selected?.coordinateSystem,
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        WcsOffsetsView(
            wcsOffsets = wcsUiModel.wcsOffsets,
            selected = wcsUiModel.selected,
            contentPadding = PaddingValues(vertical = 4.dp),
            onOffsetClick = { selectedWcs ->
                onOffsetClick(selectedWcs)
                scope.launch {
                    sheetState.hide()
                }
            },
        )
    }
}
