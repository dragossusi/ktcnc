package ro.dragossusi.data.lathetools.local

import ro.dragossusi.backend.database.entity.CuttingInsertEntity
import ro.dragossusi.backend.database.entity.WorkpieceMaterialEntity
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial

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
