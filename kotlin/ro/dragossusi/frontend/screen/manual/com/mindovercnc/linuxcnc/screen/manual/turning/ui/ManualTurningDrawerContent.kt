package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.manual.root.ManualRootComponent
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningComponent
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import ro.dragossusi.model.SimpleCycle

@Composable
fun ManualTurningDrawerContent(
    rootComponent: ManualRootComponent,
    component: ManualTurningComponent,
) {
    val items = remember { SimpleCycle.entries }

    ModalDrawerSheet(
        modifier = Modifier.widthIn(min = 300.dp, max = 380.dp),
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.AutoAwesomeMosaic,
            title = "Simple Cycles",
            badge = "${items.size}",
        )
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        SimpleCyclesGrid(
            items = items,
            onCycleSelected = { simpleCycle ->
                component.setSimpleCyclesDrawerOpen(false)
                rootComponent.openSimpleCycles(simpleCycle)
            },
            contentPadding = PaddingValues(14.dp),
        )
    }
}
