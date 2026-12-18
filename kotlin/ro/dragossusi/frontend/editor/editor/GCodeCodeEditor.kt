package editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GCodeCodeEditor(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorLines: Set<Int> = emptySet(),
    readOnly: Boolean = false,
) {
    val lines = remember(text) { text.split("\n") }
    val scrollState = rememberScrollState()
    val visualTransformation = remember { GCodeVisualTransformation() }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 10.dp),
        ) {
            Column(
                modifier = Modifier.width(48.dp).padding(end = 10.dp),
                horizontalAlignment = Alignment.End,
            ) {
                lines.indices.forEach { idx ->
                    val lineNo = idx + 1
                    val isError = lineNo in errorLines
                    Text(
                        text = lineNo.toString(),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            fontFeatureSettings = "tnum",
                            color = if (isError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                            fontWeight = if (isError) FontWeight.Bold else FontWeight.Normal,
                        ),
                        textAlign = TextAlign.End,
                    )
                }
            }

            VerticalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            )

            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                readOnly = readOnly,
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                visualTransformation = visualTransformation,
                modifier = Modifier.weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp),
            )
        }
    }
}
