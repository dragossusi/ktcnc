package ro.dragossusi.data.lathetools.remote.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance
import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.FeedsAndSpeedsRepository
import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.remote.CuttingInsertsRepositoryRemote
import ro.dragossusi.data.lathetools.remote.FeedsAndSpeedsRepositoryRemote
import ro.dragossusi.data.lathetools.remote.LatheToolRepositoryRemote
import ro.dragossusi.data.lathetools.remote.ToolHolderRepositoryRemote
import ro.dragossusi.data.lathetools.remote.ToolsRpcClient
import ro.dragossusi.data.lathetools.remote.WorkpieceMaterialRepositoryRemote

val ToolsRemoteModule = DI.Module("tools_remote") {
    bindSingleton { ToolsRpcClient(instance(), instance()) }
    bindSingleton<ToolHolderRepository> { ToolHolderRepositoryRemote(instance()) }
    bindSingleton<CuttingInsertsRepository> { CuttingInsertsRepositoryRemote(instance()) }
    bindSingleton<FeedsAndSpeedsRepository> { FeedsAndSpeedsRepositoryRemote(instance()) }
    bindSingleton<LatheToolRepository> { LatheToolRepositoryRemote(instance()) }
    bindSingleton<WorkpieceMaterialRepository> { WorkpieceMaterialRepositoryRemote(instance()) }
}
