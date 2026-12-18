package editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import editor.util.loadableScoped
import editor.util.withoutWidthConstraints
import kotlinx.io.files.Path
import org.kodein.di.compose.rememberInstance
import ro.dragossusi.editor.textlines.TextLineContent
import ro.dragossusi.editor.textlines.TextLines
import ro.dragossusi.editor.type.EditorFileType
import ro.dragossusi.editor.type.EditorFileTypeHandler
import scroll.VerticalScrollbar
import scroll.draggableScroll

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EditorView(
    state: EditorState,
    showFileName: Boolean = true,
    modifier: Modifier = Modifier,
    activeLine: Int? = null,
    errorLines: Set<Int> = emptySet(),
) {
    val model = state.editor
    key(model) {
        Surface(
            modifier = modifier,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            val (lines) = loadableScoped(model.lines)

            if (lines != null) {
                TypedEditor(model.file) {
                    Lines(
                        file = model.file,
                        lines = lines,
                        showFileName = showFileName,
                        activeLine = activeLine,
                        errorLines = errorLines,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularWavyProgressIndicator(modifier = Modifier.size(36.dp))
                }
            }
        }
    }
}

@Composable
private fun TypedEditor(path: Path, content: @Composable () -> Unit) {
    val editorTypeHandle: EditorFileTypeHandler by rememberInstance()
    val type = remember(path) { editorTypeHandle.getFileType(path) }

    CompositionLocalProvider(LocalEditorFileType provides type, content = content)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Lines(
    file: Path,
    lines: TextLines,
    showFileName: Boolean,
    activeLine: Int?,
    errorLines: Set<Int>,
    modifier: Modifier = Modifier,
) {
    val size by lines.size.collectAsState()
    val scope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val fileType = LocalEditorFileType.current
    val gutterWidth = remember(size) {
        val digits = size.coerceAtLeast(1).toString().length.coerceAtLeast(3)
        (digits * 10 + 18).dp
    }

    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().draggableScroll(scrollState, scope),
            state = scrollState,
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            if (showFileName) {
                stickyHeader {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        FileNameHeader(file, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            items(size) { index ->
                val line = lines[index]
                val isError = line.number in errorLines
                val isActive = activeLine != null && line.number == activeLine
                LineRow(
                    line = line,
                    gutterWidth = gutterWidth,
                    isGCode = fileType == EditorFileType.GCODE,
                    isActive = isActive,
                    isError = isError,
                )
            }
        }

        VerticalScrollbar(Modifier.align(Alignment.CenterEnd).width(16.dp), scrollState)
    }
}

@Composable
private fun LineRow(
    line: TextLineContent,
    gutterWidth: androidx.compose.ui.unit.Dp,
    isGCode: Boolean,
    isActive: Boolean,
    isError: Boolean,
) {
    val rowBg = when {
        isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
        isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else -> Color.Transparent
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().height(22.dp).background(rowBg),
    ) {
        DisableSelection {
            Text(
                text = line.number.toString(),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontFeatureSettings = "tnum",
                    color = when {
                        isError -> MaterialTheme.colorScheme.error
                        isActive -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    },
                    fontWeight = if (isError || isActive) FontWeight.Bold else FontWeight.Normal,
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.width(gutterWidth).padding(end = 10.dp),
            )
            VerticalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            )
            val formatted = remember(line.text, isGCode) {
                val expanded = line.text.replace("\t", "    ")
                if (isGCode) highlightGCode(expanded) else androidx.compose.ui.text.AnnotatedString(expanded)
            }
            Text(
                text = formatted,
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                softWrap = false,
                modifier = Modifier.weight(1f)
                    .withoutWidthConstraints()
                    .padding(horizontal = 12.dp),
            )
        }
    }
}
