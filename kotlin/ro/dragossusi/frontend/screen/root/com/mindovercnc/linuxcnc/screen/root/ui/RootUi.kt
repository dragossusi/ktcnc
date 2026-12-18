package com.mindovercnc.linuxcnc.screen.root.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.mindovercnc.linuxcnc.screen.root.RootComponent
import com.mindovercnc.linuxcnc.screen.root.child.RootChild

private val iconButtonModifier = Modifier.size(48.dp)

@Composable
fun RootUi(
    root: RootComponent,
    modifier: Modifier = Modifier,
    connectionLabel: String = "",
) {
    val childStack by root.childStack.subscribeAsState()
    val state by root.state.collectAsState()
    val active = childStack.active.instance
    val navigationSuiteItemColors =
        NavigationSuiteDefaults.itemColors(
            navigationBarItemColors =
                NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondary,
                    selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                ),
            navigationRailItemColors =
                NavigationRailItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondary,
                    selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                ),
        )

    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            appNavigationItems(
                tabs = root.tabs,
                enabled = true, // todo uiState.isBottomBarEnabled,
                selected = active,
                onClick = root::openTab,
                badgeValue = {
                    when (it) {
                        RootComponent.Config.Tools -> {
                            "T${state.currentTool}"
                        }
                        else -> null
                    }
                },
                colors = navigationSuiteItemColors,
            )
        },
    ) {
        Scaffold(
            topBar = { NewTopAppBar(active, connectionLabel) },
            floatingActionButton = { active.Fab(Modifier) },
            modifier = Modifier.fillMaxSize(),
        ) { padding ->
            Children(stack = childStack, modifier = Modifier.padding(padding)) {
                it.instance.Content(Modifier.fillMaxSize())
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewTopAppBar(active: RootChild, connectionLabel: String) {
    CenterAlignedTopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                active.Title(Modifier)
                if (connectionLabel.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = connectionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        },
        navigationIcon = { active.NavigationIcon(iconButtonModifier) },
        actions = { with(active) { Actions() } },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    )
}

@Composable
fun bottomBarColor(selected: Boolean, enabled: Boolean): Color {
    return when {
        selected -> MaterialTheme.colorScheme.primary
        !enabled -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
}
