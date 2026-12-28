package com.example.titania.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.titania.data.local.SettingsStore
import com.example.titania.data.model.*
import com.example.titania.data.repository.TitaniaRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale

data class TitaniaUiState(
    val settings: AppSettings = AppSettings(),
    val health: ApiHealthState = ApiHealthState.Unknown,
    val isRefreshing: Boolean = false,
    val isAiLoading: Boolean = false,
    val summaryDays: Int = 30,
    val lastUpdatedLabel: String = "Memuat data...",
    val errorBanner: String? = null,
    val balance: BalanceRes = BalanceRes(),
    val categories: List<CategoryRes> = emptyList(),
    val contacts: List<ContactRes> = emptyList(),
    val debts: List<DebtRes> = emptyList(),
    val transactions: List<TransactionRes> = emptyList(),
    val summary: SummaryRes = SummaryRes(),
    val aiLogs: List<AiAuditRes> = emptyList(),
    // Filters
    val txSearch: String = "",
    val txFilterType: String = "",
    val txFilterWalletId: Int? = null,
    val txFilterCategoryId: Int? = null,
    val debtFilterType: String = "",
    val debtFilterStatus: String = "",
    val debtFilterContactId: Int? = null,
    val debtFilterCategoryId: Int? = null
) {
    val wallets: List<WalletRes> get() = balance.wallets
    val savings: List<SavingRes> get() = balance.savings
    val pendingDebtCount: Int get() = debts.count { it.status == "Pending" }

    fun walletName(id: Int?): String =
        wallets.firstOrNull { it.id == id }?.name ?: id?.let { "Wallet #$it" } ?: "—"

    fun contactName(id: Int?): String =
        contacts.firstOrNull { it.id == id }?.name ?: id?.let { "Kontak #$it" } ?: "—"

    fun categoryFullName(id: Int?): String {
        if (id == null) return "Tanpa Kategori"
        val c = categories.firstOrNull { it.id == id } ?: return "Kat #$id"
        if (c.parentId != null) {
            val p = categories.firstOrNull { it.id == c.parentId }
            if (p != null) return "${p.name} › ${c.name}"
        }
        return c.name
    }

    val filteredTransactions: List<TransactionRes>
        get() {
            val q = txSearch.trim().lowercase(Locale.getDefault())
            return transactions.filter { tx ->
                val matchQ = q.isEmpty() ||
                    tx.name.lowercase(Locale.getDefault()).contains(q) ||
                    (tx.notes?.lowercase(Locale.getDefault())?.contains(q) == true) ||
                    categoryFullName(tx.categoryId).lowercase(Locale.getDefault()).contains(q)
                val matchType = txFilterType.isEmpty() || tx.type == txFilterType
                val matchWallet = txFilterWalletId == null || tx.walletId == txFilterWalletId
                val matchCat = txFilterCategoryId == null || tx.categoryId == txFilterCategoryId
                matchQ && matchType && matchWallet && matchCat
            }
        }

    val filteredDebts: List<DebtRes>
        get() = debts.filter { d ->
            (debtFilterType.isEmpty() || d.type == debtFilterType) &&
                (debtFilterStatus.isEmpty() || d.status == debtFilterStatus) &&
                (debtFilterContactId == null || d.contactId == debtFilterContactId) &&
                (debtFilterCategoryId == null || d.categoryId == debtFilterCategoryId)
        }
}

sealed class UiEvent {
    data class Snackbar(val message: String, val isError: Boolean = false) : UiEvent()
}

class TitaniaViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application.applicationContext)
    private val repo = TitaniaRepository()

    private val _state = MutableStateFlow(TitaniaUiState())
    val state: StateFlow<TitaniaUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var lastLoadedServerKey: String? = null

    init {
        viewModelScope.launch {
            settingsStore.settingsFlow.collect { settings ->
                _state.update { it.copy(settings = settings) }
                val key = "${settings.activeServer.baseUrl}|mock=${settings.mockMode}"
                if (key != lastLoadedServerKey) {
                    lastLoadedServerKey = key
                    syncAll()
                }
            }
        }
    }

    private val baseUrl: String get() = _state.value.settings.activeServer.baseUrl
    private val mockMode: Boolean get() = _state.value.settings.mockMode

    private suspend fun toast(msg: String, isError: Boolean = false) {
        _events.emit(UiEvent.Snackbar(msg, isError))
    }

    private fun fmtAmount(v: Double): String = String.format(Locale.US, "%.2f", v)

    // -------------------------------------------------------------------------
    // Server & Settings (Multi-API)
    // -------------------------------------------------------------------------

    fun checkHealth() {
        viewModelScope.launch {
            _state.update { it.copy(health = ApiHealthState.Checking) }
            val result = repo.checkHealth(baseUrl, mockMode)
            _state.update { it.copy(health = result) }
        }
    }

    fun selectServer(server: ServerProfile) {
        viewModelScope.launch {
            settingsStore.selectServer(server.id)
            toast("Beralih ke ${server.name}")
        }
    }

    fun saveServer(id: String?, name: String, url: String, setActive: Boolean) {
        viewModelScope.launch {
            val saved = settingsStore.addOrUpdateServer(id, name, url, setActive)
            toast(if (id == null) "Server \"${saved.name}\" ditambahkan" else "Server diperbarui")
            if (!setActive && saved.id == _state.value.settings.activeServerId) {
                lastLoadedServerKey = null
            }
        }
    }

    fun deleteServer(serverId: String) {
        viewModelScope.launch {
            if (_state.value.settings.servers.size <= 1) {
                toast("Minimal harus ada 1 server tersimpan", isError = true)
                return@launch
            }
            settingsStore.deleteServer(serverId)
            toast("Server dihapus")
        }
    }

    fun setMockMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setMockMode(enabled)
            toast(if (enabled) "Mode Demo diaktifkan" else "Terhubung ke Live API")
        }
    }

    fun toggleHideBalances() {
        viewModelScope.launch { settingsStore.toggleHideBalances() }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    // -------------------------------------------------------------------------
    // Sync Data
    // -------------------------------------------------------------------------

    fun syncAll() {
        val url = baseUrl
        val demo = mockMode
        val days = _state.value.summaryDays

        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, errorBanner = null, health = ApiHealthState.Checking) }
            val healthJob = async { repo.checkHealth(url, demo) }
            runCatching {
                val balJob = async { repo.getBalance(url, demo) }
                val catJob = async { repo.getCategories(url, demo) }
                val ctJob = async { repo.getContacts(url, demo) }
                val debtJob = async { repo.getDebts(url, demo) }
                val histJob = async { repo.getHistory(url, demo, limit = 100) }
                val sumJob = async { repo.getSummary(url, demo, days) }
                val aiJob = async { runCatching { repo.getAiLogs(url, demo) }.getOrDefault(emptyList()) }

                val timeStr = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                _state.update {
                    it.copy(
                        balance = balJob.await(),
                        categories = catJob.await(),
                        contacts = ctJob.await(),
                        debts = debtJob.await(),
                        transactions = histJob.await(),
                        summary = sumJob.await(),
                        aiLogs = aiJob.await(),
                        health = healthJob.await(),
                        isRefreshing = false,
                        lastUpdatedLabel = "Diperbarui $timeStr"
                    )
                }
            }.onFailure { err ->
                val health = healthJob.await()
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        health = if (health is ApiHealthState.Offline) health else ApiHealthState.Offline(err.message ?: "Error"),
                        errorBanner = err.message ?: "Gagal terhubung ke server API",
                        lastUpdatedLabel = "Gagal memuat data"
                    )
                }
            }
        }
    }

    fun setSummaryDays(days: Int) {
        _state.update { it.copy(summaryDays = days) }
        viewModelScope.launch {
            runCatching { repo.getSummary(baseUrl, mockMode, days) }
                .onSuccess { sum -> _state.update { it.copy(summary = sum) } }
                .onFailure { toast("Gagal memuat ringkasan: ${it.message}", isError = true) }
        }
    }

    // Filters
    fun updateTxFilters(search: String? = null, type: String? = null, walletId: Int? = _state.value.txFilterWalletId, categoryId: Int? = _state.value.txFilterCategoryId) {
        _state.update {
            it.copy(
                txSearch = search ?: it.txSearch,
                txFilterType = type ?: it.txFilterType,
                txFilterWalletId = walletId,
                txFilterCategoryId = categoryId
            )
        }
    }

    fun clearTxFilters() {
        _state.update { it.copy(txSearch = "", txFilterType = "", txFilterWalletId = null, txFilterCategoryId = null) }
    }

    fun updateDebtFilters(type: String? = null, status: String? = null, contactId: Int? = _state.value.debtFilterContactId, categoryId: Int? = _state.value.debtFilterCategoryId) {
        _state.update {
            it.copy(
                debtFilterType = type ?: it.debtFilterType,
                debtFilterStatus = status ?: it.debtFilterStatus,
                debtFilterContactId = contactId,
                debtFilterCategoryId = categoryId
            )
        }
    }

    // -------------------------------------------------------------------------
    // CRUD Operations
    // -------------------------------------------------------------------------

    fun saveTransaction(
        editId: Int?,
        walletId: Int,
        categoryId: Int?,
        type: String,
        amount: Double,
        name: String,
        notes: String?,
        rating: Int?
    ) {
        viewModelScope.launch {
            runCatching {
                if (editId == null) {
                    repo.addTransaction(
                        baseUrl, mockMode,
                        TransactionCreate(walletId, categoryId, type, fmtAmount(amount), name, notes, rating)
                    )
                } else {
                    repo.updateTransaction(
                        baseUrl, mockMode, editId,
                        TransactionUpdate(walletId, categoryId, type, fmtAmount(amount), name, notes, rating)
                    )
                }
            }.onSuccess {
                toast(if (editId == null) "Transaksi dicatat" else "Transaksi diperbarui")
                syncAll()
            }.onFailure {
                toast("Gagal menyimpan transaksi: ${it.message}", isError = true)
            }
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            runCatching { repo.deleteTransaction(baseUrl, mockMode, id) }
                .onSuccess { toast("Transaksi dihapus"); syncAll() }
                .onFailure { toast("Gagal menghapus: ${it.message}", isError = true) }
        }
    }

    fun transfer(fromWalletId: Int, toWalletId: Int, amount: Double, adminFee: Double, notes: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                repo.transfer(
                    baseUrl, mockMode,
                    TransferCreate(fromWalletId, toWalletId, fmtAmount(amount), fmtAmount(adminFee), notes)
                )
            }.onSuccess {
                toast("Transfer berhasil")
                onDone()
                syncAll()
            }.onFailure {
                toast("Transfer gagal: ${it.message}", isError = true)
            }
        }
    }

    fun saveWallet(id: Int?, name: String, balance: Double) {
        viewModelScope.launch {
            runCatching {
                if (id == null) repo.createWallet(baseUrl, mockMode, WalletCreate(name, fmtAmount(balance)))
                else repo.updateWallet(baseUrl, mockMode, id, WalletUpdate(name, fmtAmount(balance)))
            }.onSuccess {
                toast(if (id == null) "Wallet \"$name\" ditambahkan" else "Wallet diperbarui")
                syncAll()
            }.onFailure {
                toast("Gagal simpan wallet: ${it.message}", isError = true)
            }
        }
    }

    fun deleteWallet(id: Int) {
        viewModelScope.launch {
            runCatching { repo.deleteWallet(baseUrl, mockMode, id) }
                .onSuccess { toast("Wallet dihapus"); syncAll() }
                .onFailure { toast("Gagal hapus wallet: ${it.message}", isError = true) }
        }
    }

    fun saveSaving(id: Int?, name: String, target: Double?, isLocked: Boolean, notes: String?) {
        viewModelScope.launch {
            runCatching {
                if (id == null) repo.createSaving(baseUrl, mockMode, SavingCreate(name, target?.let { fmtAmount(it) }, isLocked, notes))
                else repo.updateSaving(baseUrl, mockMode, id, SavingUpdate(name, target?.let { fmtAmount(it) }, isLocked, notes))
            }.onSuccess {
                toast(if (id == null) "Pos tabungan dibuat" else "Pos tabungan diperbarui")
                syncAll()
            }.onFailure {
                toast("Gagal simpan tabungan: ${it.message}", isError = true)
            }
        }
    }

    fun deleteSaving(id: Int) {
        viewModelScope.launch {
            runCatching { repo.deleteSaving(baseUrl, mockMode, id) }
                .onSuccess { toast("Pos tabungan dihapus"); syncAll() }
                .onFailure { toast("Gagal hapus tabungan: ${it.message}", isError = true) }
        }
    }

    fun allocateSaving(savingId: Int, walletId: Int, amount: Double, direction: String, notes: String?) {
        viewModelScope.launch {
            runCatching {
                repo.allocateSaving(baseUrl, mockMode, savingId, SavingAllocate(walletId, fmtAmount(amount), direction, notes))
            }.onSuccess {
                toast(if (direction == "deposit") "Dana berhasil disetor" else "Dana berhasil ditarik")
                syncAll()
            }.onFailure {
                toast("Alokasi gagal: ${it.message}", isError = true)
            }
        }
    }

    fun saveContact(id: Int?, name: String, notes: String?) {
        viewModelScope.launch {
            runCatching {
                if (id == null) repo.createContact(baseUrl, mockMode, ContactCreate(name, notes))
                else repo.updateContact(baseUrl, mockMode, id, ContactUpdate(name, notes))
            }.onSuccess {
                toast(if (id == null) "Kontak \"$name\" ditambahkan" else "Kontak diperbarui")
                syncAll()
            }.onFailure {
                toast("Gagal simpan kontak: ${it.message}", isError = true)
            }
        }
    }

    fun deleteContact(id: Int) {
        viewModelScope.launch {
            runCatching { repo.deleteContact(baseUrl, mockMode, id) }
                .onSuccess { toast("Kontak dihapus"); syncAll() }
                .onFailure { toast("Gagal hapus kontak: ${it.message}", isError = true) }
        }
    }

    fun createDebt(contactId: Int, categoryId: Int?, sourceWalletId: Int, type: String, itemName: String, amount: Double, notes: String?) {
        viewModelScope.launch {
            runCatching {
                repo.createDebt(baseUrl, mockMode, DebtCreate(contactId, categoryId, sourceWalletId, type, itemName, fmtAmount(amount), notes))
            }.onSuccess {
                toast(if (type == "Receivable") "Piutang dicatat" else "Hutang dicatat")
                syncAll()
            }.onFailure {
                toast("Gagal mencatat: ${it.message}", isError = true)
            }
        }
    }

    fun updateDebt(id: Int, contactId: Int, categoryId: Int?, itemName: String, notes: String?) {
        viewModelScope.launch {
            runCatching {
                repo.updateDebt(baseUrl, mockMode, id, DebtUpdate(contactId, categoryId, itemName, notes))
            }.onSuccess {
                toast("Catatan diperbarui")
                syncAll()
            }.onFailure {
                toast("Gagal memperbarui: ${it.message}", isError = true)
            }
        }
    }

    fun deleteDebt(id: Int) {
        viewModelScope.launch {
            runCatching { repo.deleteDebt(baseUrl, mockMode, id) }
                .onSuccess { toast("Catatan dihapus"); syncAll() }
                .onFailure { toast("Gagal menghapus: ${it.message}", isError = true) }
        }
    }

    fun settleDebt(debtId: Int, targetWalletId: Int, paidAmount: Double, notes: String?) {
        viewModelScope.launch {
            runCatching {
                repo.settleDebt(baseUrl, mockMode, debtId, DebtSettle(targetWalletId, fmtAmount(paidAmount), notes))
            }.onSuccess {
                toast("Pelunasan berhasil dicatat")
                syncAll()
            }.onFailure {
                toast("Pelunasan gagal: ${it.message}", isError = true)
            }
        }
    }

    fun saveCategory(id: Int?, name: String, type: String, parentId: Int?) {
        viewModelScope.launch {
            runCatching {
                if (id == null) repo.createCategory(baseUrl, mockMode, CategoryCreate(name, type, parentId))
                else repo.updateCategory(baseUrl, mockMode, id, CategoryUpdate(name, type, parentId))
            }.onSuccess {
                toast(if (id == null) "Kategori ditambahkan" else "Kategori diperbarui")
                syncAll()
            }.onFailure {
                toast("Gagal simpan kategori: ${it.message}", isError = true)
            }
        }
    }

    fun deleteCategory(id: Int) {
        viewModelScope.launch {
            runCatching { repo.deleteCategory(baseUrl, mockMode, id) }
                .onSuccess { toast("Kategori dihapus"); syncAll() }
                .onFailure { toast("Gagal hapus kategori: ${it.message}", isError = true) }
        }
    }

    fun refreshAiLogs() {
        viewModelScope.launch {
            runCatching { repo.getAiLogs(baseUrl, mockMode) }
                .onSuccess { logs -> _state.update { it.copy(aiLogs = logs) } }
                .onFailure { toast("Gagal memuat log AI: ${it.message}", isError = true) }
        }
    }

    fun runAiAudit(mode: String, question: String?, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isAiLoading = true) }
            runCatching {
                repo.runAiAudit(baseUrl, mockMode, AiAuditReq(mode, question?.trim()?.ifBlank { null }))
            }.onSuccess { result ->
                _state.update { it.copy(isAiLoading = false, aiLogs = listOf(result) + it.aiLogs.filterNot { l -> l.id == result.id }) }
                toast("Audit AI selesai")
                onDone()
            }.onFailure {
                _state.update { it.copy(isAiLoading = false) }
                toast("Audit AI gagal: ${it.message}", isError = true)
            }
        }
    }

    fun buildTransactionsCsv(): String {
        val s = _state.value
        val sb = StringBuilder()
        sb.appendLine("ID,Tanggal,Nama,Tipe,Kategori,Wallet,Nominal,Rating,Catatan")
        s.filteredTransactions.forEach { tx ->
            fun q(v: String?) = "\"${(v ?: "").replace("\"", "\"\"")}\""
            sb.appendLine(
                listOf(
                    tx.id.toString(),
                    q(tx.createdAt),
                    q(tx.name),
                    q(tx.type),
                    q(s.categoryFullName(tx.categoryId)),
                    q(s.walletName(tx.walletId)),
                    tx.amount,
                    tx.rating?.toString() ?: "",
                    q(tx.notes)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }
}
