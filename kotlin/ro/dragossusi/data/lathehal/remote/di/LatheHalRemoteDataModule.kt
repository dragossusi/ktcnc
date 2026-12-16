package ro.dragossusi.data.lathehal.remote.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.data.lathehal.api.HalRepository
import ro.dragossusi.data.lathehal.remote.HalRepositoryRemote

val LatheHalRemoteDataModule = DI.Module("lathehal_remote_data") {
    bindSingleton { HalRepositoryRemote(instance()) }
    bindSingleton<HalRepository> { instance<HalRepositoryRemote>() }
}
