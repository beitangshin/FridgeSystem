package com.fridgesystem.domain.usecase

import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.data.model.UnitType
import javax.inject.Inject

class InventoryRules @Inject constructor() {
    fun validateFridgeName(name: String) {
        require(name.isNotBlank()) { "名称不能为空" }
    }

    fun validateFoodInput(name: String, quantity: Double, unit: UnitType) {
        validateFridgeName(name)
        require(quantity > 0) { "数量必须大于 0" }
        require(unit.displayName.isNotBlank()) { "单位不能为空" }
    }

    fun validateCompartmentName(name: String) {
        require(name.isNotBlank()) { "格子名称不能为空" }
    }

    fun calculateNextQuantity(currentQuantity: Double, type: TransactionType, amount: Double): Double {
        require(type != TransactionType.ADJUST && type != TransactionType.MOVE) { "直接库存变更请使用编辑功能" }
        require(amount > 0) { "数量必须大于 0" }
        val nextQuantity = when (type) {
            TransactionType.IN -> currentQuantity + amount
            TransactionType.OUT -> currentQuantity - amount
            TransactionType.ADJUST, TransactionType.MOVE -> currentQuantity
        }
        require(nextQuantity >= 0) { "出库后库存不能小于 0" }
        return nextQuantity
    }
}
