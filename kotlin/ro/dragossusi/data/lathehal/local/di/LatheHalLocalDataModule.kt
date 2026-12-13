package ro.dragossusi.data.lathehal.local.di

import ro.dragossusi.data.lathehal.api.HalRepository
import ro.dragossusi.data.lathehal.local.HalRepositoryLocal
import org.kodein.di.DI
import org.kodein.di.bindSingleton

val LatheHalLocalDataModule = DI.Module("lathehal_local_data") {
    bindSingleton<HalRepository> { HalRepositoryLocal() }
}
