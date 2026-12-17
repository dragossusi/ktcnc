package ro.dragossusi.data.lathetools.local

import ro.dragossusi.backend.database.dao.CuttingInsertDao
import ro.dragossusi.backend.database.entity.CuttingInsertEntity
import ro.dragossusi.backend.database.entity.LatheToolEntity
import ro.dragossusi.backend.database.entity.WorkpieceMaterialEntity
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolType
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial
import ro.dragossusi.model.TipOrientation

fun CuttingInsertEntity.toCuttingInsert(): CuttingInsert {
    return CuttingInsert(
        id = id,
        madeOf = madeOf,
        code = code,
        tipRadius = tipRadius,
        tipAngle = tipAngle,
        size = size
    )
}

fun WorkpieceMaterialEntity.toWorkpieceMaterial(): WorkpieceMaterial {
    return WorkpieceMaterial(
        id = id,
        name = name,
    )
}

fun LatheTool.toEntity(id: Int = toolId ?: 0): LatheToolEntity =
    when (this) {
        is LatheTool.Turning ->
            LatheToolEntity(
                id = id,
                insertId = insert.id,
                type = ToolType.Turning,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                frontAngle = frontAngle,
                backAngle = backAngle,
            )
        is LatheTool.Boring ->
            LatheToolEntity(
                id = id,
                insertId = insert.id,
                type = ToolType.Boring,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                frontAngle = frontAngle,
                backAngle = backAngle,
                minBoreDiameter = minBoreDiameter,
                maxZDepth = maxZDepth,
            )
        is LatheTool.Drilling ->
            LatheToolEntity(
                id = id,
                insertId = insert?.id,
                type = ToolType.Drilling,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                toolDiameter = toolDiameter,
                maxZDepth = maxZDepth,
            )
        is LatheTool.Reaming ->
            LatheToolEntity(
                id = id,
                insertId = insert?.id,
                type = ToolType.Reaming,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                toolDiameter = toolDiameter,
                maxZDepth = maxZDepth,
            )
        is LatheTool.Parting ->
            LatheToolEntity(
                id = id,
                insertId = insert.id,
                type = ToolType.Parting,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                bladeWidth = bladeWidth,
                maxXDepth = maxXDepth,
            )
        is LatheTool.Grooving ->
            LatheToolEntity(
                id = id,
                insertId = insert.id,
                type = ToolType.Grooving,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                bladeWidth = bladeWidth,
                maxXDepth = maxXDepth,
            )
        is LatheTool.OdThreading ->
            LatheToolEntity(
                id = id,
                insertId = insert.id,
                type = ToolType.OdThreading,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                minThreadPitch = minPitch,
                maxThreadPitch = maxPitch,
            )
        is LatheTool.IdThreading ->
            LatheToolEntity(
                id = id,
                insertId = insert.id,
                type = ToolType.IdThreading,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                minThreadPitch = minPitch,
                maxThreadPitch = maxPitch,
                maxZDepth = maxZDepth,
            )
        is LatheTool.Slotting ->
            LatheToolEntity(
                id = id,
                insertId = insert?.id,
                type = ToolType.Slotting,
                tipOrientation = tipOrientation.orient,
                spindleDirection = spindleDirection,
                bladeWidth = bladeWidth,
                maxZDepth = maxZDepth,
            )
    }

suspend fun LatheToolEntity.toLatheTool(cuttingInsertDao: CuttingInsertDao): LatheTool? {
    val insert = insertId?.let { cuttingInsertDao.getById(it) }
    return when (type) {
        ToolType.Turning -> {
            val cuttingInsert = insert?.toCuttingInsert() ?: return null
            LatheTool.Turning(
                toolId = id,
                insert = cuttingInsert,
                tipOrientation = TipOrientation.getOrientation(tipOrientation),
                frontAngle = frontAngle ?: 0.0,
                backAngle = backAngle ?: 0.0,
                spindleDirection = spindleDirection,
            )
        }
        ToolType.Boring -> {
            val cuttingInsert = insert?.toCuttingInsert() ?: return null
            LatheTool.Boring(
                toolId = id,
                insert = cuttingInsert,
                tipOrientation = TipOrientation.getOrientation(tipOrientation),
                frontAngle = frontAngle ?: 0.0,
                backAngle = backAngle ?: 0.0,
                spindleDirection = spindleDirection,
                minBoreDiameter = minBoreDiameter ?: 0.0,
                maxZDepth = maxZDepth ?: 0.0,
            )
        }
        ToolType.Drilling ->
            LatheTool.Drilling(
                toolId = id,
                insert = insert?.toCuttingInsert(),
                toolDiameter = toolDiameter ?: 0.0,
                maxZDepth = maxZDepth ?: 0.0,
            )
        ToolType.Reaming ->
            LatheTool.Reaming(
                toolId = id,
                insert = insert?.toCuttingInsert(),
                toolDiameter = toolDiameter ?: 0.0,
                maxZDepth = maxZDepth ?: 0.0,
            )
        ToolType.Parting -> {
            val cuttingInsert = insert?.toCuttingInsert() ?: return null
            LatheTool.Parting(
                toolId = id,
                insert = cuttingInsert,
                bladeWidth = bladeWidth ?: 0.0,
                maxXDepth = maxXDepth ?: 0.0,
            )
        }
        ToolType.Grooving -> {
            val cuttingInsert = insert?.toCuttingInsert() ?: return null
            LatheTool.Grooving(
                toolId = id,
                insert = cuttingInsert,
                tipOrientation = TipOrientation.getOrientation(tipOrientation),
                spindleDirection = spindleDirection,
                bladeWidth = bladeWidth ?: 0.0,
                maxXDepth = maxXDepth ?: 0.0,
            )
        }
        ToolType.OdThreading -> {
            val cuttingInsert = insert?.toCuttingInsert() ?: return null
            LatheTool.OdThreading(
                toolId = id,
                insert = cuttingInsert,
                minPitch = minThreadPitch ?: 0.0,
                maxPitch = maxThreadPitch ?: 0.0,
            )
        }
        ToolType.IdThreading -> {
            val cuttingInsert = insert?.toCuttingInsert() ?: return null
            LatheTool.IdThreading(
                toolId = id,
                insert = cuttingInsert,
                minPitch = minThreadPitch ?: 0.0,
                maxPitch = maxThreadPitch ?: 0.0,
                maxZDepth = maxZDepth,
            )
        }
        ToolType.Slotting ->
            LatheTool.Slotting(
                toolId = id,
                insert = insert?.toCuttingInsert(),
                bladeWidth = bladeWidth ?: 0.0,
                maxZDepth = maxZDepth ?: 0.0,
            )
        else -> null
    }
}
