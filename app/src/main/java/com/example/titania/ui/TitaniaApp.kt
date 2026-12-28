package com.example.titania.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.titania.data.model.*
import com.example.titania.ui.components.*
import com.example.titania.ui.screens.*
import com.example.titania.ui.theme.TitaniaColors
import com.example.titania.ui.theme.TitaniaTheme

private enum class AppRoute(val label: String, val icon: ImageVector, val isTopLevel: Boolean) {
    DASHBOARD("Beranda", Icons.Rounded.Dashboard, true),
    TRANSACTIONS("Transaksi", Icons.AutoMirrored.Rounded.ReceiptLong, true),
    SAVINGS("Tabungan", Icons.Rounded.Savings, true),
    DEBTS("Piutang", Icons.Rounded.People, true),
    MORE("Lainnya", Icons.Rounded.GridView, true),
    TRANSFER("Transfer Wallet", Icons.Rounded.SwapHoriz, false),
    CATEGORIES("Kategori", Icons.AutoMirrored.Rounded.Label, false),
    AI_AUDIT("AI Audit", Icons.Rounded.AutoAwesome, false),
    SERVERS("Server API & Pengaturan", Icons.Rounded.Dns, false)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitaniaApp(vm: TitaniaViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var route by remember { mutableStateOf(AppRoute.DASHBOARD) }

    // Modal sheet states
    var showServerSwitcher by remember { mutableStateOf(false) }
    var serverEditorTarget by remember { mutableStateOf<Pair<Boolean, ServerProfile?>>(false to null) }
    var txSheetTarget by remember { mutableStateOf<Pair<Boolean, TransactionRes?>>(false to null) }
    var walletSheetTarget by remember { mutableStateOf<Pair<Boolean, WalletRes?>>(false to null) }
    var savingSheetTarget by remember { mutableStateOf<Pair<Boolean, SavingRes?>>(false to null) }
    var allocateTarget by remember { mutableStateOf<SavingRes?>(null) }
    var contactSheetTarget by remember { mutableStateOf<Pair<Boolean, ContactRes?>>(false to null) }
    var debtSheetTarget by remember { mutableStateOf<Pair<Boolean, DebtRes?>>(false to null) }
    var settleTarget by remember { mutableStateOf<DebtRes?>(null) }
    var categorySheetTarget by remember { mutableStateOf<Triple<Boolean, CategoryRes?, String>>(Triple(false, null, "Expense")) }

    // Confirm delete dialog state
    var confirmState by remember { mutableStateOf<Triple<String, String, () -> Unit>?>(null) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    // Back navigation from sub-screens
    BackHandler(enabled = !route.isTopLevel) {
        route = AppRoute.MORE
    }

    TitaniaTheme(themeMode = state.settings.themeMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        if (!route.isTopLevel) {
                            IconButton(onClick = { route = AppRoute.MORE }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                            }
                        }
                    },
                    title = {
                        Text(
                            text = if (route == AppRoute.DASHBOARD) "Titania" else route.label,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    },
                    actions = {
                        ServerStatusChip(
                            serverName = state.settings.activeServer.name,
                            health = state.health,
                            onClick = { showServerSwitcher = true },
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                )
            },
            bottomBar = {
                if (route.isTopLevel) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        AppRoute.entries.filter { it.isTopLevel }.forEach { tab ->
                            val selected = route == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { route = tab },
                                icon = {
                                    if (tab == AppRoute.DEBTS && state.pendingDebtCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = TitaniaColors.Locked) {
                                                    Text(state.pendingDebtCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (route) {
                    AppRoute.DASHBOARD, AppRoute.TRANSACTIONS -> {
                        ExtendedFloatingActionButton(
                            onClick = { txSheetTarget = true to null },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Catat") },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    AppRoute.SAVINGS -> {
                        FloatingActionButton(
                            onClick = { savingSheetTarget = true to null },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah tabungan")
                        }
                    }
                    AppRoute.DEBTS -> {
                        FloatingActionButton(
                            onClick = { debtSheetTarget = true to null },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Catat hutang/piutang")
                        }
                    }
                    AppRoute.SERVERS -> {
                        ExtendedFloatingActionButton(
                            onClick = { serverEditorTarget = true to null },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Server") },
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    else -> {}
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                Crossfade(targetState = route, label = "route") { current ->
                    when (current) {
                        AppRoute.DASHBOARD -> DashboardScreen(
                            state = state,
                            onRefresh = vm::syncAll,
                            onToggleHideBalances = vm::toggleHideBalances,
                            onSelectSummaryDays = vm::setSummaryDays,
                            onQuickAddTx = { txSheetTarget = true to null },
                            onOpenTransfer = { route = AppRoute.TRANSFER },
                            onOpenDebts = { type, status ->
                                vm.updateDebtFilters(type = type, status = status)
                                route = AppRoute.DEBTS
                            },
                            onOpenAiAudit = { route = AppRoute.AI_AUDIT },
                            onOpenTransactions = { route = AppRoute.TRANSACTIONS },
                            onAddWallet = { walletSheetTarget = true to null },
                            onEditWallet = { walletSheetTarget = true to it },
                            onDeleteWallet = { w ->
                                confirmState = Triple("Hapus Wallet", "Hapus wallet \"${w.name}\"?") { vm.deleteWallet(w.id) }
                            },
                            onEditTx = { txSheetTarget = true to it },
                            onOpenSettings = { route = AppRoute.SERVERS },
                            onEnableDemo = { vm.setMockMode(true) }
                        )

                        AppRoute.TRANSACTIONS -> TransactionsScreen(
                            state = state,
                            onRefresh = vm::syncAll,
                            onSearchChange = { vm.updateTxFilters(search = it) },
                            onTypeFilter = { vm.updateTxFilters(type = it) },
                            onWalletFilter = { vm.updateTxFilters(walletId = it) },
                            onClearFilters = vm::clearTxFilters,
                            onEditTx = { txSheetTarget = true to it },
                            onDeleteTx = { tx ->
                                confirmState = Triple("Hapus Transaksi", "Hapus transaksi \"${tx.name}\"?") { vm.deleteTransaction(tx.id) }
                            },
                            buildCsv = vm::buildTransactionsCsv
                        )

                        AppRoute.SAVINGS -> SavingsScreen(
                            state = state,
                            onRefresh = vm::syncAll,
                            onAddSaving = { savingSheetTarget = true to null },
                            onEditSaving = { savingSheetTarget = true to it },
                            onDeleteSaving = { s ->
                                confirmState = Triple("Hapus Tabungan", "Hapus pos tabungan \"${s.name}\"?") { vm.deleteSaving(s.id) }
                            },
                            onAllocate = { allocateTarget = it }
                        )

                        AppRoute.DEBTS -> DebtsScreen(
                            state = state,
                            onRefresh = vm::syncAll,
                            onTypeFilter = { vm.updateDebtFilters(type = it) },
                            onStatusFilter = { vm.updateDebtFilters(status = it) },
                            onAddDebt = { debtSheetTarget = true to null },
                            onEditDebt = { debtSheetTarget = true to it },
                            onDeleteDebt = { d ->
                                confirmState = Triple("Hapus Catatan", "Hapus \"${d.itemName}\"? Efek saldo wallet asal akan dikembalikan.") { vm.deleteDebt(d.id) }
                            },
                            onSettleDebt = { settleTarget = it },
                            onAddContact = { contactSheetTarget = true to null },
                            onEditContact = { contactSheetTarget = true to it },
                            onDeleteContact = { c ->
                                confirmState = Triple("Hapus Kontak", "Hapus kontak \"${c.name}\"?") { vm.deleteContact(c.id) }
                            }
                        )

                        AppRoute.MORE -> MoreMenuScreen(
                            state = state,
                            onOpenTransfer = { route = AppRoute.TRANSFER },
                            onOpenCategories = { route = AppRoute.CATEGORIES },
                            onOpenAiAudit = { route = AppRoute.AI_AUDIT },
                            onOpenServers = { route = AppRoute.SERVERS },
                            onToggleMock = vm::setMockMode,
                            onSetTheme = vm::setThemeMode
                        )

                        AppRoute.TRANSFER -> TransferScreen(
                            state = state,
                            onTransfer = vm::transfer
                        )

                        AppRoute.CATEGORIES -> CategoriesScreen(
                            state = state,
                            onAddCategory = { categorySheetTarget = Triple(true, null, it) },
                            onEditCategory = { categorySheetTarget = Triple(true, it, it.type) },
                            onDeleteCategory = { c ->
                                confirmState = Triple("Hapus Kategori", "Hapus kategori \"${c.name}\"?") { vm.deleteCategory(c.id) }
                            }
                        )

                        AppRoute.AI_AUDIT -> AiAuditScreen(
                            state = state,
                            onRunAudit = vm::runAiAudit,
                            onRefreshLogs = vm::refreshAiLogs
                        )

                        AppRoute.SERVERS -> ServerManagerScreen(
                            state = state,
                            onSelectServer = vm::selectServer,
                            onAddServer = { serverEditorTarget = true to null },
                            onEditServer = { serverEditorTarget = true to it },
                            onDeleteServer = { s ->
                                confirmState = Triple("Hapus Server", "Hapus server \"${s.name}\" (${s.baseUrl})?") { vm.deleteServer(s.id) }
                            },
                            onCheckHealth = vm::checkHealth,
                            onToggleMock = vm::setMockMode
                        )
                    }
                }
            }
        }

        // ---------------- Modal Bottom Sheets ----------------

        if (showServerSwitcher) {
            ServerSwitcherSheet(
                servers = state.settings.servers,
                activeServerId = state.settings.activeServerId,
                mockMode = state.settings.mockMode,
                health = state.health,
                onSelectServer = vm::selectServer,
                onToggleMock = vm::setMockMode,
                onAddServer = { serverEditorTarget = true to null },
                onManageServers = { route = AppRoute.SERVERS },
                onCheckHealth = vm::checkHealth,
                onDismiss = { showServerSwitcher = false }
            )
        }

        if (serverEditorTarget.first) {
            ServerEditorSheet(
                editing = serverEditorTarget.second,
                onSave = { id, name, url, active ->
                    vm.saveServer(id, name, url, active)
                    serverEditorTarget = false to null
                },
                onDismiss = { serverEditorTarget = false to null }
            )
        }

        if (txSheetTarget.first) {
            TransactionFormSheet(
                editing = txSheetTarget.second,
                wallets = state.wallets,
                categories = state.categories,
                onSave = { id, wId, cId, type, amt, name, notes, rating ->
                    vm.saveTransaction(id, wId, cId, type, amt, name, notes, rating)
                    txSheetTarget = false to null
                },
                onDismiss = { txSheetTarget = false to null }
            )
        }

        if (walletSheetTarget.first) {
            WalletFormSheet(
                editing = walletSheetTarget.second,
                onSave = { id, name, bal ->
                    vm.saveWallet(id, name, bal)
                    walletSheetTarget = false to null
                },
                onDismiss = { walletSheetTarget = false to null }
            )
        }

        if (savingSheetTarget.first) {
            SavingFormSheet(
                editing = savingSheetTarget.second,
                onSave = { id, name, target, locked, notes ->
                    vm.saveSaving(id, name, target, locked, notes)
                    savingSheetTarget = false to null
                },
                onDismiss = { savingSheetTarget = false to null }
            )
        }

        allocateTarget?.let { saving ->
            AllocateSavingSheet(
                saving = saving,
                wallets = state.wallets,
                onAllocate = { sId, wId, amt, dir, notes ->
                    vm.allocateSaving(sId, wId, amt, dir, notes)
                    allocateTarget = null
                },
                onDismiss = { allocateTarget = null }
            )
        }

        if (contactSheetTarget.first) {
            ContactFormSheet(
                editing = contactSheetTarget.second,
                onSave = { id, name, notes ->
                    vm.saveContact(id, name, notes)
                    contactSheetTarget = false to null
                },
                onDismiss = { contactSheetTarget = false to null }
            )
        }

        if (debtSheetTarget.first) {
            DebtFormSheet(
                editing = debtSheetTarget.second,
                contacts = state.contacts,
                categories = state.categories,
                wallets = state.wallets,
                onSaveCreate = { cId, catId, wId, type, item, amt, notes ->
                    vm.createDebt(cId, catId, wId, type, item, amt, notes)
                    debtSheetTarget = false to null
                },
                onSaveEdit = { id, cId, catId, item, notes ->
                    vm.updateDebt(id, cId, catId, item, notes)
                    debtSheetTarget = false to null
                },
                onDismiss = { debtSheetTarget = false to null }
            )
        }

        settleTarget?.let { debt ->
            SettleDebtSheet(
                debt = debt,
                contactName = state.contactName(debt.contactId),
                wallets = state.wallets,
                onSettle = { dId, twId, paid, notes ->
                    vm.settleDebt(dId, twId, paid, notes)
                    settleTarget = null
                },
                onDismiss = { settleTarget = null }
            )
        }

        if (categorySheetTarget.first) {
            CategoryFormSheet(
                editing = categorySheetTarget.second,
                initialType = categorySheetTarget.third,
                allCategories = state.categories,
                onSave = { id, name, type, parentId ->
                    vm.saveCategory(id, name, type, parentId)
                    categorySheetTarget = Triple(false, null, type)
                },
                onDismiss = { categorySheetTarget = Triple(false, null, categorySheetTarget.third) }
            )
        }

        confirmState?.let { (title, msg, action) ->
            ConfirmDialog(
                title = title,
                message = msg,
                onConfirm = { action(); confirmState = null },
                onDismiss = { confirmState = null }
            )
        }
    }
}
