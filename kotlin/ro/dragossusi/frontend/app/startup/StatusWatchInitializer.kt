package ro.dragossusi.frontend.app.startup

import StatusWatcher
import mu.KotlinLogging
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.dispatcher.createScope
import ro.dragossusi.initializer.InitializerStep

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
