package com.example.titania.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.titania.data.model.TransactionRes
import com.example.titania.data.model.WalletRes
import com.example.titania.data.model.toDoubleSafe
import com.example.titania.ui.TitaniaUiState
import com.example.titania.ui.components.*
import com.example.titania.ui.theme.TitaniaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: TitaniaUiState,
    onRefresh: () -> Unit,
    onToggleHideBalances: () -> Unit,
    onSelectSummaryDays: (Int) -> Unit,
    onQuickAddTx: () -> Unit,
    onOpenTransfer: () -> Unit,
    onOpenDebts: (type: String, status: String) -> Unit,
    onOpenAiAudit: () -> Unit,
    onOpenTransactions: () -> Unit,
    onAddWallet: () -> Unit,
    onEditWallet: (WalletRes) -> Unit,
    onDeleteWallet: (WalletRes) -> Unit,
    onEditTx: (TransactionRes) -> Unit,
    onOpenSettings: () -> Unit,
    onEnableDemo: () -> Unit
) {
    val masked = state.settings.hideBalances
    val bal = state.balance
    val sum = state.summary

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error Banner if API unreachable
            if (state.errorBanner != null && !state.settings.mockMode) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = TitaniaColors.Expense.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, TitaniaColors.Expense.copy(alpha = 0.30f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = TitaniaColors.Expense)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Gagal terhubung ke API", style = MaterialTheme.typography.titleSmall, color = TitaniaColors.Expense)
                                    Text(state.errorBanner, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(onClick = onOpenSettings, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text("Ganti Server", style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(onClick = onEnableDemo, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text("Coba Mode Demo", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Hero Balance Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(TitaniaColors.TealDarkStart, TitaniaColors.TealDarkEnd, Color(0xFF115E59))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "BEBAS PAKAI (NETWORTH)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    formatIdr(bal.freeToSpend, masked),
                                    style = tabularStyle(MaterialTheme.typography.headlineLarge),
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = onToggleHideBalances,
                                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    if (masked) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Tampilkan/sembunyikan saldo",
                                    tint = Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroMetricPill("Total Fisik", formatIdr(bal.total, masked), Modifier.weight(1f))
                            HeroMetricPill("Terkunci", formatIdr(bal.lockedTotal, masked), Modifier.weight(1f), accent = Color(0xFFFCD34D))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Tabungan total: ${formatIdr(bal.savingTotal, masked)} · ${state.savings.size} pos",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Text(
                                state.lastUpdatedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }

            // Quick Action Row (Distinct mobile-first UX vs web client)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(Icons.Rounded.Add, "Catat", TitaniaColors.TealPrimary, onQuickAddTx, Modifier.weight(1f))
                    QuickActionTile(Icons.Rounded.SwapHoriz, "Transfer", Color(0xFF0E7490), onOpenTransfer, Modifier.weight(1f))
                    QuickActionTile(Icons.Rounded.People, "Piutang", TitaniaColors.Locked, { onOpenDebts("", "Pending") }, Modifier.weight(1f))
                    QuickActionTile(Icons.Rounded.AutoAwesome, "AI Audit", Color(0xFF7C3AED), onOpenAiAudit, Modifier.weight(1f))
                }
            }

            // Pending Receivables / Debts Strip
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompactHighlightCard(
                        title = "Piutang Pending",
                        value = formatIdr(bal.pendingReceivables, masked),
                        subtitle = "Dana di orang lain",
                        icon = Icons.Rounded.NorthEast,
                        accent = TitaniaColors.Refund,
                        onClick = { onOpenDebts("Receivable", "Pending") },
                        modifier = Modifier.weight(1f)
                    )
                    CompactHighlightCard(
                        title = "Hutang Pending",
                        value = formatIdr(bal.pendingDebts, masked),
                        subtitle = "Kewajiban aktif",
                        icon = Icons.Rounded.SouthWest,
                        accent = TitaniaColors.Expense,
                        onClick = { onOpenDebts("Debt", "Pending") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Wallets Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Daftar Wallet (${state.wallets.size})",
                        subtitle = "Total fisik & dana bebas pakai",
                        actionText = "+ Wallet",
                        onAction = onAddWallet
                    )
                    if (state.wallets.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "Belum ada wallet",
                            subtitle = "Tambahkan wallet seperti Cash, GoPay, atau BCA.",
                            actionLabel = "Tambah Wallet",
                            onAction = onAddWallet
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.wallets, key = { it.id }) { wallet ->
                                WalletCard(
                                    wallet = wallet,
                                    masked = masked,
                                    onEdit = { onEditWallet(wallet) },
                                    onDelete = { onDeleteWallet(wallet) }
                                )
                            }
                        }
                    }
                }
            }

            // Period Summary & Charts
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Arus Kas Bersih", style = MaterialTheme.typography.titleMedium)
                                val net = sum.netCashflow.toDoubleSafe()
                                Text(
                                    formatIdr(net, masked),
                                    style = tabularStyle(MaterialTheme.typography.headlineMedium),
                                    color = if (net >= 0) TitaniaColors.Income else TitaniaColors.Expense
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(7, 30, 90).forEach { d ->
                                    FilterChip(
                                        selected = state.summaryDays == d,
                                        onClick = { onSelectSummaryDays(d) },
                                        label = { Text("${d}H", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.height(30.dp)
                                    )
                                }
                            }
                        }

                        CashflowBarChart(
                            income = sum.totalIncome.toDoubleSafe(),
                            expense = sum.totalExpense.toDoubleSafe(),
                            refund = sum.totalRefund.toDoubleSafe(),
                            masked = masked
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniStat("Rata2/Hari", formatIdr(sum.dailyAvgExpense, masked), Modifier.weight(1f))
                            MiniStat("Median Out", formatIdr(sum.medianExpense, masked), Modifier.weight(1f))
                            MiniStat("Max Out", formatIdr(sum.maxExpense, masked), Modifier.weight(1f), valueColor = TitaniaColors.Expense)
                        }
                    }
                }
            }

            // Category Breakdown Donut Chart
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Pengeluaran per Kategori (${state.summaryDays}H)", style = MaterialTheme.typography.titleMedium)
                        CategoryDonutChart(
                            items = sum.byCategory,
                            totalExpense = sum.totalExpense.toDoubleSafe(),
                            masked = masked
                        )
                    }
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = "Transaksi Terbaru",
                    subtitle = "5 aktivitas terakhir",
                    actionText = "Lihat Semua",
                    onAction = onOpenTransactions
                )
            }

            val recent = state.transactions.take(5)
            if (recent.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        title = "Belum ada transaksi",
                        subtitle = "Ketuk tombol + untuk mencatat pemasukan atau pengeluaran."
                    )
                }
            } else {
                items(recent, key = { it.id }) { tx ->
                    TransactionRowCard(
                        tx = tx,
                        walletName = state.walletName(tx.walletId),
                        categoryName = state.categoryFullName(tx.categoryId),
                        masked = masked,
                        onClick = {
                            if (tx.type != "Transfer In" && tx.type != "Transfer Out") onEditTx(tx)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricPill(label: String, value: String, modifier: Modifier = Modifier, accent: Color = Color.White) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
            Text(
                value,
                style = tabularStyle(MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
        }
    }
}

@Composable
private fun CompactHighlightCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = accent)
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
            Text(
                value,
                style = tabularStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun WalletCard(
    wallet: WalletRes,
    masked: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val total = wallet.balance.toDoubleSafe()
    val locked = wallet.lockedSavingBalance.toDoubleSafe()
    val avail = wallet.availableBalance.toDoubleSafe()
    val isGoPay = wallet.name.contains("gopay", ignoreCase = true)
    val accent = if (isGoPay) TitaniaColors.GoPay else TitaniaColors.TealPrimary
    val availRatio = if (total > 0) (avail / total).toFloat().coerceIn(0f, 1f) else 0f

    Surface(
        modifier = Modifier.width(236.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isGoPay) TitaniaColors.GoPay.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    }
                    Text(wallet.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit wallet", modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus wallet", modifier = Modifier.size(15.dp), tint = TitaniaColors.Expense)
                    }
                }
            }

            Column {
                Text("Boleh Dipakai", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatIdr(avail, masked), style = tabularStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)))
            }

            SimpleProgressBar(progress = availRatio, color = accent, height = 6.dp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Fisik", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatIdr(total, masked), style = tabularStyle(MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Terkunci", style = MaterialTheme.typography.labelSmall, color = TitaniaColors.Locked)
                    Text(formatIdr(locked, masked), style = tabularStyle(MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)), color = TitaniaColors.Locked)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(
            value,
            style = tabularStyle(MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TransactionRowCard(
    tx: TransactionRes,
    walletName: String,
    categoryName: String,
    masked: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val positive = isPositiveType(tx.type)
    val amtColor = when (tx.type) {
        "Income" -> TitaniaColors.Income
        "Refund" -> TitaniaColors.Refund
        "Transfer In" -> TitaniaColors.TealPrimary
        "Transfer Out" -> TitaniaColors.Transfer
        else -> TitaniaColors.Expense
    }
    val icon = when (tx.type) {
        "Income" -> Icons.AutoMirrored.Rounded.TrendingUp
        "Refund" -> Icons.Rounded.Replay
        "Transfer In", "Transfer Out" -> Icons.Rounded.SwapHoriz
        else -> Icons.AutoMirrored.Rounded.TrendingDown
    }

    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(amtColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = amtColor, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(tx.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "$categoryName · ${formatIsoDate(tx.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TypeBadge(tx.type)
                    WalletPill(walletName)
                    if (tx.rating != null && tx.rating > 0) {
                        Text(
                            "★${tx.rating}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFF59E0B)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "${if (positive) "+" else "-"}${formatIdr(tx.amount, masked)}",
                    style = tabularStyle(MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)),
                    color = amtColor
                )
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
