package ro.dragossusi.data.common.api

import kotlinx.coroutines.flow.Flow
import ro.dragossusi.proto.linuxcnc.status.IoStatus

interface IoStatusRepository {
  val ioStatusFlow: Flow<IoStatus>
}
