package com.example.titania.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.titania.data.model.SavingRes
import com.example.titania.data.model.toDoubleSafe
import com.example.titania.ui.TitaniaUiState
import com.example.titania.ui.components.*
import com.example.titania.ui.theme.TitaniaColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavingsScreen(
    state: TitaniaUiState,
    onRefresh: () -> Unit,
    onAddSaving: () -> Unit,
    onEditSaving: (SavingRes) -> Unit,
    onDeleteSaving: (SavingRes) -> Unit,
    onAllocate: (SavingRes) -> Unit
) {
    val masked = state.settings.hideBalances
    val bal = state.balance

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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Total Tabungan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatIdr(bal.savingTotal, masked), style = tabularStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)))
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = TitaniaColors.Locked.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, TitaniaColors.Locked.copy(alpha = 0.30f))
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text("Terkunci", style = MaterialTheme.typography.labelSmall, color = TitaniaColors.Locked)
                            Text(formatIdr(bal.lockedTotal, masked), style = tabularStyle(MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)), color = TitaniaColors.Locked)
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Multi-Tabungan (${state.savings.size})",
                    subtitle = "Pisahkan pos dana tanpa pindah wallet fisik",
                    actionText = "+ Pos Baru",
                    onAction = onAddSaving
                )
            }

            if (state.savings.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Savings,
                        title = "Belum ada pos tabungan",
                        subtitle = "Buat pos seperti Dana Darurat, Kost, atau Skincare.",
                        actionLabel = "Tambah Pos Tabungan",
                        onAction = onAddSaving
                    )
                }
            } else {
                items(state.savings, key = { it.id }) { saving ->
                    val current = saving.balance.toDoubleSafe()
                    val target = saving.target?.toDoubleSafe() ?: 0.0
                    val pct = if (target > 0) (current / target).toFloat().coerceIn(0f, 1f) else 0f

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(saving.name, style = MaterialTheme.typography.titleMedium)
                                        val lockColor = if (saving.isLocked) TitaniaColors.Locked else TitaniaColors.Income
                                        Surface(color = lockColor.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    if (saving.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                                    contentDescription = null,
                                                    tint = lockColor,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Text(
                                                    if (saving.isLocked) "Terkunci" else "Bebas",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = lockColor
                                                )
                                            }
                                        }
                                    }
                                    if (!saving.notes.isNullOrBlank()) {
                                        Text(saving.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onEditSaving(saving) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(17.dp))
                                    }
                                    IconButton(onClick = { onDeleteSaving(saving) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(17.dp), tint = TitaniaColors.Expense)
                                    }
                                }
                            }

                            Text(
                                formatIdr(current, masked),
                                style = tabularStyle(MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                            )

                            if (target > 0) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Target: ${formatIdr(target, masked)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${(pct * 100).toInt()}%", style = tabularStyle(MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)))
                                    }
                                    SimpleProgressBar(
                                        progress = pct,
                                        color = if (saving.isLocked) TitaniaColors.Locked else TitaniaColors.Income,
                                        height = 8.dp
                                    )
                                }
                            }

                            if (saving.allocations.isNotEmpty()) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    saving.allocations.forEach { a ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                "${a.walletName}: ${formatIdr(a.balance, masked)}",
                                                style = tabularStyle(MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium)),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text("Belum ada alokasi dari wallet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            FilledTonalButton(
                                onClick = { onAllocate(saving) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Setor / Tarik Saldo")
                            }
                        }
                    }
                }
            }
        }
    }
}
