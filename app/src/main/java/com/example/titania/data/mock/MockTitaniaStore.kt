package com.example.titania.data.mock

import com.example.titania.data.model.*
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

class MockTitaniaStore {

    private var nextId = 200

    private val wallets = mutableListOf(
        WalletRes(1, "Cash", "850000.00", "100000.00", "750000.00"),
        WalletRes(2, "GoPay", "1250000.00", "350000.00", "900000.00"),
        WalletRes(3, "BCA", "3200000.00", "1500000.00", "1700000.00")
    )

    private val savings = mutableListOf(
        SavingRes(
            id = 1,
            name = "Dana Darurat",
            balance = "1500000.00",
            target = "5000000.00",
            isLocked = true,
            notes = "Target 6 bulan pengeluaran",
            createdAt = daysAgoIso(40),
            allocations = listOf(SavingAllocationRes(3, "BCA", "1500000.00"))
        ),
        SavingRes(
            id = 2,
            name = "Skincare & Kebutuhan",
            balance = "450000.00",
            target = "600000.00",
            isLocked = true,
            notes = "Restock bulanan",
            createdAt = daysAgoIso(18),
            allocations = listOf(
                SavingAllocationRes(2, "GoPay", "350000.00"),
                SavingAllocationRes(1, "Cash", "100000.00")
            )
        )
    )

    private val categories = mutableListOf(
        CategoryRes(1, "Makan & Minum", "Expense", null),
        CategoryRes(2, "Makan Siang", "Expense", 1),
        CategoryRes(3, "Kopi & Jajan", "Expense", 1),
        CategoryRes(4, "Transportasi", "Expense", null),
        CategoryRes(5, "Gaji", "Income", null),
        CategoryRes(6, "Freelance", "Income", null),
        CategoryRes(7, "Refund Pesanan", "Refund", null),
        CategoryRes(8, "Titipan Belanja", "Expense", null)
    )

    private val contacts = mutableListOf(
        ContactRes(1, "Budi", "Teman kantor", daysAgoIso(20)),
        ContactRes(2, "Siti", "Tetangga kos", daysAgoIso(14))
    )

    private val debts = mutableListOf(
        DebtRes(
            id = 1, contactId = 1, categoryId = 8, type = "Receivable",
            itemName = "Titip Kopi & Roti", amount = "48000.00", sourceWalletId = 2,
            status = "Pending", notes = "Ditalangi via GoPay", createdAt = daysAgoIso(2)
        ),
        DebtRes(
            id = 2, contactId = 2, categoryId = 8, type = "Debt",
            itemName = "Patungan Galon & Gas", amount = "50000.00", sourceWalletId = 1,
            status = "Pending", notes = "Jatuh tempo akhir bulan", createdAt = daysAgoIso(4)
        )
    )

    private val transactions = mutableListOf(
        TransactionRes(106, 2, 3, "Expense", "32000.00", "Kopi Susu Gula Aren", "Sore hari", 5, daysAgoIso(0)),
        TransactionRes(105, 1, 2, "Expense", "28000.00", "Nasi Padang", "Makan siang kantor", 4, daysAgoIso(1)),
        TransactionRes(104, 2, 7, "Refund", "25000.00", "Refund Driver Cancel", "Pesanan dibatalkan", 4, daysAgoIso(2)),
        TransactionRes(103, 2, 4, "Expense", "45000.00", "GoRide PP", "Hujan deras", 3, daysAgoIso(3)),
        TransactionRes(102, 3, 6, "Income", "750000.00", "Proyek UI Landing", "DP 50%", 5, daysAgoIso(5)),
        TransactionRes(101, 3, 5, "Income", "4500000.00", "Gaji Bulanan", "Transfer bank", 5, daysAgoIso(10))
    )

    private val aiLogs = mutableListOf(
        AiAuditRes(
            id = 1,
            mode = "daily",
            modelUsed = "demo-local-analyst",
            prompt = "Ringkasan harian (Mode Demo)",
            response = "Total saldo fisik Rp 5.300.000 dengan Rp 1.950.000 terkunci di 2 pos tabungan, sehingga dana bebas pakai sebesar Rp 3.350.000.\n\n• Rasio tabungan terkunci: ~37% (sangat sehat!).\n• Ada 1 piutang pending Rp 48.000 (Budi) dan 1 hutang pending Rp 50.000 (Siti).\n• Pengeluaran terbesar minggu ini berasal dari Makan & Minum dan Transportasi.",
            createdAt = daysAgoIso(0)
        )
    )

    private fun fmt(v: Double): String = String.format(Locale.US, "%.2f", v)
    private fun nowIso(): String = Instant.now().toString()
    private fun daysAgoIso(days: Long): String = Instant.now().minus(days, ChronoUnit.DAYS).toString()

    private fun recompute(): BalanceRes {
        val lockedByWallet = mutableMapOf<Int, Double>()
        var savingTotal = 0.0
        var lockedTotal = 0.0

        val updatedSavings = savings.map { s ->
            val sum = s.allocations.sumOf { it.balance.toDoubleSafe() }
            savingTotal += sum
            if (s.isLocked) {
                lockedTotal += sum
                s.allocations.forEach { a ->
                    lockedByWallet[a.walletId] = (lockedByWallet[a.walletId] ?: 0.0) + a.balance.toDoubleSafe()
                }
            }
            s.copy(balance = fmt(sum))
        }
        savings.clear()
        savings.addAll(updatedSavings)

        var total = 0.0
        val updatedWallets = wallets.map { w ->
            val bal = w.balance.toDoubleSafe()
            val locked = lockedByWallet[w.id] ?: 0.0
            total += bal
            w.copy(lockedSavingBalance = fmt(locked), availableBalance = fmt(bal - locked))
        }
        wallets.clear()
        wallets.addAll(updatedWallets)

        val pendingRec = debts.filter { it.status == "Pending" && it.type == "Receivable" }.sumOf { it.amount.toDoubleSafe() }
        val pendingDebt = debts.filter { it.status == "Pending" && it.type == "Debt" }.sumOf { it.amount.toDoubleSafe() }

        return BalanceRes(
            total = fmt(total),
            savingTotal = fmt(savingTotal),
            lockedTotal = fmt(lockedTotal),
            freeToSpend = fmt(total - lockedTotal),
            pendingReceivables = fmt(pendingRec),
            pendingDebts = fmt(pendingDebt),
            wallets = wallets.toList(),
            savings = savings.toList()
        )
    }

    fun getBalance(): BalanceRes = recompute()

    fun createWallet(req: WalletCreate): WalletRes {
        val w = WalletRes(nextId++, req.name, fmt(req.balance.toDoubleSafe()), "0.00", fmt(req.balance.toDoubleSafe()))
        wallets.add(w)
        recompute()
        return wallets.first { it.id == w.id }
    }

    fun updateWallet(id: Int, req: WalletUpdate): WalletRes {
        val idx = wallets.indexOfFirst { it.id == id }
        require(idx >= 0) { "Wallet tidak ditemukan" }
        val old = wallets[idx]
        wallets[idx] = old.copy(
            name = req.name ?: old.name,
            balance = req.balance?.let { fmt(it.toDoubleSafe()) } ?: old.balance
        )
        recompute()
        return wallets[idx]
    }

    fun deleteWallet(id: Int) {
        wallets.removeAll { it.id == id }
        recompute()
    }

    fun createSaving(req: SavingCreate): SavingRes {
        val s = SavingRes(nextId++, req.name, "0.00", req.target?.let { fmt(it.toDoubleSafe()) }, req.isLocked, req.notes, nowIso(), emptyList())
        savings.add(s)
        recompute()
        return s
    }

    fun updateSaving(id: Int, req: SavingUpdate): SavingRes {
        val idx = savings.indexOfFirst { it.id == id }
        require(idx >= 0) { "Tabungan tidak ditemukan" }
        val old = savings[idx]
        savings[idx] = old.copy(
            name = req.name ?: old.name,
            target = if (req.target != null) fmt(req.target.toDoubleSafe()) else old.target,
            isLocked = req.isLocked ?: old.isLocked,
            notes = req.notes ?: old.notes
        )
        recompute()
        return savings[idx]
    }

    fun deleteSaving(id: Int) {
        savings.removeAll { it.id == id }
        recompute()
    }

    fun allocateSaving(id: Int, req: SavingAllocate): SavingRes {
        val sIdx = savings.indexOfFirst { it.id == id }
        require(sIdx >= 0) { "Tabungan tidak ditemukan" }
        val wallet = wallets.firstOrNull { it.id == req.walletId } ?: error("Wallet tidak ditemukan")
        val amount = req.amount.toDoubleSafe()
        require(amount > 0) { "Nominal harus lebih dari 0" }

        val s = savings[sIdx]
        val allocs = s.allocations.toMutableList()
        val aIdx = allocs.indexOfFirst { it.walletId == req.walletId }
        val currentAlloc = if (aIdx >= 0) allocs[aIdx].balance.toDoubleSafe() else 0.0

        val newAlloc = if (req.direction == "withdraw") {
            require(currentAlloc >= amount) { "Dana tabungan di ${wallet.name} tidak cukup" }
            currentAlloc - amount
        } else {
            require(wallet.availableBalance.toDoubleSafe() >= amount) { "Saldo bebas di ${wallet.name} tidak cukup" }
            currentAlloc + amount
        }

        if (aIdx >= 0) {
            if (newAlloc <= 0.0) allocs.removeAt(aIdx)
            else allocs[aIdx] = allocs[aIdx].copy(balance = fmt(newAlloc), walletName = wallet.name)
        } else if (newAlloc > 0.0) {
            allocs.add(SavingAllocationRes(wallet.id, wallet.name, fmt(newAlloc)))
        }
        savings[sIdx] = s.copy(allocations = allocs)
        recompute()
        return savings[sIdx]
    }

    fun getCategories(type: String? = null): List<CategoryRes> =
        if (type.isNullOrBlank()) categories.toList() else categories.filter { it.type == type }

    fun createCategory(req: CategoryCreate): CategoryRes {
        val c = CategoryRes(nextId++, req.name, req.type, req.parentId)
        categories.add(c)
        return c
    }

    fun updateCategory(id: Int, req: CategoryUpdate): CategoryRes {
        val idx = categories.indexOfFirst { it.id == id }
        require(idx >= 0) { "Kategori tidak ditemukan" }
        val old = categories[idx]
        categories[idx] = old.copy(
            name = req.name ?: old.name,
            type = req.type ?: old.type,
            parentId = req.parentId
        )
        return categories[idx]
    }

    fun deleteCategory(id: Int) {
        categories.removeAll { it.id == id }
    }

    fun getHistory(walletId: Int?, categoryId: Int?, type: String?): List<TransactionRes> =
        transactions.filter { tx ->
            (walletId == null || tx.walletId == walletId) &&
                (categoryId == null || tx.categoryId == categoryId) &&
                (type.isNullOrBlank() || tx.type == type)
        }

    fun addTransaction(req: TransactionCreate): TransactionRes {
        val wIdx = wallets.indexOfFirst { it.id == req.walletId }
        require(wIdx >= 0) { "Wallet tidak ditemukan" }
        val amount = req.amount.toDoubleSafe()
        val delta = if (req.type == "Income" || req.type == "Refund" || req.type == "Transfer In") amount else -amount
        wallets[wIdx] = wallets[wIdx].copy(balance = fmt((wallets[wIdx].balance.toDoubleSafe() + delta).coerceAtLeast(0.0)))
        val tx = TransactionRes(nextId++, req.walletId, req.categoryId, req.type, fmt(amount), req.name, req.notes, req.rating, nowIso())
        transactions.add(0, tx)
        recompute()
        return tx
    }

    fun updateTransaction(id: Int, req: TransactionUpdate): TransactionRes {
        val idx = transactions.indexOfFirst { it.id == id }
        require(idx >= 0) { "Transaksi tidak ditemukan" }
        val old = transactions[idx]
        // Rollback old balance effect
        val oldWIdx = wallets.indexOfFirst { it.id == old.walletId }
        if (oldWIdx >= 0) {
            val oldDelta = if (old.type == "Income" || old.type == "Refund" || old.type == "Transfer In") old.amount.toDoubleSafe() else -old.amount.toDoubleSafe()
            wallets[oldWIdx] = wallets[oldWIdx].copy(balance = fmt(wallets[oldWIdx].balance.toDoubleSafe() - oldDelta))
        }
        val updated = old.copy(
            walletId = req.walletId ?: old.walletId,
            categoryId = req.categoryId,
            type = req.type ?: old.type,
            amount = req.amount?.let { fmt(it.toDoubleSafe()) } ?: old.amount,
            name = req.name ?: old.name,
            notes = req.notes,
            rating = req.rating
        )
        transactions[idx] = updated
        val newWIdx = wallets.indexOfFirst { it.id == updated.walletId }
        if (newWIdx >= 0) {
            val newDelta = if (updated.type == "Income" || updated.type == "Refund" || updated.type == "Transfer In") updated.amount.toDoubleSafe() else -updated.amount.toDoubleSafe()
            wallets[newWIdx] = wallets[newWIdx].copy(balance = fmt((wallets[newWIdx].balance.toDoubleSafe() + newDelta).coerceAtLeast(0.0)))
        }
        recompute()
        return updated
    }

    fun deleteTransaction(id: Int) {
        val tx = transactions.firstOrNull { it.id == id } ?: return
        val wIdx = wallets.indexOfFirst { it.id == tx.walletId }
        if (wIdx >= 0) {
            val delta = if (tx.type == "Income" || tx.type == "Refund" || tx.type == "Transfer In") tx.amount.toDoubleSafe() else -tx.amount.toDoubleSafe()
            wallets[wIdx] = wallets[wIdx].copy(balance = fmt((wallets[wIdx].balance.toDoubleSafe() - delta).coerceAtLeast(0.0)))
        }
        transactions.removeAll { it.id == id }
        recompute()
    }

    fun transfer(req: TransferCreate): List<TransactionRes> {
        require(req.fromWalletId != req.toWalletId) { "Wallet asal dan tujuan harus berbeda" }
        val fromIdx = wallets.indexOfFirst { it.id == req.fromWalletId }
        val toIdx = wallets.indexOfFirst { it.id == req.toWalletId }
        require(fromIdx >= 0 && toIdx >= 0) { "Wallet tidak ditemukan" }
        val amount = req.amount.toDoubleSafe()
        val fee = req.adminFee.toDoubleSafe()
        require(amount > 0) { "Nominal harus lebih dari 0" }
        val totalDeduct = amount + fee
        require(wallets[fromIdx].balance.toDoubleSafe() >= totalDeduct) { "Saldo ${wallets[fromIdx].name} tidak cukup" }

        val fromName = wallets[fromIdx].name
        val toName = wallets[toIdx].name
        wallets[fromIdx] = wallets[fromIdx].copy(balance = fmt(wallets[fromIdx].balance.toDoubleSafe() - totalDeduct))
        wallets[toIdx] = wallets[toIdx].copy(balance = fmt(wallets[toIdx].balance.toDoubleSafe() + amount))

        val now = nowIso()
        val outTx = TransactionRes(nextId++, req.fromWalletId, null, "Transfer Out", fmt(amount), "Transfer ke $toName", req.notes, null, now)
        val inTx = TransactionRes(nextId++, req.toWalletId, null, "Transfer In", fmt(amount), "Transfer dari $fromName", req.notes, null, now)
        transactions.add(0, inTx)
        transactions.add(0, outTx)
        if (fee > 0) {
            transactions.add(0, TransactionRes(nextId++, req.fromWalletId, null, "Expense", fmt(fee), "Biaya Admin Transfer", "Ke $toName", null, now))
        }
        recompute()
        return listOf(outTx, inTx)
    }

    fun getContacts(): List<ContactRes> = contacts.toList()

    fun createContact(req: ContactCreate): ContactRes {
        val c = ContactRes(nextId++, req.name, req.notes, nowIso())
        contacts.add(c)
        return c
    }

    fun updateContact(id: Int, req: ContactUpdate): ContactRes {
        val idx = contacts.indexOfFirst { it.id == id }
        require(idx >= 0) { "Kontak tidak ditemukan" }
        val old = contacts[idx]
        contacts[idx] = old.copy(name = req.name ?: old.name, notes = req.notes)
        return contacts[idx]
    }

    fun deleteContact(id: Int) {
        require(debts.none { it.contactId == id }) { "Kontak masih digunakan di hutang/piutang" }
        contacts.removeAll { it.id == id }
    }

    fun getDebts(type: String?, status: String?, contactId: Int?, categoryId: Int?): List<DebtRes> =
        debts.filter { d ->
            (type.isNullOrBlank() || d.type == type) &&
                (status.isNullOrBlank() || d.status == status) &&
                (contactId == null || d.contactId == contactId) &&
                (categoryId == null || d.categoryId == categoryId)
        }

    fun createDebt(req: DebtCreate): DebtRes {
        val wIdx = wallets.indexOfFirst { it.id == req.sourceWalletId }
        require(wIdx >= 0) { "Wallet tidak ditemukan" }
        val amount = req.amount.toDoubleSafe()
        require(amount > 0) { "Nominal harus lebih dari 0" }
        if (req.type == "Receivable") {
            require(wallets[wIdx].balance.toDoubleSafe() >= amount) { "Saldo ${wallets[wIdx].name} tidak cukup" }
            wallets[wIdx] = wallets[wIdx].copy(balance = fmt(wallets[wIdx].balance.toDoubleSafe() - amount))
        } else {
            wallets[wIdx] = wallets[wIdx].copy(balance = fmt(wallets[wIdx].balance.toDoubleSafe() + amount))
        }
        val d = DebtRes(
            id = nextId++,
            contactId = req.contactId,
            categoryId = req.categoryId,
            type = req.type,
            itemName = req.itemName,
            amount = fmt(amount),
            sourceWalletId = req.sourceWalletId,
            status = "Pending",
            notes = req.notes,
            createdAt = nowIso()
        )
        debts.add(0, d)
        recompute()
        return d
    }

    fun updateDebt(id: Int, req: DebtUpdate): DebtRes {
        val idx = debts.indexOfFirst { it.id == id }
        require(idx >= 0) { "Catatan tidak ditemukan" }
        val old = debts[idx]
        debts[idx] = old.copy(
            contactId = req.contactId ?: old.contactId,
            categoryId = req.categoryId,
            itemName = req.itemName ?: old.itemName,
            notes = req.notes
        )
        return debts[idx]
    }

    fun deleteDebt(id: Int) {
        val d = debts.firstOrNull { it.id == id } ?: return
        if (d.status == "Pending") {
            val wIdx = wallets.indexOfFirst { it.id == d.sourceWalletId }
            if (wIdx >= 0) {
                val restore = if (d.type == "Receivable") d.amount.toDoubleSafe() else -d.amount.toDoubleSafe()
                wallets[wIdx] = wallets[wIdx].copy(balance = fmt((wallets[wIdx].balance.toDoubleSafe() + restore).coerceAtLeast(0.0)))
            }
        }
        debts.removeAll { it.id == id }
        recompute()
    }

    fun settleDebt(id: Int, req: DebtSettle): DebtRes {
        val idx = debts.indexOfFirst { it.id == id }
        require(idx >= 0) { "Catatan tidak ditemukan" }
        val d = debts[idx]
        require(d.status == "Pending") { "Catatan sudah lunas" }
        val wIdx = wallets.indexOfFirst { it.id == req.targetWalletId }
        require(wIdx >= 0) { "Wallet tujuan tidak ditemukan" }

        val paid = req.paidAmount.toDoubleSafe()
        val base = d.amount.toDoubleSafe()
        val diff = paid - base
        val now = nowIso()

        if (d.type == "Receivable") {
            wallets[wIdx] = wallets[wIdx].copy(balance = fmt(wallets[wIdx].balance.toDoubleSafe() + paid))
            if (diff > 0) {
                transactions.add(0, TransactionRes(nextId++, req.targetWalletId, null, "Income", fmt(diff), "Selisih Lebih - ${d.itemName}", req.notes, null, now))
            } else if (diff < 0) {
                transactions.add(0, TransactionRes(nextId++, req.targetWalletId, null, "Expense", fmt(abs(diff)), "Selisih Kurang - ${d.itemName}", req.notes, null, now))
            }
        } else {
            require(wallets[wIdx].balance.toDoubleSafe() >= paid) { "Saldo ${wallets[wIdx].name} tidak cukup" }
            wallets[wIdx] = wallets[wIdx].copy(balance = fmt(wallets[wIdx].balance.toDoubleSafe() - paid))
            if (diff > 0) {
                transactions.add(0, TransactionRes(nextId++, req.targetWalletId, null, "Expense", fmt(diff), "Selisih Lebih Hutang - ${d.itemName}", req.notes, null, now))
            } else if (diff < 0) {
                transactions.add(0, TransactionRes(nextId++, req.targetWalletId, null, "Income", fmt(abs(diff)), "Selisih Kurang Hutang - ${d.itemName}", req.notes, null, now))
            }
        }

        val updatedNotes = if (!req.notes.isNullOrBlank()) {
            if (!d.notes.isNullOrBlank()) "${d.notes}\n[Pelunasan] ${req.notes}" else req.notes
        } else d.notes

        debts[idx] = d.copy(
            paidAmount = fmt(paid),
            targetWalletId = req.targetWalletId,
            difference = fmt(diff),
            status = "Paid",
            notes = updatedNotes,
            settledAt = now
        )
        recompute()
        return debts[idx]
    }

    fun getSummary(days: Int): SummaryRes {
        val cutoff = Instant.now().minus(days.toLong(), ChronoUnit.DAYS)
        val filtered = transactions.filter { tx ->
            runCatching { !Instant.parse(tx.createdAt).isBefore(cutoff) }.getOrDefault(true)
        }
        val inc = filtered.filter { it.type == "Income" }.map { it.amount.toDoubleSafe() }
        val exp = filtered.filter { it.type == "Expense" }.map { it.amount.toDoubleSafe() }
        val ref = filtered.filter { it.type == "Refund" }.map { it.amount.toDoubleSafe() }
        val totalInc = inc.sum()
        val totalExp = exp.sum()
        val totalRef = ref.sum()

        fun median(list: List<Double>): Double {
            if (list.isEmpty()) return 0.0
            val s = list.sorted()
            val m = s.size / 2
            return if (s.size % 2 == 1) s[m] else (s[m - 1] + s[m]) / 2.0
        }

        val byCat = filtered.filter { it.type == "Expense" }.groupBy { it.categoryId }.map { (catId, list) ->
            val catSum = list.sumOf { it.amount.toDoubleSafe() }
            val name = categories.firstOrNull { it.id == catId }?.name ?: "Tanpa Kategori"
            CategoryBreakdown(
                categoryId = catId,
                categoryName = name,
                total = fmt(catSum),
                count = list.size,
                percentage = if (totalExp > 0) (catSum / totalExp) * 100.0 else 0.0
            )
        }.sortedByDescending { it.total.toDoubleSafe() }

        val bal = recompute()
        return SummaryRes(
            days = days,
            totalIncome = fmt(totalInc),
            totalExpense = fmt(totalExp),
            totalRefund = fmt(totalRef),
            netCashflow = fmt((totalInc + totalRef) - totalExp),
            expenseCount = exp.size,
            incomeCount = inc.size,
            dailyAvgExpense = fmt(if (days > 0) totalExp / days else 0.0),
            dailyAvgIncome = fmt(if (days > 0) totalInc / days else 0.0),
            medianExpense = fmt(median(exp)),
            medianIncome = fmt(median(inc)),
            maxExpense = fmt(exp.maxOrNull() ?: 0.0),
            minExpense = fmt(exp.minOrNull() ?: 0.0),
            pendingReceivables = bal.pendingReceivables,
            pendingDebts = bal.pendingDebts,
            byCategory = byCat
        )
    }

    fun getAiLogs(): List<AiAuditRes> = aiLogs.toList()

    fun runAiAudit(req: AiAuditReq): AiAuditRes {
        val days = if (req.mode == "deep") 30 else 7
        val sum = getSummary(days)
        val bal = recompute()
        val res = AiAuditRes(
            id = nextId++,
            mode = req.mode,
            modelUsed = if (req.mode == "deep") "demo-deep-analyst" else "demo-daily-analyst",
            prompt = req.question ?: "Audit otomatis ($days hari terakhir)",
            response = buildString {
                appendLine("Ringkasan Mode Demo (${req.mode.uppercase()} · $days hari):")
                appendLine("• Bebas Pakai: Rp ${bal.freeToSpend.substringBefore('.')}")
                appendLine("• Pemasukan: Rp ${sum.totalIncome.substringBefore('.')} | Pengeluaran: Rp ${sum.totalExpense.substringBefore('.')}")
                appendLine("• Arus Kas Bersih: Rp ${sum.netCashflow.substringBefore('.')}")
                if (!req.question.isNullOrBlank()) {
                    appendLine()
                    appendLine("Menjawab fokus Anda: \"${req.question}\" — Hubungkan ke server Titania API live untuk analisis Gemini yang sebenarnya.")
                }
            }.trim(),
            createdAt = nowIso()
        )
        aiLogs.add(0, res)
        return res
    }
}
