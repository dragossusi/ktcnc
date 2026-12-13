package startup

import StatusWatcher
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.dispatcher.createScope
import ro.dragossusi.initializer.InitializerStep
import mu.KotlinLogging

class StatusWatchInitializer(
    private val statusWatcher: StatusWatcher,
    private val ioDispatcher: IoDispatcher
) : InitializerStep {
    override suspend fun initialise() {
        LOG.info { "Starting status watcher" }
        statusWatcher.launchIn(ioDispatcher.createScope())
    }

    companion object {
        private val LOG = KotlinLogging.logger("StatusWatchInitializer")
    }
}