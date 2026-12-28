package com.example.titania.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.LabelOff
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.titania.data.model.*
import com.example.titania.ui.TitaniaUiState
import com.example.titania.ui.components.*
import com.example.titania.ui.theme.TitaniaColors

@Composable
fun MoreMenuScreen(
    state: TitaniaUiState,
    onOpenTransfer: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenAiAudit: () -> Unit,
    onOpenServers: () -> Unit,
    onToggleMock: (Boolean) -> Unit,
    onSetTheme: (AppThemeMode) -> Unit
) {
    val context = LocalContext.current
    val server = state.settings.activeServer

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onOpenServers),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (state.settings.mockMode) "Mode Demo (Offline)" else server.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (state.settings.mockMode) "Data simulasi lokal" else server.baseUrl,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${state.settings.servers.size} server tersimpan · Ketuk untuk kelola",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }

        item { Text("Fitur Lainnya", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    MoreRowItem(Icons.Rounded.SwapHoriz, "Transfer Antar Wallet", "Pindah saldo + biaya admin opsional", TitaniaColors.Refund, onOpenTransfer)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    MoreRowItem(Icons.AutoMirrored.Rounded.Label, "Kategori & Sub-Kategori", "${state.categories.size} kategori aktif", TitaniaColors.Income, onOpenCategories)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    MoreRowItem(Icons.Rounded.AutoAwesome, "AI Financial Audit", "Daily Check & Deep Audit", Color(0xFF7C3AED), onOpenAiAudit)
                }
            }
        }

        item { Text("Preferensi", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mode Demo (Mock Data)", style = MaterialTheme.typography.titleSmall)
                            Text("Gunakan data lokal tanpa server API", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.settings.mockMode, onCheckedChange = onToggleMock)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tema Aplikasi", style = MaterialTheme.typography.titleSmall)
                        val modes = AppThemeMode.entries
                        SegmentedPillRow(
                            options = modes.map { it.label },
                            selectedIndex = modes.indexOf(state.settings.themeMode),
                            onSelect = { onSetTheme(modes[it]) }
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                MoreRowItem(
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    title = "Buka Swagger Docs",
                    subtitle = "${server.baseUrl}/docs",
                    accent = TitaniaColors.TealPrimary,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("${server.baseUrl}/docs"))
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MoreRowItem(icon: ImageVector, title: String, subtitle: String, accent: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = 0.13f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// -----------------------------------------------------------------------------
// Transfer Screen
// -----------------------------------------------------------------------------

@Composable
fun TransferScreen(
    state: TitaniaUiState,
    onTransfer: (fromId: Int, toId: Int, amount: Double, fee: Double, notes: String?, onDone: () -> Unit) -> Unit
) {
    val wallets = state.wallets
    var fromId by remember(wallets) { mutableStateOf((wallets.getOrNull(0)?.id ?: 0).toString()) }
    var toId by remember(wallets) { mutableStateOf((wallets.getOrNull(1)?.id ?: wallets.getOrNull(0)?.id ?: 0).toString()) }
    var amountDigits by remember { mutableStateOf("") }
    var feeDigits by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val fromWallet = wallets.firstOrNull { it.id == fromId.toIntOrNull() }
    val toWallet = wallets.firstOrNull { it.id == toId.toIntOrNull() }
    val amount = amountDigits.toDoubleOrNull() ?: 0.0
    val fee = feeDigits.toDoubleOrNull() ?: 0.0
    val totalDeduct = amount + fee

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (wallets.size < 2) {
            EmptyStateCard(
                icon = Icons.Rounded.SwapHoriz,
                title = "Butuh minimal 2 wallet",
                subtitle = "Tambahkan minimal dua wallet di Beranda untuk melakukan transfer."
            )
            return
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                    label = "Dari Wallet",
                    options = wallets.map { it.id.toString() to "${it.name} (Bebas: ${formatIdr(it.availableBalance)})" },
                    selectedId = fromId,
                    onSelect = { fromId = it }
                )
                DropdownField(
                    label = "Ke Wallet",
                    options = wallets.map { it.id.toString() to "${it.name} (Bebas: ${formatIdr(it.availableBalance)})" },
                    selectedId = toId,
                    onSelect = { toId = it }
                )
                OutlinedTextField(
                    value = formatInputDigits(amountDigits),
                    onValueChange = { amountDigits = digitsOnly(it) },
                    label = { Text("Nominal Transfer (IDR)") },
                    prefix = { Text("Rp ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = tabularStyle(MaterialTheme.typography.titleMedium),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = formatInputDigits(feeDigits),
                    onValueChange = { feeDigits = digitsOnly(it) },
                    label = { Text("Biaya Admin (Opsional)") },
                    prefix = { Text("Rp ") },
                    placeholder = { Text("0 (Gratis)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan (Opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Preview Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pratinjau Saldo", style = MaterialTheme.typography.titleSmall)
                    Text("Total potong: ${formatIdr(totalDeduct)}", style = tabularStyle(MaterialTheme.typography.labelLarge), color = TitaniaColors.Expense)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(fromWallet?.name ?: "Asal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val before = fromWallet?.balance?.toDoubleSafe() ?: 0.0
                        Text("Sesudah: ${formatIdr(before - totalDeduct)}", style = tabularStyle(MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)), color = TitaniaColors.Expense)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(toWallet?.name ?: "Tujuan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val before = toWallet?.balance?.toDoubleSafe() ?: 0.0
                        Text("Sesudah: ${formatIdr(before + amount)}", style = tabularStyle(MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)), color = TitaniaColors.Income)
                    }
                }
            }
        }

        val sameWallet = fromId == toId
        Button(
            onClick = {
                onTransfer(fromId.toInt(), toId.toInt(), amount, fee, notes.trim().ifBlank { null }) {
                    amountDigits = ""
                    feeDigits = ""
                    notes = ""
                }
            },
            enabled = !sameWallet && amount > 0 && fromWallet != null && toWallet != null,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (sameWallet) "Pilih wallet tujuan berbeda" else "Kirim Transfer")
        }
        Spacer(Modifier.height(24.dp))
    }
}

// -----------------------------------------------------------------------------
// Categories Screen
// -----------------------------------------------------------------------------

@Composable
fun CategoriesScreen(
    state: TitaniaUiState,
    onAddCategory: (initialType: String) -> Unit,
    onEditCategory: (CategoryRes) -> Unit,
    onDeleteCategory: (CategoryRes) -> Unit
) {
    val types = listOf("Expense", "Income", "Refund")
    var tabIdx by remember { mutableStateOf(0) }
    val activeType = types[tabIdx]
    val typed = state.categories.filter { it.type == activeType }
    val parents = typed.filter { it.parentId == null }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SegmentedPillRow(
                options = types,
                selectedIndex = tabIdx,
                onSelect = { tabIdx = it },
                activeColors = listOf(TitaniaColors.Expense, TitaniaColors.Income, TitaniaColors.Refund)
            )
        }
        item {
            SectionHeader(
                title = "Kategori $activeType (${typed.size})",
                subtitle = "Mendukung kategori utama & sub-kategori",
                actionText = "+ Tambah",
                onAction = { onAddCategory(activeType) }
            )
        }

        if (typed.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.LabelOff,
                    title = "Belum ada kategori $activeType",
                    subtitle = "Tambahkan kategori untuk mengelompokkan transaksi.",
                    actionLabel = "Tambah Kategori",
                    onAction = { onAddCategory(activeType) }
                )
            }
        } else {
            items(parents, key = { it.id }) { parent ->
                val subs = typed.filter { it.parentId == parent.id }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(parent.name, style = MaterialTheme.typography.titleSmall)
                            Row {
                                IconButton(onClick = { onEditCategory(parent) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeleteCategory(parent) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(16.dp), tint = TitaniaColors.Expense)
                                }
                            }
                        }
                        subs.forEach { sub ->
                            HorizontalDivider(modifier = Modifier.padding(start = 24.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 28.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("↳ ${sub.name}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row {
                                    IconButton(onClick = { onEditCategory(sub) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(15.dp))
                                    }
                                    IconButton(onClick = { onDeleteCategory(sub) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(15.dp), tint = TitaniaColors.Expense)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// AI Audit Screen
// -----------------------------------------------------------------------------

@Composable
fun AiAuditScreen(
    state: TitaniaUiState,
    onRunAudit: (mode: String, question: String?, onDone: () -> Unit) -> Unit,
    onRefreshLogs: () -> Unit
) {
    val modes = listOf("daily", "deep")
    var modeIdx by remember { mutableStateOf(0) }
    var question by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF7C3AED))
                        Column {
                            Text("AI Financial Audit", style = MaterialTheme.typography.titleMedium)
                            Text("Analisis otomatis kondisi cashflow Anda", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    SegmentedPillRow(
                        options = listOf("Daily Check (7H)", "Deep Audit (30H)"),
                        selectedIndex = modeIdx,
                        onSelect = { modeIdx = it },
                        activeColors = listOf(TitaniaColors.TealPrimary, Color(0xFF7C3AED))
                    )
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Pertanyaan / Fokus Audit (Opsional)") },
                        placeholder = { Text("Misal: Pengeluaran makan saya minggu ini wajar?") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = { onRunAudit(modes[modeIdx], question) { question = "" } },
                        enabled = !state.isAiLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (state.isAiLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Menganalisis...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Jalankan Audit AI")
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Riwayat Log (${state.aiLogs.size})", actionText = "Refresh", onAction = onRefreshLogs)
        }

        if (state.aiLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.History,
                    title = "Belum ada log audit",
                    subtitle = "Jalankan Daily Check atau Deep Audit untuk melihat analisis."
                )
            }
        } else {
            items(state.aiLogs, key = { it.id }) { log ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (log.mode == "deep") Color(0xFF7C3AED).copy(alpha = 0.14f) else TitaniaColors.TealPrimary.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        log.mode.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (log.mode == "deep") Color(0xFF7C3AED) else TitaniaColors.TealPrimary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(log.modelUsed, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(formatIsoDate(log.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!log.prompt.isNullOrBlank()) {
                            Text("Q: ${log.prompt}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(log.response, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Multi-API Server Manager Screen
// -----------------------------------------------------------------------------

@Composable
fun ServerManagerScreen(
    state: TitaniaUiState,
    onSelectServer: (ServerProfile) -> Unit,
    onAddServer: () -> Unit,
    onEditServer: (ServerProfile) -> Unit,
    onDeleteServer: (ServerProfile) -> Unit,
    onCheckHealth: () -> Unit,
    onToggleMock: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Status Koneksi", style = MaterialTheme.typography.titleSmall)
                        Text(
                            when (val h = state.health) {
                                is ApiHealthState.Online -> "Online · ${h.message} (v${h.version}, ${h.latencyMs} ms)"
                                is ApiHealthState.Offline -> "Offline · ${h.error}"
                                is ApiHealthState.Demo -> "Mode Demo (simulasi lokal)"
                                is ApiHealthState.Checking -> "Memeriksa koneksi..."
                                ApiHealthState.Unknown -> "Belum diperiksa"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = when (state.health) {
                                is ApiHealthState.Online -> TitaniaColors.Income
                                is ApiHealthState.Offline -> TitaniaColors.Expense
                                is ApiHealthState.Demo -> TitaniaColors.Locked
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    FilledTonalButton(onClick = onCheckHealth) {
                        Text("Tes API")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Daftar Server API (${state.settings.servers.size})",
                subtitle = "Pilih atau input server Titania API sendiri",
                actionText = "+ Tambah",
                onAction = onAddServer
            )
        }

        items(state.settings.servers, key = { it.id }) { server ->
            val active = !state.settings.mockMode && server.id == state.settings.activeServerId
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onSelectServer(server) },
                shape = RoundedCornerShape(16.dp),
                color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
                border = if (active) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RadioButton(selected = active, onClick = { onSelectServer(server) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(server.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            server.baseUrl,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onEditServer(server) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(17.dp))
                    }
                    if (state.settings.servers.size > 1) {
                        IconButton(onClick = { onDeleteServer(server) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", modifier = Modifier.size(17.dp), tint = TitaniaColors.Expense)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Demo (Offline)", style = MaterialTheme.typography.titleSmall)
                        Text("Nonaktifkan untuk terhubung langsung ke server terpilih", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = state.settings.mockMode, onCheckedChange = onToggleMock)
                }
            }
        }
    }
}
