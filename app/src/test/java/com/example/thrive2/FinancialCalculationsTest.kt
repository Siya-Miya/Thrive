package com.example.thrive2

import org.junit.Assert.assertEquals
import org.junit.Test

class FinancialCalculationsTest {
    private fun tx(type: String = "Expense", cash: Boolean = false, transfer: Boolean = false, amount: Double = 50.0) =
        Transaction(1, "Test", amount, type, "Test", "Account", "Today", cash, transfer)

    @Test fun bankExpenseReducesBank() {
        val result = applyTransactionToBalances(1000.0, 200.0, tx())
        assertEquals(950.0, result.first, 0.001); assertEquals(200.0, result.second, 0.001)
    }
    @Test fun cashExpenseReducesCash() {
        val result = applyTransactionToBalances(1000.0, 200.0, tx(cash = true))
        assertEquals(1000.0, result.first, 0.001); assertEquals(150.0, result.second, 0.001)
    }
    @Test fun bankIncomeIncreasesBank() {
        val result = applyTransactionToBalances(1000.0, 200.0, tx(type = "Income"))
        assertEquals(1050.0, result.first, 0.001); assertEquals(200.0, result.second, 0.001)
    }
    @Test fun cashIncomeIncreasesCash() {
        val result = applyTransactionToBalances(1000.0, 200.0, tx(type = "Income", cash = true))
        assertEquals(1000.0, result.first, 0.001); assertEquals(250.0, result.second, 0.001)
    }
    @Test fun bankToCashTransferMovesFunds() {
        val result = applyTransactionToBalances(1000.0, 200.0, tx(transfer = true))
        assertEquals(950.0, result.first, 0.001); assertEquals(250.0, result.second, 0.001)
    }
    @Test fun cashToBankTransferMovesFunds() {
        val result = applyTransactionToBalances(1000.0, 200.0, tx(cash = true, transfer = true))
        assertEquals(1050.0, result.first, 0.001); assertEquals(150.0, result.second, 0.001)
    }
    @Test fun reversalRestoresBalancesForExpense() {
        val original = tx()
        val after = applyTransactionToBalances(1000.0, 200.0, original)
        val reversed = reverseTransactionFromBalances(after.first, after.second, original)
        assertEquals(1000.0, reversed.first, 0.001); assertEquals(200.0, reversed.second, 0.001)
    }
    @Test fun reversalRestoresBalancesForTransfer() {
        val original = tx(transfer = true)
        val after = applyTransactionToBalances(1000.0, 200.0, original)
        val reversed = reverseTransactionFromBalances(after.first, after.second, original)
        assertEquals(1000.0, reversed.first, 0.001); assertEquals(200.0, reversed.second, 0.001)
    }
    @Test fun replaceExpenseWithIncomeAppliesNetChange() {
        val old = tx()
        val new = tx(type = "Income", amount = 80.0)

        // Simulate the original expense already affecting the balance
        val currentBalances = applyTransactionToBalances(1000.0, 200.0, old)

        val result = replaceTransactionBalances(
            currentBalances.first,
            currentBalances.second,
            old,
            new
        )

        assertEquals(1080.0, result.first, 0.001)
        assertEquals(200.0, result.second, 0.001)
    }

    @Test fun deletingIncomeReversesBankBalance() {
        val original = tx(type = "Income", amount = 120.0)
        val after = applyTransactionToBalances(1000.0, 200.0, original)
        val restored = reverseTransactionFromBalances(after.first, after.second, original)
        assertEquals(1000.0, restored.first, 0.001)
        assertEquals(200.0, restored.second, 0.001)
    }

    @Test fun deletingCashExpenseRestoresCashBalance() {
        val original = tx(cash = true, amount = 35.0)
        val after = applyTransactionToBalances(1000.0, 200.0, original)
        val restored = reverseTransactionFromBalances(after.first, after.second, original)
        assertEquals(1000.0, restored.first, 0.001)
        assertEquals(200.0, restored.second, 0.001)
    }

    @Test fun deletingCashToBankTransferRestoresBothAccounts() {
        val original = tx(cash = true, transfer = true, amount = 75.0)
        val after = applyTransactionToBalances(1000.0, 200.0, original)
        val restored = reverseTransactionFromBalances(after.first, after.second, original)
        assertEquals(1000.0, restored.first, 0.001)
        assertEquals(200.0, restored.second, 0.001)
    }

    @Test fun editingBankExpenseIntoCashExpenseMovesTheBalanceEffect() {
        val original = tx(type = "Expense", cash = false, amount = 50.0)
        val updated = tx(type = "Expense", cash = true, amount = 80.0)

        val afterOriginal = applyTransactionToBalances(1000.0, 200.0, original)
        val afterEdit = replaceTransactionBalances(
            afterOriginal.first,
            afterOriginal.second,
            original,
            updated
        )

        assertEquals(1000.0, afterEdit.first, 0.001)
        assertEquals(120.0, afterEdit.second, 0.001)
    }

    @Test fun editingExpenseIntoIncomeAppliesTheCorrectNetChange() {
        val original = tx(type = "Expense", amount = 50.0)
        val updated = tx(type = "Income", amount = 80.0)

        val afterOriginal = applyTransactionToBalances(1000.0, 200.0, original)
        val afterEdit = replaceTransactionBalances(
            afterOriginal.first,
            afterOriginal.second,
            original,
            updated
        )

        assertEquals(1080.0, afterEdit.first, 0.001)
        assertEquals(200.0, afterEdit.second, 0.001)
    }

}
