package ro.dragossusi.data.lathetools.local.di

import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.FeedsAndSpeedsRepository
import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.local.CuttingInsertsRepositoryLocal
import ro.dragossusi.data.lathetools.local.FeedsAndSpeedsRepositoryLocal
import ro.dragossusi.data.lathetools.local.LatheToolRepositoryLocal
import ro.dragossusi.data.lathetools.local.ToolHolderRepositoryLocal
import ro.dragossusi.data.lathetools.local.WorkpieceMaterialRepositoryLocal
import org.kodein.di.DI
import org.kodein.di.bindSingleton
import org.kodein.di.instance

val ToolsLocalModule = DI.Module("tools_local") {
    bindSingleton<ToolHolderRepository> { ToolHolderRepositoryLocal(instance(), instance()) }
    bindSingleton<CuttingInsertsRepository> { CuttingInsertsRepositoryLocal(instance()) }
    bindSingleton<FeedsAndSpeedsRepository> { FeedsAndSpeedsRepositoryLocal(instance()) }
    bindSingleton<LatheToolRepository> { LatheToolRepositoryLocal(instance(), instance()) }
    bindSingleton<WorkpieceMaterialRepository> { WorkpieceMaterialRepositoryLocal(instance()) }
}