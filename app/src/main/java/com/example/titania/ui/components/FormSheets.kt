package com.example.titania.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.titania.data.model.*
import com.example.titania.ui.theme.TitaniaColors
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSwitcherSheet(
    servers: List<ServerProfile>,
    activeServerId: String,
    mockMode: Boolean,
    health: ApiHealthState,
    onSelectServer: (ServerProfile) -> Unit,
    onToggleMock: (Boolean) -> Unit,
    onAddServer: () -> Unit,
    onManageServers: () -> Unit,
    onCheckHealth: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pilih Server API", style = MaterialTheme.typography.titleLarge)
                    Text(
                        when (health) {
                            is ApiHealthState.Online -> "Online · v${health.version} · ${health.latencyMs} ms"
                            is ApiHealthState.Offline -> "Offline · ${health.error}"
                            is ApiHealthState.Demo -> "Mode Demo (data lokal di perangkat)"
                            is ApiHealthState.Checking -> "Memeriksa koneksi..."
                            ApiHealthState.Unknown -> "Klik Cek untuk uji koneksi"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = when (health) {
                            is ApiHealthState.Online -> TitaniaColors.Income
                            is ApiHealthState.Offline -> TitaniaColors.Expense
                            is ApiHealthState.Demo -> TitaniaColors.Locked
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(onClick = onCheckHealth) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Cek koneksi")
                }
            }

            servers.forEach { server ->
                val isSelected = !mockMode && server.id == activeServerId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectServer(server); onDismiss() },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(server.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                server.baseUrl,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleMock(!mockMode); onDismiss() },
                shape = RoundedCornerShape(14.dp),
                color = if (mockMode) TitaniaColors.Locked.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = if (mockMode) BorderStroke(1.5.dp, TitaniaColors.Locked) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Science, contentDescription = null, tint = TitaniaColors.Locked)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode Demo (Offline Mock)", style = MaterialTheme.typography.titleSmall)
                        Text("Coba seluruh fitur tanpa terhubung server", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = mockMode, onCheckedChange = { onToggleMock(it); onDismiss() })
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onDismiss(); onManageServers() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Kelola")
                }
                Button(
                    onClick = { onDismiss(); onAddServer() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tambah API")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerEditorSheet(
    editing: ServerProfile?,
    onSave: (id: String?, name: String, url: String, setActive: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var url by remember { mutableStateOf(editing?.baseUrl ?: "https://") }
    var setActive by remember { mutableStateOf(editing == null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(if (editing == null) "Tambah Server API" else "Edit Server API", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Server") },
                placeholder = { Text("Contoh: Server Rumah / Staging") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Base URL API") },
                placeholder = { Text("https://api.titania.web.id") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Quick presets
            Text("Preset Cepat:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { name = name.ifBlank { "Titania Production" }; url = "https://api.titania.web.id" },
                    label = { Text("Production") }
                )
                AssistChip(
                    onClick = { name = name.ifBlank { "Local Emulator" }; url = "http://10.0.2.2:8000" },
                    label = { Text("10.0.2.2:8000") }
                )
                AssistChip(
                    onClick = { name = name.ifBlank { "LAN Local" }; url = "http://192.168.1.10:8000" },
                    label = { Text("LAN HTTP") }
                )
            }

            if (editing == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Langsung aktifkan setelah disimpan", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = setActive, onCheckedChange = { setActive = it })
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Batal")
                }
                Button(
                    onClick = { if (url.isNotBlank()) onSave(editing?.id, name, url, setActive) },
                    enabled = url.trim().length > 8,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    options: List<Pair<String, String>>, // id to display label
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedId }?.second ?: "Pilih..."

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (id, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormSheet(
    editing: TransactionRes?,
    wallets: List<WalletRes>,
    categories: List<CategoryRes>,
    onSave: (
        editId: Int?,
        walletId: Int,
        categoryId: Int?,
        type: String,
        amount: Double,
        name: String,
        notes: String?,
        rating: Int?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val types = listOf("Expense", "Income", "Refund")
    var type by remember { mutableStateOf(editing?.type?.takeIf { it in types } ?: "Expense") }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var amountDigits by remember {
        mutableStateOf(editing?.amount?.toDoubleSafe()?.toLong()?.takeIf { it > 0 }?.toString() ?: "")
    }
    var walletId by remember {
        mutableStateOf((editing?.walletId ?: wallets.firstOrNull()?.id ?: 0).toString())
    }
    var categoryId by remember {
        mutableStateOf(editing?.categoryId?.toString() ?: "")
    }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }
    var rating by remember { mutableStateOf(editing?.rating) }

    val filteredCats = remember(categories, type) {
        val typed = categories.filter { it.type == type }
        val parents = typed.filter { it.parentId == null }
        buildList {
            add("" to "Tanpa Kategori")
            parents.forEach { p ->
                add(p.id.toString() to p.name)
                typed.filter { it.parentId == p.id }.forEach { sub ->
                    add(sub.id.toString() to "↳ ${p.name} › ${sub.name}")
                }
            }
            typed.filter { it.parentId != null && parents.none { p -> p.id == it.parentId } }.forEach {
                add(it.id.toString() to it.name)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (editing == null) "Catat Transaksi" else "Edit Transaksi", style = MaterialTheme.typography.titleLarge)

            SegmentedPillRow(
                options = types,
                selectedIndex = types.indexOf(type).coerceAtLeast(0),
                onSelect = { idx ->
                    type = types[idx]
                    categoryId = ""
                },
                activeColors = listOf(TitaniaColors.Expense, TitaniaColors.Income, TitaniaColors.Refund)
            )

            OutlinedTextField(
                value = formatInputDigits(amountDigits),
                onValueChange = { amountDigits = digitsOnly(it) },
                label = { Text("Nominal (IDR)") },
                prefix = { Text("Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = tabularStyle(MaterialTheme.typography.titleLarge),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(100) },
                label = { Text("Nama Transaksi") },
                placeholder = { Text("Contoh: Makan Siang / Gaji") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownField(
                    label = "Wallet",
                    options = wallets.map { it.id.toString() to it.name },
                    selectedId = walletId,
                    onSelect = { walletId = it },
                    modifier = Modifier.weight(1f)
                )
                DropdownField(
                    label = "Kategori",
                    options = filteredCats,
                    selectedId = categoryId,
                    onSelect = { categoryId = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Rating Kepuasan (Opsional)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { n ->
                        val active = rating != null && n <= rating!!
                        IconButton(onClick = { rating = if (rating == n) null else n }) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "Rating $n",
                                tint = if (active) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (Opsional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(4.dp))
            val parsedAmount = amountDigits.toDoubleOrNull() ?: 0.0
            val parsedWallet = walletId.toIntOrNull() ?: 0
            Button(
                onClick = {
                    onSave(
                        editing?.id,
                        parsedWallet,
                        categoryId.toIntOrNull(),
                        type,
                        parsedAmount,
                        name.trim(),
                        notes.trim().ifBlank { null },
                        rating
                    )
                },
                enabled = name.isNotBlank() && parsedAmount > 0 && parsedWallet > 0,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (editing == null) "Simpan Transaksi" else "Simpan Perubahan")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletFormSheet(
    editing: WalletRes?,
    onSave: (id: Int?, name: String, balance: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var balDigits by remember {
        mutableStateOf(editing?.balance?.toDoubleSafe()?.toLong()?.takeIf { it > 0 }?.toString() ?: "")
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (editing == null) "Tambah Wallet" else "Edit Wallet", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(50) },
                label = { Text("Nama Wallet") },
                placeholder = { Text("Cash, GoPay, BCA...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = formatInputDigits(balDigits),
                onValueChange = { balDigits = digitsOnly(it) },
                label = { Text("Total Saldo Fisik (IDR)") },
                prefix = { Text("Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = tabularStyle(MaterialTheme.typography.titleMedium),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onSave(editing?.id, name.trim(), balDigits.toDoubleOrNull() ?: 0.0) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan Wallet")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingFormSheet(
    editing: SavingRes?,
    onSave: (id: Int?, name: String, target: Double?, isLocked: Boolean, notes: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var targetDigits by remember {
        mutableStateOf(editing?.target?.toDoubleSafe()?.toLong()?.takeIf { it > 0 }?.toString() ?: "")
    }
    var isLocked by remember { mutableStateOf(editing?.isLocked ?: true) }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (editing == null) "Tambah Pos Tabungan" else "Edit Pos Tabungan", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(50) },
                label = { Text("Nama Tabungan") },
                placeholder = { Text("Kost, Skincare, Dana Darurat...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = formatInputDigits(targetDigits),
                onValueChange = { targetDigits = digitsOnly(it) },
                label = { Text("Target (Opsional)") },
                prefix = { Text("Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kunci Saldo Tabungan", style = MaterialTheme.typography.titleSmall)
                        Text("Pisahkan dari saldo bebas pakai", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isLocked, onCheckedChange = { isLocked = it })
                }
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (Opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = {
                    val t = targetDigits.toDoubleOrNull()?.takeIf { it > 0 }
                    onSave(editing?.id, name.trim(), t, isLocked, notes.trim().ifBlank { null })
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan Pos Tabungan")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllocateSavingSheet(
    saving: SavingRes,
    wallets: List<WalletRes>,
    onAllocate: (savingId: Int, walletId: Int, amount: Double, direction: String, notes: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val dirs = listOf("Setor (Kunci)", "Tarik (Buka)")
    var dirIdx by remember { mutableStateOf(0) }
    var walletId by remember { mutableStateOf((wallets.firstOrNull()?.id ?: 0).toString()) }
    var amountDigits by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text("Alokasi Tabungan", style = MaterialTheme.typography.titleLarge)
                Text(saving.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SegmentedPillRow(
                options = dirs,
                selectedIndex = dirIdx,
                onSelect = { dirIdx = it },
                activeColors = listOf(TitaniaColors.Locked, TitaniaColors.Income)
            )
            DropdownField(
                label = "Wallet Sumber / Tujuan",
                options = wallets.map { it.id.toString() to "${it.name} (Bebas: ${formatIdr(it.availableBalance)})" },
                selectedId = walletId,
                onSelect = { walletId = it }
            )
            OutlinedTextField(
                value = formatInputDigits(amountDigits),
                onValueChange = { amountDigits = digitsOnly(it) },
                label = { Text("Nominal (IDR)") },
                prefix = { Text("Rp ") },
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
            val amt = amountDigits.toDoubleOrNull() ?: 0.0
            val wId = walletId.toIntOrNull() ?: 0
            Button(
                onClick = { onAllocate(saving.id, wId, amt, if (dirIdx == 0) "deposit" else "withdraw", notes.trim().ifBlank { null }) },
                enabled = amt > 0 && wId > 0,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (dirIdx == 0) "Proses Setor" else "Proses Tarik")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormSheet(
    editing: ContactRes?,
    onSave: (id: Int?, name: String, notes: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (editing == null) "Tambah Kontak" else "Edit Kontak", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80) },
                label = { Text("Nama Kontak") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (Opsional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onSave(editing?.id, name.trim(), notes.trim().ifBlank { null }) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan Kontak")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtFormSheet(
    editing: DebtRes?,
    contacts: List<ContactRes>,
    categories: List<CategoryRes>,
    wallets: List<WalletRes>,
    onSaveCreate: (contactId: Int, categoryId: Int?, sourceWalletId: Int, type: String, itemName: String, amount: Double, notes: String?) -> Unit,
    onSaveEdit: (id: Int, contactId: Int, categoryId: Int?, itemName: String, notes: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val types = listOf("Receivable", "Debt")
    var type by remember { mutableStateOf(editing?.type ?: "Receivable") }
    var contactId by remember { mutableStateOf((editing?.contactId ?: contacts.firstOrNull()?.id ?: 0).toString()) }
    var categoryId by remember { mutableStateOf(editing?.categoryId?.toString() ?: "") }
    var sourceWalletId by remember { mutableStateOf((editing?.sourceWalletId ?: wallets.firstOrNull()?.id ?: 0).toString()) }
    var itemName by remember { mutableStateOf(editing?.itemName ?: "") }
    var amountDigits by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (editing == null) "Catat Hutang / Piutang" else "Edit Hutang / Piutang", style = MaterialTheme.typography.titleLarge)

            if (editing == null) {
                SegmentedPillRow(
                    options = listOf("Piutang / Talangan", "Hutang"),
                    selectedIndex = if (type == "Receivable") 0 else 1,
                    onSelect = { type = types[it] },
                    activeColors = listOf(TitaniaColors.Refund, TitaniaColors.Expense)
                )
            }

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it.take(100) },
                label = { Text("Nama Barang / Keperluan") },
                placeholder = { Text("Titip Kopi / Patungan Galon") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropdownField(
                    label = "Kontak",
                    options = contacts.map { it.id.toString() to it.name },
                    selectedId = contactId,
                    onSelect = { contactId = it },
                    modifier = Modifier.weight(1f)
                )
                DropdownField(
                    label = "Kategori",
                    options = listOf("" to "Tanpa Kategori") + categories.map { it.id.toString() to "[${it.type}] ${it.name}" },
                    selectedId = categoryId,
                    onSelect = { categoryId = it },
                    modifier = Modifier.weight(1f)
                )
            }

            if (editing == null) {
                DropdownField(
                    label = "Wallet Asal",
                    options = wallets.map { it.id.toString() to "${it.name} (${formatIdr(it.availableBalance)})" },
                    selectedId = sourceWalletId,
                    onSelect = { sourceWalletId = it }
                )
                OutlinedTextField(
                    value = formatInputDigits(amountDigits),
                    onValueChange = { amountDigits = digitsOnly(it) },
                    label = { Text("Nominal (IDR)") },
                    prefix = { Text("Rp ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                val hintColor = if (type == "Receivable") TitaniaColors.Refund else TitaniaColors.Expense
                Surface(color = hintColor.copy(alpha = 0.1f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        if (type == "Receivable") "Piutang/Talangan: saldo wallet asal berkurang saat dicatat."
                        else "Hutang: saldo wallet asal bertambah saat dicatat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = hintColor,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (Opsional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            val cId = contactId.toIntOrNull() ?: 0
            val wId = sourceWalletId.toIntOrNull() ?: 0
            val amt = amountDigits.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    if (editing != null) {
                        onSaveEdit(editing.id, cId, categoryId.toIntOrNull(), itemName.trim(), notes.trim().ifBlank { null })
                    } else {
                        onSaveCreate(cId, categoryId.toIntOrNull(), wId, type, itemName.trim(), amt, notes.trim().ifBlank { null })
                    }
                },
                enabled = itemName.isNotBlank() && cId > 0 && (editing != null || (wId > 0 && amt > 0)),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan Catatan")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleDebtSheet(
    debt: DebtRes,
    contactName: String,
    wallets: List<WalletRes>,
    onSettle: (debtId: Int, targetWalletId: Int, paidAmount: Double, notes: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val base = debt.amount.toDoubleSafe()
    var targetWalletId by remember { mutableStateOf(debt.sourceWalletId.toString()) }
    var paidDigits by remember { mutableStateOf(base.toLong().toString()) }
    var notes by remember { mutableStateOf("") }

    val paid = paidDigits.toDoubleOrNull() ?: 0.0
    val diff = paid - base

    val (diffColor, explain) = when {
        diff == 0.0 -> MaterialTheme.colorScheme.onSurfaceVariant to "Lunas pas tanpa selisih tambahan."
        debt.type == "Receivable" && diff > 0 -> TitaniaColors.Income to "Selisih lebih +${formatIdr(diff)} dicatat otomatis sebagai Income."
        debt.type == "Receivable" && diff < 0 -> TitaniaColors.Expense to "Selisih kurang ${formatIdr(diff)} dicatat otomatis sebagai Expense."
        debt.type == "Debt" && diff > 0 -> TitaniaColors.Expense to "Bayar lebih +${formatIdr(diff)} dicatat otomatis sebagai Expense."
        else -> TitaniaColors.Income to "Bayar kurang ${formatIdr(diff)} dicatat otomatis sebagai Income (diskon)."
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text("Pelunasan", style = MaterialTheme.typography.titleLarge)
                Text("${debt.itemName} · $contactName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Nominal Pokok", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatIdr(base), style = tabularStyle(MaterialTheme.typography.titleLarge))
                    }
                    DebtTypeBadge(debt.type)
                }
            }
            DropdownField(
                label = "Wallet Tujuan Pelunasan",
                options = wallets.map { it.id.toString() to "${it.name} (${formatIdr(it.availableBalance)})" },
                selectedId = targetWalletId,
                onSelect = { targetWalletId = it }
            )
            OutlinedTextField(
                value = formatInputDigits(paidDigits),
                onValueChange = { paidDigits = digitsOnly(it) },
                label = { Text("Nominal Dibayar / Diterima (IDR)") },
                prefix = { Text("Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = tabularStyle(MaterialTheme.typography.titleMedium),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Surface(color = diffColor.copy(alpha = 0.10f), shape = RoundedCornerShape(10.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Selisih:", style = MaterialTheme.typography.labelLarge, color = diffColor)
                        Text(
                            "${if (diff > 0) "+" else ""}${formatIdr(abs(diff) * if (diff < 0) -1 else 1)}",
                            style = tabularStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)),
                            color = diffColor
                        )
                    }
                    Text(explain, style = MaterialTheme.typography.bodySmall, color = diffColor)
                }
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan Pelunasan (Opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            val twId = targetWalletId.toIntOrNull() ?: 0
            Button(
                onClick = { onSettle(debt.id, twId, paid, notes.trim().ifBlank { null }) },
                enabled = paid > 0 && twId > 0,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Konfirmasi Lunas")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryFormSheet(
    editing: CategoryRes?,
    initialType: String,
    allCategories: List<CategoryRes>,
    onSave: (id: Int?, name: String, type: String, parentId: Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val types = listOf("Expense", "Income", "Refund")
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var type by remember { mutableStateOf(editing?.type ?: initialType) }
    var parentId by remember { mutableStateOf(editing?.parentId?.toString() ?: "") }

    val parentOptions = remember(allCategories, type, editing) {
        val parents = allCategories.filter { it.type == type && it.parentId == null && it.id != editing?.id }
        listOf("" to "(Kategori Utama)") + parents.map { it.id.toString() to "Sub dari: ${it.name}" }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (editing == null) "Tambah Kategori" else "Edit Kategori", style = MaterialTheme.typography.titleLarge)
            SegmentedPillRow(
                options = types,
                selectedIndex = types.indexOf(type).coerceAtLeast(0),
                onSelect = {
                    type = types[it]
                    parentId = ""
                },
                activeColors = listOf(TitaniaColors.Expense, TitaniaColors.Income, TitaniaColors.Refund)
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(50) },
                label = { Text("Nama Kategori / Sub-Kategori") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            DropdownField(
                label = "Parent Kategori",
                options = parentOptions,
                selectedId = parentId,
                onSelect = { parentId = it }
            )
            Button(
                onClick = { onSave(editing?.id, name.trim(), type, parentId.toIntOrNull()) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan Kategori")
            }
        }
    }
}
