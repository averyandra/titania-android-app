package com.example.titania.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// -----------------------------------------------------------------------------
// Multi-API Server Profile & App Settings
// -----------------------------------------------------------------------------

@Serializable
data class ServerProfile(
    val id: String,
    val name: String,
    val baseUrl: String,
    val isDefault: Boolean = false
)

enum class AppThemeMode(val label: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Terang"),
    DARK("Gelap")
}

data class AppSettings(
    val servers: List<ServerProfile> = listOf(DEFAULT_SERVER),
    val activeServerId: String = DEFAULT_SERVER.id,
    val mockMode: Boolean = false,
    val hideBalances: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
) {
    val activeServer: ServerProfile
        get() = servers.firstOrNull { it.id == activeServerId } ?: servers.firstOrNull() ?: DEFAULT_SERVER

    companion object {
        val DEFAULT_SERVER = ServerProfile(
            id = "prod-default",
            name = "Titania Production",
            baseUrl = "https://api.titania.web.id",
            isDefault = true
        )

        val PRESET_LOCAL_EMULATOR = ServerProfile(
            id = "local-emulator",
            name = "Local Emulator",
            baseUrl = "http://10.0.2.2:8000",
            isDefault = false
        )
    }
}

sealed class ApiHealthState {
    data object Unknown : ApiHealthState()
    data object Checking : ApiHealthState()
    data object Demo : ApiHealthState()
    data class Online(val version: String, val message: String, val latencyMs: Long) : ApiHealthState()
    data class Offline(val error: String) : ApiHealthState()
}

// -----------------------------------------------------------------------------
// Titania OpenAPI 3.1.0 Schemas
// -----------------------------------------------------------------------------

@Serializable
data class RootRes(
    val msg: String = "",
    val version: String = ""
)

@Serializable
data class WalletRes(
    val id: Int,
    val name: String,
    val balance: String = "0.00",
    @SerialName("locked_saving_balance") val lockedSavingBalance: String = "0.00",
    @SerialName("available_balance") val availableBalance: String = "0.00"
)

@Serializable
data class WalletCreate(
    val name: String,
    val balance: String = "0.00"
)

@Serializable
data class WalletUpdate(
    val name: String? = null,
    val balance: String? = null
)

@Serializable
data class SavingAllocationRes(
    @SerialName("wallet_id") val walletId: Int,
    @SerialName("wallet_name") val walletName: String,
    val balance: String = "0.00"
)

@Serializable
data class SavingRes(
    val id: Int,
    val name: String,
    val balance: String = "0.00",
    val target: String? = null,
    @SerialName("is_locked") val isLocked: Boolean = true,
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    val allocations: List<SavingAllocationRes> = emptyList()
)

@Serializable
data class SavingCreate(
    val name: String,
    val target: String? = null,
    @SerialName("is_locked") val isLocked: Boolean = true,
    val notes: String? = null
)

@Serializable
data class SavingUpdate(
    val name: String? = null,
    val target: String? = null,
    @SerialName("is_locked") val isLocked: Boolean? = null,
    val notes: String? = null
)

@Serializable
data class SavingAllocate(
    @SerialName("wallet_id") val walletId: Int,
    val amount: String,
    val direction: String = "deposit", // "deposit" | "withdraw"
    val notes: String? = null
)

@Serializable
data class BalanceRes(
    val total: String = "0.00",
    @SerialName("saving_total") val savingTotal: String = "0.00",
    @SerialName("locked_total") val lockedTotal: String = "0.00",
    @SerialName("free_to_spend") val freeToSpend: String = "0.00",
    @SerialName("pending_receivables") val pendingReceivables: String = "0.00",
    @SerialName("pending_debts") val pendingDebts: String = "0.00",
    val wallets: List<WalletRes> = emptyList(),
    val savings: List<SavingRes> = emptyList()
)

@Serializable
data class CategoryRes(
    val id: Int,
    val name: String,
    val type: String, // "Income" | "Expense" | "Refund"
    @SerialName("parent_id") val parentId: Int? = null
)

@Serializable
data class CategoryCreate(
    val name: String,
    val type: String,
    @SerialName("parent_id") val parentId: Int? = null
)

@Serializable
data class CategoryUpdate(
    val name: String? = null,
    val type: String? = null,
    @SerialName("parent_id") val parentId: Int? = null
)

@Serializable
data class TransactionRes(
    val id: Int,
    @SerialName("wallet_id") val walletId: Int,
    @SerialName("category_id") val categoryId: Int? = null,
    val type: String, // "Income" | "Expense" | "Refund" | "Transfer In" | "Transfer Out"
    val amount: String = "0.00",
    val name: String,
    val notes: String? = null,
    val rating: Int? = null,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class TransactionCreate(
    @SerialName("wallet_id") val walletId: Int,
    @SerialName("category_id") val categoryId: Int? = null,
    val type: String,
    val amount: String,
    val name: String,
    val notes: String? = null,
    val rating: Int? = null
)

@Serializable
data class TransactionUpdate(
    @SerialName("wallet_id") val walletId: Int? = null,
    @SerialName("category_id") val categoryId: Int? = null,
    val type: String? = null,
    val amount: String? = null,
    val name: String? = null,
    val notes: String? = null,
    val rating: Int? = null
)

@Serializable
data class TransferCreate(
    @SerialName("from_wallet_id") val fromWalletId: Int,
    @SerialName("to_wallet_id") val toWalletId: Int,
    val amount: String,
    @SerialName("admin_fee") val adminFee: String = "0.00",
    val notes: String? = null
)

@Serializable
data class ContactRes(
    val id: Int,
    val name: String,
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ContactCreate(
    val name: String,
    val notes: String? = null
)

@Serializable
data class ContactUpdate(
    val name: String? = null,
    val notes: String? = null
)

@Serializable
data class DebtRes(
    val id: Int,
    @SerialName("contact_id") val contactId: Int,
    @SerialName("category_id") val categoryId: Int? = null,
    val type: String, // "Debt" | "Receivable"
    @SerialName("item_name") val itemName: String,
    val amount: String = "0.00",
    @SerialName("source_wallet_id") val sourceWalletId: Int,
    @SerialName("paid_amount") val paidAmount: String? = null,
    @SerialName("target_wallet_id") val targetWalletId: Int? = null,
    val difference: String? = null,
    val status: String, // "Pending" | "Paid"
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("settled_at") val settledAt: String? = null
)

@Serializable
data class DebtCreate(
    @SerialName("contact_id") val contactId: Int,
    @SerialName("category_id") val categoryId: Int? = null,
    @SerialName("source_wallet_id") val sourceWalletId: Int,
    val type: String,
    @SerialName("item_name") val itemName: String,
    val amount: String,
    val notes: String? = null
)

@Serializable
data class DebtUpdate(
    @SerialName("contact_id") val contactId: Int? = null,
    @SerialName("category_id") val categoryId: Int? = null,
    @SerialName("item_name") val itemName: String? = null,
    val notes: String? = null
)

@Serializable
data class DebtSettle(
    @SerialName("target_wallet_id") val targetWalletId: Int,
    @SerialName("paid_amount") val paidAmount: String,
    val notes: String? = null
)

@Serializable
data class CategoryBreakdown(
    @SerialName("category_id") val categoryId: Int? = null,
    @SerialName("category_name") val categoryName: String,
    val total: String = "0.00",
    val count: Int = 0,
    val percentage: Double = 0.0
)

@Serializable
data class SummaryRes(
    val days: Int = 30,
    @SerialName("total_income") val totalIncome: String = "0.00",
    @SerialName("total_expense") val totalExpense: String = "0.00",
    @SerialName("total_refund") val totalRefund: String = "0.00",
    @SerialName("net_cashflow") val netCashflow: String = "0.00",
    @SerialName("expense_count") val expenseCount: Int = 0,
    @SerialName("income_count") val incomeCount: Int = 0,
    @SerialName("daily_avg_expense") val dailyAvgExpense: String = "0.00",
    @SerialName("daily_avg_income") val dailyAvgIncome: String = "0.00",
    @SerialName("median_expense") val medianExpense: String = "0.00",
    @SerialName("median_income") val medianIncome: String = "0.00",
    @SerialName("max_expense") val maxExpense: String = "0.00",
    @SerialName("min_expense") val minExpense: String = "0.00",
    @SerialName("pending_receivables") val pendingReceivables: String = "0.00",
    @SerialName("pending_debts") val pendingDebts: String = "0.00",
    @SerialName("by_category") val byCategory: List<CategoryBreakdown> = emptyList()
)

@Serializable
data class AiAuditReq(
    val mode: String = "daily", // "daily" | "deep"
    val question: String? = null
)

@Serializable
data class AiAuditRes(
    val id: Int,
    val mode: String,
    @SerialName("model_used") val modelUsed: String,
    val prompt: String? = null,
    val response: String,
    @SerialName("created_at") val createdAt: String = ""
)

fun String?.toDoubleSafe(): Double = this?.replace(",", "")?.toDoubleOrNull() ?: 0.0

fun normalizeBaseUrl(raw: String): String {
    val trimmed = raw.trim().trimEnd('/')
    if (trimmed.isEmpty()) return AppSettings.DEFAULT_SERVER.baseUrl
    return if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        trimmed
    } else {
        "https://$trimmed"
    }
}
