package ro.dragossusi.data.linuxcnc.api

import ro.dragossusi.data.linuxcnc.api.model.G53AxisLimits
import ro.dragossusi.data.linuxcnc.api.model.IniFile


interface IniFileRepository {
    fun getIniFile(): IniFile

    fun getActiveLimits(): G53AxisLimits

    fun setCustomG53AxisLimits(g53AxisLimits: G53AxisLimits)

    fun toggleCustomLimits()

    fun isCustomLimitsActive(): Boolean
}