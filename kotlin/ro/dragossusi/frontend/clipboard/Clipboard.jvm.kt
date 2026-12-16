package clipboard

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

object Clipboard {

    private val clipboard = Toolkit.getDefaultToolkit().systemClipboard

    fun write(text: String) {
        clipboard.setContents(StringSelection(text), null)
    }
}