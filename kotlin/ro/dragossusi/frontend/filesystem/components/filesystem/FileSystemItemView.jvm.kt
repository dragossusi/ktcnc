package components.filesystem

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropTransferAction
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.DragAndDropTransferable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import okio.Path
import okio.Path.Companion.toPath
import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.Transferable
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.time.toJavaInstant

@OptIn(ExperimentalTime::class)
@Composable
fun FileSystemItemView(item: FileSystemItemData, modifier: Modifier = Modifier) {
    ContextMenuArea(
        items = {
            listOf(ContextMenuItem("Copy", item.onCopy))
        }
    ) {
        val itemModifier = if (item.isDirectory) {
            modifier.clickable(onClick = item.onClick)
        } else {
            val okioPath = remember(item.path) { item.path.toPath() }
            modifier.clickable(onClick = item.onClick).fileDragSource(okioPath)
        }
        ListItem(
            modifier = itemModifier,
            colors = ListItemDefaults.colors(containerColor = colorFor(item)),
            headlineContent = {
                Text(
                    textAlign = TextAlign.Left,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    text = item.title
                )
            },
            supportingContent = item.lastModified?.let { lastModified ->
                {
                    Text(
                        textAlign = TextAlign.Left,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Light,
                        text = millisToLastModified(lastModified)
                    )
                }
            },
            leadingContent = { FileImage(item) }
        )
    }
}

private val formatter = DateTimeFormatter.ISO_DATE.withZone(ZoneId.systemDefault())

@OptIn(ExperimentalTime::class)
internal fun millisToLastModified(instant: Instant): String {
    return formatter.format(instant.toJavaInstant())
}

@OptIn(ExperimentalComposeUiApi::class)
private fun Modifier.fileDragSource(path: Path): Modifier = dragAndDropSource() { offset ->
    DragAndDropTransferData(
        DragAndDropTransferable(
            OkioPathTransferable(path)
        ),
        supportedActions = listOf(
            DragAndDropTransferAction.Copy,
            DragAndDropTransferAction.Move,
            DragAndDropTransferAction.Link,
        ),
        onTransferCompleted = { action ->
            when (action) {
                null -> println("Transfer aborted")
                DragAndDropTransferAction.Copy -> println("Copied")
                DragAndDropTransferAction.Move -> println("Moved")
                DragAndDropTransferAction.Link -> println("Linked")
            }
        },
        dragDecorationOffset = offset
    )
}

class OkioPathTransferable(private val path: Path) : Transferable {
    override fun getTransferDataFlavors(): Array<DataFlavor> {
        return arrayOf(DataFlavor.javaFileListFlavor)
    }

    override fun isDataFlavorSupported(p0: DataFlavor?): Boolean {
        return p0?.isFlavorJavaFileListType == true
    }

    override fun getTransferData(p0: DataFlavor?): Any {
        return listOf(path.toFile())
    }
}