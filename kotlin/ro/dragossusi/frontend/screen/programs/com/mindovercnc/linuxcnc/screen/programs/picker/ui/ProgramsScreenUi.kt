package com.mindovercnc.linuxcnc.screen.programs.picker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.screen.programs.picker.ProgramPickerState
import com.mindovercnc.linuxcnc.screen.programs.preview.ui.ProgramPreviewUi
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import components.breadcrumb.BreadCrumbData
import components.breadcrumb.BreadcrumbView
import components.filesystem.FileSystemView
import kotlinx.coroutines.launch
import kotlinx.io.files.Path

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ProgramsScreenUi(
    state: ProgramPickerState,
    onPathDropped: (Path) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scaffoldNavigator = rememberListDetailPaneScaffoldNavigator<Nothing>()
    val coroutineScope = rememberCoroutineScope()
    val isSinglePane = scaffoldNavigator.scaffoldDirective.maxHorizontalPartitions == 1

    LaunchedEffect(state.preview) {
        if (state.preview != null) {
            scaffoldNavigator.navigateTo(ListDetailPaneScaffoldRole.Detail)
        } else {
            scaffoldNavigator.navigateTo(ListDetailPaneScaffoldRole.List)
        }
    }

    val breadCrumbView = remember {
        movableContentOf<BreadCrumbData> { data ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                BreadcrumbView(
                    data = data,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                )
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!isSinglePane) {
                breadCrumbView(state.breadCrumbData)
            }
            ListDetailPaneScaffold(
                directive = scaffoldNavigator.scaffoldDirective,
                value = scaffoldNavigator.scaffoldValue,
                modifier = Modifier.weight(1f),
                listPane = {
                    AnimatedPane(Modifier.widthIn(min = 120.dp)) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(end = if (isSinglePane) 0.dp else 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isSinglePane) {
                                breadCrumbView(state.breadCrumbData)
                            }
                            ExpressivePanelCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                ExpressivePanelHeader(
                                    icon = Icons.Rounded.FolderOpen,
                                    title = "Programs",
                                )
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                                FileSystemView(
                                    data = state.fileSystemData,
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                )
                            }
                        }
                    }
                },
                detailPane = {
                    AnimatedPane(Modifier.widthIn(min = 120.dp)) {
                        ExpressivePanelCard(
                            modifier = Modifier.fillMaxSize().padding(start = if (isSinglePane) 0.dp else 6.dp),
                        ) {
                            ExpressivePanelHeader(
                                icon = Icons.Rounded.Code,
                                title = "Program Preview",
                                actions = {
                                    if (isSinglePane && scaffoldNavigator.canNavigateBack()) {
                                        FilledTonalIconButton(
                                            onClick = {
                                                coroutineScope.launch {
                                                    scaffoldNavigator.navigateBack()
                                                }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "Back to files",
                                            )
                                        }
                                    }
                                },
                            )
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            val editorModifier =
                                Modifier.fillMaxSize().programFileDropTarget { path ->
                                    onPathDropped(path)
                                }
                            ProgramPreviewUi(state.preview, editorModifier)
                        }
                    }
                },
            )
        }
    }
}
