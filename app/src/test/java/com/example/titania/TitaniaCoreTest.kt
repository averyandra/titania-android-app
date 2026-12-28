package com.example.titania

import com.example.titania.data.mock.MockTitaniaStore
import com.example.titania.data.model.*
import com.example.titania.ui.components.digitsOnly
import com.example.titania.ui.components.formatIdr
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class TitaniaCoreTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun normalizeBaseUrl_handlesTrailingSlashesAndMissingScheme() {
        assertEquals("https://api.titania.web.id", normalizeBaseUrl("https://api.titania.web.id/"))
        assertEquals("https://api.titania.web.id", normalizeBaseUrl("  api.titania.web.id///  "))
        assertEquals("http://10.0.2.2:8000", normalizeBaseUrl("http://10.0.2.2:8000/"))
        assertEquals(AppSettings.DEFAULT_SERVER.baseUrl, normalizeBaseUrl("   "))
    }

    @Test
    fun formatIdr_andDigitsOnly_work() {
        assertEquals("Rp 1.250.000", formatIdr(1_250_000.0))
        assertEquals("-Rp 50.000", formatIdr(-50_000.0))
        assertEquals("Rp ••••••", formatIdr(100_000.0, masked = true))
        assertEquals("125000", digitsOnly("Rp 125.000"))
    }

    @Test
    fun balanceRes_deserializesOpenApiSample() {
        val sample = """
            {
              "total": "1850000.00",
              "saving_total": "300000.00",
              "locked_total": "300000.00",
              "free_to_spend": "1550000.00",
              "pending_receivables": "28456.00",
              "pending_debts": "50000.00",
              "wallets": [
                {"id": 1, "name": "Cash", "balance": "850000.00", "locked_saving_balance": "100000.00", "available_balance": "750000.00"}
              ],
              "savings": [
                {"id": 1, "name": "Skincare", "balance": "300000.00", "target": "500000.00", "is_locked": true, "notes": null, "created_at": "2026-12-02T08:00:00Z", "allocations": [{"wallet_id": 1, "wallet_name": "Cash", "balance": "100000.00"}]}
              ]
            }
        """.trimIndent()
        val parsed = json.decodeFromString<BalanceRes>(sample)
        assertEquals("1550000.00", parsed.freeToSpend)
        assertEquals(1, parsed.wallets.size)
        assertEquals("750000.00", parsed.wallets.first().availableBalance)
        assertEquals(1, parsed.savings.first().allocations.size)
    }

    @Test
    fun mockStore_handlesTransferAndDebtSettlementDifference() {
        val store = MockTitaniaStore()
        val before = store.getBalance()
        val cashBefore = before.wallets.first { it.name == "Cash" }.balance.toDoubleSafe()
        val gopayBefore = before.wallets.first { it.name == "GoPay" }.balance.toDoubleSafe()

        // Transfer 100k + 2.5k admin fee from GoPay to Cash
        store.transfer(TransferCreate(fromWalletId = 2, toWalletId = 1, amount = "100000.00", adminFee = "2500.00"))
        val afterTf = store.getBalance()
        assertEquals(cashBefore + 100_000.0, afterTf.wallets.first { it.name == "Cash" }.balance.toDoubleSafe(), 0.01)
        assertEquals(gopayBefore - 102_500.0, afterTf.wallets.first { it.name == "GoPay" }.balance.toDoubleSafe(), 0.01)

        // Settle receivable (48k) with 50k paid -> +2k difference Income
        val settled = store.settleDebt(1, DebtSettle(targetWalletId = 1, paidAmount = "50000.00", notes = "Lebih 2rb"))
        assertEquals("Paid", settled.status)
        assertEquals("2000.00", settled.difference)
        assertTrue(store.getHistory(null, null, "Income").any { it.amount == "2000.00" })
    }
}
