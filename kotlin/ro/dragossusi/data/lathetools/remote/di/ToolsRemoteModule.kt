package ro.dragossusi.data.lathetools.remote.di

import org.kodein.di.DI
import org.kodein.di.bindSingleton
import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.remote.CuttingInsertsRepositoryRemote
import ro.dragossusi.data.lathetools.remote.LatheToolRepositoryRemote
import ro.dragossusi.data.lathetools.remote.ToolHolderRepositoryRemote
import ro.dragossusi.data.lathetools.remote.WorkpieceMaterialRepositoryRemote

val ToolsRemoteModule = DI.Module("tools_remote") {
    bindSingleton<ToolHolderRepository> { ToolHolderRepositoryRemote() }
    bindSingleton<CuttingInsertsRepository> { CuttingInsertsRepositoryRemote() }
    bindSingleton<LatheToolRepository> { LatheToolRepositoryRemote() }
    bindSingleton<WorkpieceMaterialRepository> { WorkpieceMaterialRepositoryRemote() }
}
