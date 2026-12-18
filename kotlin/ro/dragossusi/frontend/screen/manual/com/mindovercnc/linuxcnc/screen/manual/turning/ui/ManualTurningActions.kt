package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningComponent
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningState
import ro.dragossusi.model.WcsUiModel

@Composable
fun RowScope.ManualTurningActions(component: ManualTurningComponent) {
    val state by component.state.collectAsState()

    state.wcsUiModel?.let { uiModel ->
        WcsAction(uiModel, onClick = { component.setWcsSheetVisible(true) })
    }
    DrawerAction(component)
    VirtualLimitsAction(state = state, component = component)
}

@Composable
private fun DrawerAction(component: ManualTurningComponent) {
    IconButton(onClick = { component.setSimpleCyclesDrawerOpen(true) }) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesomeMosaic,
            contentDescription = "Simple Cycles",
        )
    }
}

@Composable
private fun VirtualLimitsAction(
    state: ManualTurningState,
    component: ManualTurningComponent,
    modifier: Modifier = Modifier,
) {
    val isActive = state.virtualLimitsUiModel != null
    IconButton(
        enabled = state.virtualLimitsAvailable,
        onClick = { component.setVirtualLimitsActive(!isActive) },
        modifier = modifier,
    ) {
        Icon(
            tint =
                if (isActive) MaterialTheme.colorScheme.primary
                else LocalContentColor.current,
            imageVector = if (isActive) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = "Virtual Limits",
        )
    }
}

@Composable
private fun WcsAction(
    uiModel: WcsUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = modifier.padding(end = 4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.MyLocation,
            contentDescription = "Workpiece Coordinate System",
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = uiModel.activeOffset,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
