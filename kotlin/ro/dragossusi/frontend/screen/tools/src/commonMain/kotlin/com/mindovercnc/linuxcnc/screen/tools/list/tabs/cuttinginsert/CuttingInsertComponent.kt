package com.mindovercnc.linuxcnc.screen.tools.list.tabs.cuttinginsert

import com.mindovercnc.linuxcnc.screen.AppScreenComponent
import ro.dragossusi.data.lathetools.api.model.CuttingInsert

interface CuttingInsertComponent : AppScreenComponent<CuttingInsertState> {
    fun loadCuttingInserts()
    fun deleteCuttingInsert(insert: CuttingInsert)
    fun requestDeleteCuttingInsert(cuttingInsert: CuttingInsert)
    fun cancelDeleteCuttingInsert()
}
