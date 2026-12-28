package com.example.titania.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.titania.data.model.TransactionRes
import com.example.titania.ui.TitaniaUiState
import com.example.titania.ui.components.EmptyStateCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    state: TitaniaUiState,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onTypeFilter: (String) -> Unit,
    onWalletFilter: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onEditTx: (TransactionRes) -> Unit,
    onDeleteTx: (TransactionRes) -> Unit,
    buildCsv: () -> String
) {
    val context = LocalContext.current
    val items = state.filteredTransactions
    val hasFilter = state.txSearch.isNotBlank() || state.txFilterType.isNotEmpty() || state.txFilterWalletId != null || state.txFilterCategoryId != null

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.txSearch,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Cari nama, kategori, catatan...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.txSearch.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Bersihkan")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    FilledTonalIconButton(
                        onClick = {
                            val csv = buildCsv()
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Titania_Transaksi.csv")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(send, "Ekspor CSV Transaksi"))
                        },
                        modifier = Modifier.size(50.dp)
                    ) {
                        Icon(Icons.Rounded.IosShare, contentDescription = "Ekspor CSV")
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val types = listOf("" to "Semua", "Expense" to "Expense", "Income" to "Income", "Refund" to "Refund", "Transfer In" to "Tf In", "Transfer Out" to "Tf Out")
                    items(types) { (key, label) ->
                        FilterChip(
                            selected = state.txFilterType == key,
                            onClick = { onTypeFilter(key) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (state.wallets.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = state.txFilterWalletId == null,
                                onClick = { onWalletFilter(null) },
                                label = { Text("Semua Wallet") }
                            )
                        }
                        items(state.wallets, key = { it.id }) { w ->
                            FilterChip(
                                selected = state.txFilterWalletId == w.id,
                                onClick = { onWalletFilter(if (state.txFilterWalletId == w.id) null else w.id) },
                                label = { Text(w.name) }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${items.size} transaksi ditemukan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (hasFilter) {
                        TextButton(onClick = onClearFilters, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                            Text("Reset Filter")
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = "Tidak ada transaksi",
                        subtitle = "Coba ubah kata kunci pencarian atau reset filter.",
                        actionLabel = if (hasFilter) "Reset Filter" else null,
                        onAction = if (hasFilter) onClearFilters else null
                    )
                }
            } else {
                items(items, key = { it.id }) { tx ->
                    TransactionRowCard(
                        tx = tx,
                        walletName = state.walletName(tx.walletId),
                        categoryName = state.categoryFullName(tx.categoryId),
                        masked = state.settings.hideBalances,
                        onClick = {
                            if (tx.type != "Transfer In" && tx.type != "Transfer Out") onEditTx(tx)
                        },
                        onDelete = { onDeleteTx(tx) }
                    )
                }
            }
        }
    }
}
