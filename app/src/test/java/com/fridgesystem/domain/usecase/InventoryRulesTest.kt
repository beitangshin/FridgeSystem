package com.fridgesystem.domain.usecase

import com.fridgesystem.data.model.TransactionType
import com.fridgesystem.data.model.UnitType
import org.junit.Assert.assertEquals
import org.junit.Test

class InventoryRulesTest {
    private val rules = InventoryRules()

    @Test(expected = IllegalArgumentException::class)
    fun `blank name is rejected`() {
        rules.validateFoodInput("", 1.0, UnitType.PIECE)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `non positive quantity is rejected`() {
        rules.validateFoodInput("牛奶", 0.0, UnitType.BOTTLE)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `out transaction cannot make inventory negative`() {
        rules.calculateNextQuantity(1.0, TransactionType.OUT, 2.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank compartment name is rejected`() {
        rules.validateCompartmentName("")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `move transaction is rejected by quantity calculator`() {
        rules.calculateNextQuantity(1.0, TransactionType.MOVE, 1.0)
    }

    @Test
    fun `in transaction increases inventory`() {
        assertEquals(3.5, rules.calculateNextQuantity(1.5, TransactionType.IN, 2.0), 0.0001)
    }
}
