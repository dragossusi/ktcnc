package splitpane.handle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.splitpane.ExperimentalSplitPaneApi
import org.jetbrains.compose.splitpane.SplitPaneScope
import java.awt.Cursor

fun Modifier.cursorForHorizontalResize(): Modifier =
    pointerHoverIcon(PointerIcon(Cursor(Cursor.E_RESIZE_CURSOR)))

fun Modifier.cursorForVerticalResize(): Modifier =
    pointerHoverIcon(PointerIcon(Cursor(Cursor.S_RESIZE_CURSOR)))

@OptIn(ExperimentalSplitPaneApi::class)
fun SplitPaneScope.defaultSplitter() = horizontalSplitter()

@OptIn(ExperimentalSplitPaneApi::class)
fun SplitPaneScope.horizontalSplitter() {
    splitter {
        visiblePart {
            Box(
                modifier = Modifier.width(12.dp).fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.width(4.dp)
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        handle {
            Box(
                modifier = Modifier.markAsHandle()
                    .cursorForHorizontalResize()
                    .width(14.dp)
                    .fillMaxHeight()
            )
        }
    }
}

@OptIn(ExperimentalSplitPaneApi::class)
fun SplitPaneScope.verticalSplitter() {
    splitter {
        visiblePart {
            Box(
                modifier = Modifier.height(12.dp).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        handle {
            Box(
                modifier = Modifier.markAsHandle()
                    .cursorForVerticalResize()
                    .height(14.dp)
                    .fillMaxWidth()
            )
        }
    }
}
