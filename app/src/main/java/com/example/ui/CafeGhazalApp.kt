package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.BUILTIN_REKHTA_SHERS
import com.example.data.CafeRepository
import com.example.data.CafeTable
import com.example.data.UiState
import com.example.printing.DeviceStationRole
import com.example.printing.SilentPrinterManager
import com.example.ui.screens.AddSherDialog
import com.example.ui.screens.CounterLockScreen
import com.example.ui.screens.FloorScreen
import com.example.ui.screens.KotDisplayScreen
import com.example.ui.screens.OrderFlowScreen
import com.example.ui.screens.PrinterSettingsDialog
import com.example.ui.screens.ShiftStockScreen
import com.example.ui.screens.ThermalReceiptDialog
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.GhazalGoldContainer
import com.example.ui.theme.KitchenOrange
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SubtleBorderTeal
import com.example.viewmodel.CafePosViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CafeTab(val routeId: String, val label: String, val icon: ImageVector) {
    ORDER("order", "Order", Icons.AutoMirrored.Rounded.ReceiptLong),
    FLOOR("floor", "Floor", Icons.Rounded.TableRestaurant),
    KOT("kot", "KOT", Icons.Rounded.Print),
    SHIFT("shift", "Stock & Shift", Icons.Rounded.Inventory2)
}

@Composable
fun CafeGhazalApp() {
    val context = LocalContext.current
    val posViewModel: CafePosViewModel = viewModel(
        factory = CafePosViewModel.provideFactory(
            repository = remember(context) { CafeRepository(context.applicationContext) }
        )
    )

    val isLocked by posViewModel.isLocked.collectAsStateWithLifecycle()

    // Static 4-digit Staff PIN (1928) — No Google Sign-In
    if (isLocked) {
        CounterLockScreen(onUnlockAttempt = posViewModel::unlockCounter)
        return
    }

    val posUiState by posViewModel.posState.collectAsStateWithLifecycle()
    val selectedTableId by posViewModel.selectedTableId.collectAsStateWithLifecycle()
    val selectedCategoryId by posViewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val searchQuery by posViewModel.searchQuery.collectAsStateWithLifecycle()
    val billDialogOpen by posViewModel.billDialogOpen.collectAsStateWithLifecycle()
    val addSherDialogOpen by posViewModel.addSherDialogOpen.collectAsStateWithLifecycle()
    val currentSher by posViewModel.currentSher.collectAsStateWithLifecycle()
    val toastMessage by posViewModel.toastMessage.collectAsStateWithLifecycle()

    // Strict 4-step order flow states
    val orderStep by posViewModel.orderStep.collectAsStateWithLifecycle()
    val draftItems by posViewModel.draftItems.collectAsStateWithLifecycle()
    val selectedDraftTableId by posViewModel.selectedDraftTableId.collectAsStateWithLifecycle()

    // Automatic Silent KOT & Final Bill Printing State
    val printerManager = remember(context) { SilentPrinterManager.getInstance(context) }
    val printerSettings by printerManager.settings.collectAsStateWithLifecycle()
    var printerSettingsOpen by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(CafeTab.ORDER) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            posViewModel.consumeToast()
        }
    }

    if (activeTab != CafeTab.ORDER) {
        BackHandler { activeTab = CafeTab.ORDER }
    }

    val snapshot = (posUiState as? UiState.Success)?.data
    val kotCount = snapshot?.kotLogs?.count { !it.served } ?: 0
    val occupiedCount = snapshot?.tables?.count { t ->
        t.status == "occupied" || snapshot.orderItems.any { it.tableId == t.id }
    } ?: 0
    val sherCount = remember(snapshot) {
        if (snapshot != null) posViewModel.combinedShers(snapshot).size else BUILTIN_REKHTA_SHERS.size
    }

    // Real-time Auto-Print Listener (strictly once per KOT ID per device)
    LaunchedEffect(snapshot?.kotLogs, printerSettings.deviceStation) {
        val currentSnapshot = snapshot ?: return@LaunchedEffect
        val paperSize = currentSnapshot.meta.paperSize
        val toPrint = currentSnapshot.kotLogs
            .filter { !it.served && printerManager.shouldAutoPrint(it) }
            .sortedBy { it.createdAtMillis }

        toPrint.forEach { kot ->
            // Mark printed immediately BEFORE dispatch so refreshes/emissions never duplicate-print
            printerManager.markKotAsPrinted(kot.id)
            val result = printerManager.printKotSilently(kot = kot, paperSize = paperSize)
            result.onSuccess { msg ->
                snackbarHostState.showSnackbar(msg)
            }.onFailure { err ->
                snackbarHostState.showSnackbar("Auto-print failed (${kot.kotNumber}): ${err.localizedMessage ?: "Check printer"}")
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = DeepTealObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CafeTopHeader(
                    sherCount = sherCount,
                    paperSize = snapshot?.meta?.paperSize ?: "80mm",
                    stationRole = printerSettings.deviceStation,
                    onOpenPrinterSettings = { printerSettingsOpen = true },
                    onAddSher = posViewModel::openAddSherDialog,
                    onTogglePaperSize = { posViewModel.togglePaperSize(snapshot?.meta?.paperSize ?: "80mm") },
                    onLock = posViewModel::lockCounter
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MidnightSlate,
                        tonalElevation = 0.dp
                    ) {
                        CafeTab.entries.forEach { tab ->
                            val badgeCount = when (tab) {
                                CafeTab.KOT -> kotCount
                                CafeTab.FLOOR -> occupiedCount
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = {
                                    if (badgeCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = GhazalGold, contentColor = OnGhazalGold) {
                                                    Text("$badgeCount")
                                                }
                                            }
                                        ) {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnGhazalGold,
                                    selectedTextColor = GhazalGoldBright,
                                    indicatorColor = GhazalGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.routeId}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MidnightSlate,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        CafeTab.entries.forEach { tab ->
                            val badgeCount = when (tab) {
                                CafeTab.KOT -> kotCount
                                CafeTab.FLOOR -> occupiedCount
                                else -> 0
                            }
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = {
                                    if (badgeCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = GhazalGold, contentColor = OnGhazalGold) {
                                                    Text("$badgeCount")
                                                }
                                            }
                                        ) {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = OnGhazalGold,
                                    selectedTextColor = GhazalGoldBright,
                                    indicatorColor = GhazalGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${tab.routeId}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val state = posUiState) {
                        is UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = GhazalGold)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Loading Cafe Ghazal POS...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        is UiState.Error -> {
                            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "POS Storage Error: ${state.message}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoseCrimson
                                )
                            }
                        }
                        is UiState.Success -> {
                            val data = state.data
                            when (activeTab) {
                                CafeTab.ORDER -> OrderFlowScreen(
                                    snapshot = data,
                                    orderStep = orderStep,
                                    draftItems = draftItems,
                                    selectedTableId = selectedDraftTableId,
                                    selectedCategoryId = selectedCategoryId,
                                    searchQuery = searchQuery,
                                    onSelectCategory = posViewModel::selectCategory,
                                    onSearchChange = posViewModel::updateSearchQuery,
                                    onAddConfirmedDraftItem = posViewModel::addConfirmedDraftItem,
                                    onUpdateConfirmedDraftItem = posViewModel::updateConfirmedDraftItem,
                                    onRemoveLastDraftForMenu = posViewModel::removeLastDraftItemForMenu,
                                    onRemoveDraftItem = posViewModel::removeDraftItem,
                                    onClearDraft = posViewModel::clearDraft,
                                    onAddPermanentOption = posViewModel::addCustomOptionToMenuItem,
                                    onSaveCustomRules = posViewModel::saveCustomRulesForMenuItem,
                                    onAddMenuItem = { name, priceText, categoryId, station ->
                                        posViewModel.addMenuItem(name, priceText, categoryId, "", station)
                                    },
                                    onDeleteMenuItem = posViewModel::deleteMenuItem,
                                    onSelectTable = posViewModel::selectDraftTable,
                                    onGoToStep = posViewModel::goToOrderStep,
                                    onSubmitPaymentChoice = { choice ->
                                        posViewModel.submitDraftOrder(
                                            snapshot = data,
                                            paymentChoice = choice,
                                            onSuccessNavigateToKot = { activeTab = CafeTab.KOT }
                                        )
                                    }
                                )
                                CafeTab.FLOOR -> FloorScreen(
                                    snapshot = data,
                                    onAddTable = { zone -> posViewModel.addTable(data, zone) },
                                    onRenameTable = posViewModel::renameTable,
                                    onDeleteTable = { tableId -> posViewModel.deleteTable(data, tableId) },
                                    onGenerateFinalBill = { tableId ->
                                        val table = data.tables.firstOrNull { it.id == tableId }
                                        val items = data.orderItems.filter { it.tableId == tableId }
                                        if (table != null && printerSettings.deviceStation == DeviceStationRole.COUNTER && items.isNotEmpty()) {
                                            posViewModel.selectTable(tableId)
                                            posViewModel.pickNextSher(data)
                                            val sher = posViewModel.currentSher.value
                                            val dateStr = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date())
                                            val timeStr = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
                                            coroutineScope.launch {
                                                val res = printerManager.printFinalBillSilently(
                                                    tableName = table.name,
                                                    items = items,
                                                    paperSize = data.meta.paperSize,
                                                    sher = sher,
                                                    dateStr = dateStr,
                                                    timeStr = timeStr
                                                )
                                                val message = res.fold(
                                                    onSuccess = { "Final Bill sent silently (${table.name})" },
                                                    onFailure = { "Print failed: ${it.localizedMessage ?: "Check printer"}" }
                                                )
                                                val actionRes = snackbarHostState.showSnackbar(
                                                    message = message,
                                                    actionLabel = "View Slip"
                                                )
                                                if (actionRes == SnackbarResult.ActionPerformed) {
                                                    posViewModel.openFinalBillPreview(data, tableId)
                                                }
                                            }
                                        } else {
                                            posViewModel.openFinalBillPreview(data, tableId)
                                        }
                                    },
                                    onViewBillSlip = { tableId -> posViewModel.openFinalBillPreview(data, tableId) },
                                    onSettleAndClear = { tableId, mode -> posViewModel.settleAndClearTable(data, tableId, mode) },
                                    onStartOrderForTable = { tableId ->
                                        posViewModel.selectDraftTable(tableId)
                                        posViewModel.goToOrderStep(1)
                                        activeTab = CafeTab.ORDER
                                    }
                                )
                                CafeTab.KOT -> KotDisplayScreen(
                                    kotLogs = data.kotLogs,
                                    paperSize = data.meta.paperSize,
                                    onToggleKotServed = posViewModel::setKotServed,
                                    onDeleteKot = { kot -> posViewModel.deleteKot(data, kot) }
                                )
                                CafeTab.SHIFT -> ShiftStockScreen(
                                    snapshot = data,
                                    onCloseShift = { posViewModel.closeCurrentShift(data) },
                                    onAddStock = posViewModel::addStockItem,
                                    onSaveDirectStockQty = posViewModel::saveDirectStockQty,
                                    onStepStock = posViewModel::stepStock,
                                    onCustomizeStock = posViewModel::customizeStockItem,
                                    onDeleteStock = posViewModel::deleteStockItem,
                                    onAddSop = posViewModel::addSopItem,
                                    onToggleSop = posViewModel::toggleSopCompleted,
                                    onDeleteSop = posViewModel::deleteSopItem,
                                    onLockCounter = posViewModel::lockCounter
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (billDialogOpen && snapshot != null) {
        val activeTable = snapshot.tables.firstOrNull { it.id == selectedTableId }
            ?: snapshot.tables.firstOrNull()
            ?: CafeTable(id = "i-1", name = "I-01", zone = "I")
        val tableItems = snapshot.orderItems.filter { it.tableId == activeTable.id }
        ThermalReceiptDialog(
            table = activeTable,
            orderItems = tableItems,
            paperSize = snapshot.meta.paperSize,
            currentSher = currentSher,
            onNextSher = { posViewModel.pickNextSher(snapshot) },
            onDismiss = posViewModel::closeBillDialog
        )
    }

    if (addSherDialogOpen) {
        AddSherDialog(
            onSave = posViewModel::addCustomSher,
            onDismiss = posViewModel::closeAddSherDialog
        )
    }

    if (printerSettingsOpen) {
        PrinterSettingsDialog(
            settings = printerSettings,
            paperSize = snapshot?.meta?.paperSize ?: "80mm",
            printerManager = printerManager,
            onDismiss = { printerSettingsOpen = false }
        )
    }
}

@Composable
private fun CafeTopHeader(
    sherCount: Int,
    paperSize: String,
    stationRole: DeviceStationRole,
    onOpenPrinterSettings: () -> Unit,
    onAddSher: () -> Unit,
    onTogglePaperSize: () -> Unit,
    onLock: () -> Unit
) {
    Surface(
        color = MidnightSlate,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, SubtleBorderTeal)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(id = R.drawable.cafe_ghazal_logo),
                    contentDescription = stringResource(id = R.string.cd_cafe_logo),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, GhazalGold.copy(alpha = 0.6f), CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("CAFE GHAZAL", style = MaterialTheme.typography.titleMedium, color = GhazalGoldBright)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("PIN", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
                        }
                    }
                    Text(
                        text = "Rhaen Basera • $sherCount Rekhta Shers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                val roleAccent = when (stationRole) {
                    DeviceStationRole.COUNTER -> SkyPaidBlue
                    DeviceStationRole.KITCHEN -> KitchenOrange
                    DeviceStationRole.OFF -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(roleAccent.copy(alpha = 0.16f))
                        .border(1.dp, roleAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenPrinterSettings)
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                        .testTag("station_role_header_pill")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(roleAccent)
                        )
                        Text(
                            text = if (stationRole == DeviceStationRole.OFF) "AUTO OFF" else stationRole.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = roleAccent
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedCardTeal)
                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(10.dp))
                        .clickable(onClick = onTogglePaperSize)
                        .padding(horizontal = 7.dp, vertical = 7.dp)
                        .testTag("paper_size_toggle_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Print, contentDescription = stringResource(id = R.string.cd_paper_size), tint = GhazalGold, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(paperSize, style = MaterialTheme.typography.labelSmall)
                    }
                }

                IconButton(
                    onClick = onLock,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElevatedCardTeal)
                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(10.dp))
                        .testTag("lock_counter_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = stringResource(id = R.string.cd_lock_counter), tint = GhazalGold, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
