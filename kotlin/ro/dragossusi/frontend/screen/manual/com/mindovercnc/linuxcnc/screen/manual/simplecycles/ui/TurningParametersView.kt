package com.mindovercnc.linuxcnc.screen.manual.simplecycles.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.manual.icons.ManualIcons
import com.mindovercnc.linuxcnc.screen.manual.icons.odTurnDetails
import com.mindovercnc.linuxcnc.screen.manual.simplecycles.SimpleCyclesComponent
import com.mindovercnc.linuxcnc.widgets.AdaptiveTwoPaneLayout
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import ro.dragossusi.model.SimpleCycleParameters

@Composable
fun TurningParametersView(
    viewModel: SimpleCyclesComponent,
    parametersState: SimpleCycleParameters.TurningParameters,
    modifier: Modifier = Modifier,
) {
    val subscript = SpanStyle(
        baselineShift = BaselineShift(-0.3f),
        fontSize = 13.sp,
    )

    AdaptiveTwoPaneLayout(
        firstLabel = "Diagram",
        secondLabel = "Parameters",
        initialSplit = 0.45f,
        firstMinSize = 260.dp,
        secondMinSize = 320.dp,
        modifier = modifier,
        firstPane = {
            ExpressivePanelCard(modifier = Modifier.fillMaxSize()) {
                ExpressivePanelHeader(
                    icon = Icons.Rounded.Architecture,
                    title = "OD Turning Diagram",
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        contentDescription = "OD Turning diagram",
                        contentScale = ContentScale.Fit,
                        imageVector = ManualIcons.odTurnDetails(),
                    )
                }
            }
        },
        secondPane = {
            ExpressivePanelCard(modifier = Modifier.fillMaxSize()) {
                ExpressivePanelHeader(
                    icon = Icons.Rounded.Tune,
                    title = "Cycle Parameters",
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Column(
                    modifier = Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CycleParameter(
                        parameterAnnotatedLabel = buildAnnotatedString {
                            append("X")
                            withStyle(subscript) { append("1") }
                        },
                        inputType = InputType.X_END,
                        value = parametersState.xEnd,
                        onValueChange = viewModel::setXEnd,
                    )
                    CycleParameter(
                        parameterAnnotatedLabel = buildAnnotatedString {
                            append("Z")
                            withStyle(subscript) { append("1") }
                        },
                        inputType = InputType.Z_END,
                        value = parametersState.zEnd,
                        onValueChange = viewModel::setZEnd,
                    )
                    CycleParameter(
                        parameterAnnotatedLabel = buildAnnotatedString {
                            append("X")
                            withStyle(subscript) { append("2") }
                        },
                        inputType = InputType.X_END,
                        value = parametersState.xEnd,
                        teachInLabel = "TeachIn X",
                        onValueChange = viewModel::setXEnd,
                        teachInClicked = viewModel::teachInXEnd,
                    )
                    CycleParameter(
                        parameterAnnotatedLabel = buildAnnotatedString {
                            append("Z")
                            withStyle(subscript) { append("2") }
                        },
                        inputType = InputType.Z_END,
                        value = parametersState.zEnd,
                        teachInLabel = "TeachIn Z",
                        onValueChange = viewModel::setZEnd,
                        teachInClicked = viewModel::teachInZEnd,
                    )
                    CycleParameter(
                        parameterLabel = "P",
                        inputType = InputType.DOC,
                        value = parametersState.doc,
                        onValueChange = viewModel::setDoc,
                    )
                    CycleParameter(
                        parameterLabel = "a",
                        inputType = InputType.TAPER_ANGLE,
                        value = parametersState.taperAngle,
                        onValueChange = viewModel::setTaperAngle,
                    )
                    CycleParameter(
                        parameterLabel = "r",
                        inputType = InputType.FILLET_RADIUS,
                        value = parametersState.filletRadius,
                        onValueChange = viewModel::setFilletRadius,
                    )
                }
            }
        },
    )
}
