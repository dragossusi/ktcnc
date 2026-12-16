package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import ro.dragossusi.model.SimpleCycle
import ro.dragossusi.resources.Res
import ro.dragossusi.resources.facing
import ro.dragossusi.resources.id_chamfer
import ro.dragossusi.resources.id_radius
import ro.dragossusi.resources.id_turn
import ro.dragossusi.resources.od_chamfer
import ro.dragossusi.resources.od_radius
import ro.dragossusi.resources.od_turn
import ro.dragossusi.resources.slotting
import ro.dragossusi.resources.threading
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

object SimpleCyclePainter {
    fun from(simpleCycle: SimpleCycle): DrawableResource? = when (simpleCycle) {
        SimpleCycle.Turning -> Res.drawable.od_turn
        SimpleCycle.Boring -> Res.drawable.id_turn
        SimpleCycle.OdChamfer -> Res.drawable.od_chamfer
        SimpleCycle.IdChamfer -> Res.drawable.id_chamfer
        SimpleCycle.OdRadius -> Res.drawable.od_radius
        SimpleCycle.IdRadius -> Res.drawable.id_radius
        SimpleCycle.Facing -> Res.drawable.facing
        SimpleCycle.Threading -> Res.drawable.threading
        SimpleCycle.KeySlot -> Res.drawable.slotting
        SimpleCycle.Drilling -> null
    }
}