package ro.dragossusi.frontend.app.startup

import mu.KotlinLogging
import ro.dragossusi.data.lathehal.remote.HalRepositoryRemote
import ro.dragossusi.initializer.InitializerStep

class RemoteHalInitializer(
    private val halRepositoryRemote: HalRepositoryRemote,
) : InitializerStep {
    override suspend fun initialise() {
        LOG.info { "Initializing remote HAL component and pins" }
        halRepositoryRemote.initialize()
        LOG.info { "Remote HAL initialized" }
    }

    companion object {
        private val LOG = KotlinLogging.logger("RemoteHalInitializer")
    }
}
