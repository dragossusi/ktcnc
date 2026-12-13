package com.mindovercnc.data.linuxcnc.local

import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.dispatcher.createScope
import com.mindovercnc.linuxcnc.StatusReader
import com.mindovercnc.linuxcnc.parsing.CncStatusFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

class CncStatusRepositoryLocal
constructor(ioDispatcher: IoDispatcher, private val cncStatusFactory: CncStatusFactory) :
    CncStatusRepository {

    private val statusReader: StatusReader = StatusReader()

    override val cncStatusFlow =
        statusReader
            .refresh(100L)
            .filterNotNull()
            .map { cncStatusFactory.parse(it) }
            .shareIn(ioDispatcher.createScope(), SharingStarted.Lazily, replay = 1)
}