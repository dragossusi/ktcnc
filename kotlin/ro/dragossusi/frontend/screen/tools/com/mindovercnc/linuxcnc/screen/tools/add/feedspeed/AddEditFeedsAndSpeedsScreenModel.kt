package com.mindovercnc.linuxcnc.screen.tools.add.feedspeed

import com.arkivanov.decompose.ComponentContext
import com.mindovercnc.linuxcnc.domain.tools.CuttingInsertUseCase
import com.mindovercnc.linuxcnc.screen.BaseScreenModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kodein.di.DI
import org.kodein.di.instance
import org.kodein.di.instanceOrNull
import ro.dragossusi.model.FeedsAndSpeeds
import ro.dragossusi.model.MaterialCategory

class AddEditFeedsAndSpeedsScreenModel(di: DI, componentContext: ComponentContext) :
    BaseScreenModel<AddEditFeedsAndSpeedsState>(AddEditFeedsAndSpeedsState(), componentContext),
    AddEditFeedsAndSpeedsComponent {

    override val editItem: FeedsAndSpeeds? by di.instanceOrNull()
    private val cuttingInsertUseCase: CuttingInsertUseCase by di.instance()

    override val title: String
        get() =
            when (editItem) {
                null -> "Add Feeds & Speeds"
                else -> "Edit Feeds & Speeds"
            }

    init {
        editItem?.let(::initItem)
    }

    override fun setMinAp(value: Double) {
        mutableState.update { it.copy(minAp = value) }
    }

    override fun setMaxAp(value: Double) {
        mutableState.update { it.copy(maxAp = value) }
    }

    override fun setMinFn(value: Double) {
        mutableState.update { it.copy(minFn = value) }
    }

    override fun setMaxFn(value: Double) {
        mutableState.update { it.copy(maxFn = value) }
    }

    override fun setMinVc(value: Int) {
        mutableState.update { it.copy(minVc = value) }
    }

    override fun setMaxVc(value: Int) {
        mutableState.update { it.copy(maxVc = value) }
    }

    override fun applyChanges() {
        val current = mutableState.value
        val item = FeedsAndSpeeds(
            id = editItem?.id,
            insertId = editItem?.insertId,
            materialId = editItem?.materialId,
            materialName = current.materialName.ifBlank {
                current.materialCategory?.name ?: "Steel"
            },
            materialCategory = current.materialCategory ?: MaterialCategory.P,
            ap = current.minAp..current.maxAp,
            fn = current.minFn..current.maxFn,
            vc = current.minVc..current.maxVc,
        )
        coroutineScope.launch {
            cuttingInsertUseCase.saveFeedsAndSpeeds(item)
        }
    }

    private fun initItem(feedsAndSpeeds: FeedsAndSpeeds) {
        mutableState.update {
            it.copy(
                materialName = feedsAndSpeeds.materialName,
                materialCategory = feedsAndSpeeds.materialCategory,
                minAp = feedsAndSpeeds.ap.start,
                maxAp = feedsAndSpeeds.ap.endInclusive,
                minFn = feedsAndSpeeds.fn.start,
                maxFn = feedsAndSpeeds.fn.endInclusive,
                minVc = feedsAndSpeeds.vc.start,
                maxVc = feedsAndSpeeds.vc.endInclusive
            )
        }
    }
}
