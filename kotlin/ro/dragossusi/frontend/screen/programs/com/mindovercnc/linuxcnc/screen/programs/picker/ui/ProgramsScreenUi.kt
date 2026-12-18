package com.mindovercnc.linuxcnc.screen.programs.picker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import components.breadcrumb.BreadCrumbData
import components.breadcrumb.BreadcrumbView
import components.filesystem.FileSystemView
import kotlinx.coroutines.launch
import okio.Path

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ProgramsScreenUi(
    state: ProgramPickerState,
    onPathDropped: (Path) -> Unit,
    modifier: Modifier = Modifier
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
            BreadcrumbView(
                data = data,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
            )
        }
    }

    Column(modifier) {
        if (!isSinglePane) {
            breadCrumbView(state.breadCrumbData)
        }
        ListDetailPaneScaffold(
            directive = scaffoldNavigator.scaffoldDirective,
            value = scaffoldNavigator.scaffoldValue,
            modifier = Modifier.weight(1f),
            listPane = {
                AnimatedPane(Modifier.widthIn(min = 120.dp)) {
                    Column(Modifier.fillMaxSize()) {
                        if (isSinglePane) {
                            breadCrumbView(state.breadCrumbData)
                        }
                        FileSystemView(
                            data = state.fileSystemData,
                            modifier = Modifier.fillMaxWidth().weight(1f),
                        )
                    }
                }
            },
            detailPane = {
                AnimatedPane(Modifier.widthIn(min = 120.dp)) {
                    Column(Modifier.fillMaxSize()) {
                        if (isSinglePane && scaffoldNavigator.canNavigateBack()) {
                            TextButton(
                                onClick = {
                                    coroutineScope.launch { scaffoldNavigator.navigateBack() }
                                },
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to files",
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Files")
                            }
                            HorizontalDivider(thickness = 1.dp)
                        }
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
