package linuxcnc

import ro.dragossusi.proto.linuxcnc.status.IoStatus

val IoStatus.currentToolNo: Int?
    get() = if (hasToolStatus()) toolStatus.toolInSpindle else null
