package com.example.titania.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.titania.data.model.ContactRes
import com.example.titania.data.model.DebtRes
import com.example.titania.data.model.toDoubleSafe
import com.example.titania.ui.TitaniaUiState
import com.example.titania.ui.components.*
import com.example.titania.ui.theme.TitaniaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(
    state: TitaniaUiState,
    onRefresh: () -> Unit,
    onTypeFilter: (String) -> Unit,
    onStatusFilter: (String) -> Unit,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtRes) -> Unit,
    onDeleteDebt: (DebtRes) -> Unit,
    onSettleDebt: (DebtRes) -> Unit,
    onAddContact: () -> Unit,
    onEditContact: (ContactRes) -> Unit,
    onDeleteContact: (ContactRes) -> Unit
) {
    var tabIdx by remember { mutableStateOf(0) }
    val masked = state.settings.hideBalances

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SegmentedPillRow(
                    options = listOf("Hutang & Piutang", "Kontak (${state.contacts.size})"),
                    selectedIndex = tabIdx,
                    onSelect = { tabIdx = it }
                )
            }

            if (tabIdx == 0) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = TitaniaColors.Refund.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, TitaniaColors.Refund.copy(alpha = 0.25f))
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text("Piutang Pending", style = MaterialTheme.typography.labelSmall, color = TitaniaColors.Refund)
                                Text(formatIdr(state.balance.pendingReceivables, masked), style = tabularStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)), color = TitaniaColors.Refund)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            color = TitaniaColors.Expense.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, TitaniaColors.Expense.copy(alpha = 0.25f))
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text("Hutang Pending", style = MaterialTheme.typography.labelSmall, color = TitaniaColors.Expense)
                                Text(formatIdr(state.balance.pendingDebts, masked), style = tabularStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)), color = TitaniaColors.Expense)
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val typeOpts = listOf("" to "Semua Tipe", "Receivable" to "Piutang", "Debt" to "Hutang")
                        items(typeOpts) { (k, l) ->
                            FilterChip(selected = state.debtFilterType == k, onClick = { onTypeFilter(k) }, label = { Text(l) })
                        }
                        val statusOpts = listOf("" to "Semua Status", "Pending" to "Pending", "Paid" to "Lunas")
                        items(statusOpts) { (k, l) ->
                            FilterChip(selected = state.debtFilterStatus == k, onClick = { onStatusFilter(k) }, label = { Text(l) })
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Catatan (${state.filteredDebts.size})",
                        actionText = "+ Catat",
                        onAction = onAddDebt
                    )
                }

                if (state.filteredDebts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.PeopleOutline,
                            title = "Tidak ada catatan",
                            subtitle = "Catat titip barang, talangan, hutang, atau piutang.",
                            actionLabel = if (state.contacts.isEmpty()) "Tambah Kontak Dulu" else "Catat Baru",
                            onAction = if (state.contacts.isEmpty()) onAddContact else onAddDebt
                        )
                    }
                } else {
                    items(state.filteredDebts, key = { it.id }) { debt ->
                        DebtCard(
                            debt = debt,
                            contactName = state.contactName(debt.contactId),
                            sourceWalletName = state.walletName(debt.sourceWalletId),
                            targetWalletName = state.walletName(debt.targetWalletId),
                            categoryName = debt.categoryId?.let { state.categoryFullName(it) },
                            masked = masked,
                            onSettle = { onSettleDebt(debt) },
                            onEdit = { onEditDebt(debt) },
                            onDelete = { onDeleteDebt(debt) }
                        )
                    }
                }
            } else {
                item {
                    SectionHeader(
                        title = "Daftar Kontak",
                        subtitle = "Digunakan untuk hutang & piutang",
                        actionText = "+ Kontak",
                        onAction = onAddContact
                    )
                }
                if (state.contacts.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.PersonAdd,
                            title = "Belum ada kontak",
                            subtitle = "Tambahkan nama teman atau keluarga.",
                            actionLabel = "Tambah Kontak",
                            onAction = onAddContact
                        )
                    }
                } else {
                    items(state.contacts, key = { it.id }) { contact ->
                        val pendingRec = state.debts.filter { it.contactId == contact.id && it.status == "Pending" && it.type == "Receivable" }.sumOf { it.amount.toDoubleSafe() }
                        val pendingDebt = state.debts.filter { it.contactId == contact.id && it.status == "Pending" && it.type == "Debt" }.sumOf { it.amount.toDoubleSafe() }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            contact.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(contact.name, style = MaterialTheme.typography.titleSmall)
                                    if (!contact.notes.isNullOrBlank()) {
                                        Text(contact.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        if (pendingRec > 0) {
                                            Text("Piutang: ${formatIdr(pendingRec, masked)}", style = tabularStyle(MaterialTheme.typography.labelSmall), color = TitaniaColors.Refund)
                                        }
                                        if (pendingDebt > 0) {
                                            Text("Hutang: ${formatIdr(pendingDebt, masked)}", style = tabularStyle(MaterialTheme.typography.labelSmall), color = TitaniaColors.Expense)
                                        }
                                        if (pendingRec <= 0 && pendingDebt <= 0) {
                                            Text("Tidak ada tunggakan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                                IconButton(onClick = { onEditContact(contact) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(17.dp))
                                }
                                IconButton(onClick = { onDeleteContact(contact) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(17.dp), tint = TitaniaColors.Expense)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtCard(
    debt: DebtRes,
    contactName: String,
    sourceWalletName: String,
    targetWalletName: String,
    categoryName: String?,
    masked: Boolean,
    onSettle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val paid = debt.status == "Paid"
    val accent = if (debt.type == "Receivable") TitaniaColors.Refund else TitaniaColors.Expense
    val diff = debt.difference?.toDoubleSafe() ?: 0.0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (paid) TitaniaColors.Income.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DebtTypeBadge(debt.type)
                        StatusBadge(paid)
                    }
                    Text(debt.itemName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        buildString {
                            append(contactName)
                            if (!categoryName.isNullOrBlank()) append(" · $categoryName")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    formatIdr(debt.amount, masked),
                    style = tabularStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)),
                    color = accent
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Asal:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                WalletPill(sourceWalletName)
                Text("· ${formatIsoDate(debt.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (!debt.notes.isNullOrBlank()) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp)) {
                    Text(debt.notes, style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth().padding(10.dp))
                }
            }

            if (paid) {
                Surface(color = TitaniaColors.Income.copy(alpha = 0.09f), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Dibayar/Diterima", style = MaterialTheme.typography.labelSmall)
                            Text(formatIdr(debt.paidAmount, masked), style = tabularStyle(MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Wallet Tujuan", style = MaterialTheme.typography.labelSmall)
                            Text(targetWalletName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold))
                        }
                        if (diff != 0.0) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Selisih", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "${if (diff > 0) "+" else ""}${formatIdr(diff, masked)}",
                                    style = tabularStyle(MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)),
                                    color = accent
                                )
                            }
                        }
                        Text("Lunas pada ${formatIsoDateTime(debt.settledAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!paid) {
                    Button(onClick = onSettle, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Lunasi")
                    }
                }
                OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(12.dp)) {
                    Text("Edit")
                }
                if (!paid) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = TitaniaColors.Expense)
                    }
                }
            }
        }
    }
}
