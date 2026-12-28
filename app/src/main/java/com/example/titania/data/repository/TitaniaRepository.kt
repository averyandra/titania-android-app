package com.example.titania.data.repository

import com.example.titania.data.mock.MockTitaniaStore
import com.example.titania.data.model.*
import com.example.titania.data.remote.TitaniaApiClient
import kotlinx.coroutines.delay

class TitaniaRepository(
    private val api: TitaniaApiClient = TitaniaApiClient(),
    private val mock: MockTitaniaStore = MockTitaniaStore()
) {

    suspend fun checkHealth(baseUrl: String, mockMode: Boolean): ApiHealthState {
        if (mockMode) return ApiHealthState.Demo
        return runCatching {
            val (root, latency) = api.checkHealth(baseUrl)
            ApiHealthState.Online(
                version = root.version.ifBlank { "?" },
                message = root.msg.ifBlank { "OK" },
                latencyMs = latency
            )
        }.getOrElse { err ->
            ApiHealthState.Offline(err.message ?: "Tidak dapat terhubung")
        }
    }

    suspend fun getBalance(baseUrl: String, mockMode: Boolean): BalanceRes =
        if (mockMode) { delay(80); mock.getBalance() } else api.getBalance(baseUrl)

    suspend fun createWallet(baseUrl: String, mockMode: Boolean, req: WalletCreate): WalletRes =
        if (mockMode) mock.createWallet(req) else api.createWallet(baseUrl, req)

    suspend fun updateWallet(baseUrl: String, mockMode: Boolean, id: Int, req: WalletUpdate): WalletRes =
        if (mockMode) mock.updateWallet(id, req) else api.updateWallet(baseUrl, id, req)

    suspend fun deleteWallet(baseUrl: String, mockMode: Boolean, id: Int) {
        if (mockMode) mock.deleteWallet(id) else api.deleteWallet(baseUrl, id)
    }

    suspend fun createSaving(baseUrl: String, mockMode: Boolean, req: SavingCreate): SavingRes =
        if (mockMode) mock.createSaving(req) else api.createSaving(baseUrl, req)

    suspend fun updateSaving(baseUrl: String, mockMode: Boolean, id: Int, req: SavingUpdate): SavingRes =
        if (mockMode) mock.updateSaving(id, req) else api.updateSaving(baseUrl, id, req)

    suspend fun deleteSaving(baseUrl: String, mockMode: Boolean, id: Int) {
        if (mockMode) mock.deleteSaving(id) else api.deleteSaving(baseUrl, id)
    }

    suspend fun allocateSaving(baseUrl: String, mockMode: Boolean, id: Int, req: SavingAllocate): SavingRes =
        if (mockMode) mock.allocateSaving(id, req) else api.allocateSaving(baseUrl, id, req)

    suspend fun getCategories(baseUrl: String, mockMode: Boolean, type: String? = null): List<CategoryRes> =
        if (mockMode) mock.getCategories(type) else api.getCategories(baseUrl, type)

    suspend fun createCategory(baseUrl: String, mockMode: Boolean, req: CategoryCreate): CategoryRes =
        if (mockMode) mock.createCategory(req) else api.createCategory(baseUrl, req)

    suspend fun updateCategory(baseUrl: String, mockMode: Boolean, id: Int, req: CategoryUpdate): CategoryRes =
        if (mockMode) mock.updateCategory(id, req) else api.updateCategory(baseUrl, id, req)

    suspend fun deleteCategory(baseUrl: String, mockMode: Boolean, id: Int) {
        if (mockMode) mock.deleteCategory(id) else api.deleteCategory(baseUrl, id)
    }

    suspend fun getHistory(
        baseUrl: String,
        mockMode: Boolean,
        walletId: Int? = null,
        categoryId: Int? = null,
        type: String? = null,
        limit: Int = 100
    ): List<TransactionRes> =
        if (mockMode) mock.getHistory(walletId, categoryId, type)
        else api.getHistory(baseUrl, walletId, categoryId, type, limit = limit)

    suspend fun addTransaction(baseUrl: String, mockMode: Boolean, req: TransactionCreate): TransactionRes =
        if (mockMode) mock.addTransaction(req) else api.addTransaction(baseUrl, req)

    suspend fun updateTransaction(baseUrl: String, mockMode: Boolean, id: Int, req: TransactionUpdate): TransactionRes =
        if (mockMode) mock.updateTransaction(id, req) else api.updateTransaction(baseUrl, id, req)

    suspend fun deleteTransaction(baseUrl: String, mockMode: Boolean, id: Int) {
        if (mockMode) mock.deleteTransaction(id) else api.deleteTransaction(baseUrl, id)
    }

    suspend fun transfer(baseUrl: String, mockMode: Boolean, req: TransferCreate): List<TransactionRes> =
        if (mockMode) mock.transfer(req) else api.transfer(baseUrl, req)

    suspend fun getContacts(baseUrl: String, mockMode: Boolean): List<ContactRes> =
        if (mockMode) mock.getContacts() else api.getContacts(baseUrl)

    suspend fun createContact(baseUrl: String, mockMode: Boolean, req: ContactCreate): ContactRes =
        if (mockMode) mock.createContact(req) else api.createContact(baseUrl, req)

    suspend fun updateContact(baseUrl: String, mockMode: Boolean, id: Int, req: ContactUpdate): ContactRes =
        if (mockMode) mock.updateContact(id, req) else api.updateContact(baseUrl, id, req)

    suspend fun deleteContact(baseUrl: String, mockMode: Boolean, id: Int) {
        if (mockMode) mock.deleteContact(id) else api.deleteContact(baseUrl, id)
    }

    suspend fun getDebts(
        baseUrl: String,
        mockMode: Boolean,
        type: String? = null,
        status: String? = null,
        contactId: Int? = null,
        categoryId: Int? = null
    ): List<DebtRes> =
        if (mockMode) mock.getDebts(type, status, contactId, categoryId)
        else api.getDebts(baseUrl, type, status, contactId, categoryId)

    suspend fun createDebt(baseUrl: String, mockMode: Boolean, req: DebtCreate): DebtRes =
        if (mockMode) mock.createDebt(req) else api.createDebt(baseUrl, req)

    suspend fun updateDebt(baseUrl: String, mockMode: Boolean, id: Int, req: DebtUpdate): DebtRes =
        if (mockMode) mock.updateDebt(id, req) else api.updateDebt(baseUrl, id, req)

    suspend fun deleteDebt(baseUrl: String, mockMode: Boolean, id: Int) {
        if (mockMode) mock.deleteDebt(id) else api.deleteDebt(baseUrl, id)
    }

    suspend fun settleDebt(baseUrl: String, mockMode: Boolean, id: Int, req: DebtSettle): DebtRes =
        if (mockMode) mock.settleDebt(id, req) else api.settleDebt(baseUrl, id, req)

    suspend fun getSummary(baseUrl: String, mockMode: Boolean, days: Int = 30): SummaryRes =
        if (mockMode) mock.getSummary(days) else api.getSummary(baseUrl, days)

    suspend fun getAiLogs(baseUrl: String, mockMode: Boolean, limit: Int = 20): List<AiAuditRes> =
        if (mockMode) mock.getAiLogs() else api.getAiLogs(baseUrl, limit)

    suspend fun runAiAudit(baseUrl: String, mockMode: Boolean, req: AiAuditReq): AiAuditRes =
        if (mockMode) mock.runAiAudit(req) else api.runAiAudit(baseUrl, req)
}
