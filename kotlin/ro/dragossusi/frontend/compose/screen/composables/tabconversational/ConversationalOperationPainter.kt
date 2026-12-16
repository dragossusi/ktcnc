package screen.composables.tabconversational

import ro.dragossusi.resources.Res
import ro.dragossusi.resources.facing_png
import ro.dragossusi.resources.id
import ro.dragossusi.resources.lathe_depth_step
import ro.dragossusi.resources.od
import ro.dragossusi.resources.parting
import ro.dragossusi.resources.slotting
import ro.dragossusi.resources.threading
import org.jetbrains.compose.resources.DrawableResource

object ConversationalOperationPainter {
    fun from(operation: ConversationalOperation): DrawableResource? = when (operation) {
        ConversationalOperation.OdTurning -> Res.drawable.od
        ConversationalOperation.IdTurning -> Res.drawable.id
        ConversationalOperation.Profiling -> Res.drawable.lathe_depth_step
        ConversationalOperation.Facing -> Res.drawable.facing_png
        ConversationalOperation.Grooving -> Res.drawable.parting
        ConversationalOperation.Threading -> Res.drawable.threading
        ConversationalOperation.KeySlot -> Res.drawable.slotting
        ConversationalOperation.Drilling -> null
    }
}