package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.BUILTIN_REKHTA_SHERS
import com.example.data.CafePosSnapshot
import com.example.data.CafeRepository
import com.example.data.CustomizationOption
import com.example.data.DraftOrderItem
import com.example.data.KotLog
import com.example.data.MenuItem
import com.example.data.OrderLineItem
import com.example.data.RekhtaSher
import com.example.data.SopItem
import com.example.data.StockItem
import com.example.data.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class CafePosViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    val posState: StateFlow<UiState<CafePosSnapshot>> = repository.observeCafePos()
        .map<CafePosSnapshot, UiState<CafePosSnapshot>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing Cafe Ghazal POS", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load Cafe Ghazal data"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _selectedTableId = MutableStateFlow("i-1")
    val selectedTableId: StateFlow<String> = _selectedTableId.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow("all")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _paymentMode = MutableStateFlow("UPI")
    val paymentMode: StateFlow<String> = _paymentMode.asStateFlow()

    private val _cashTendered = MutableStateFlow("")
    val cashTendered: StateFlow<String> = _cashTendered.asStateFlow()

    private val _isLocked = MutableStateFlow(true)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _billDialogOpen = MutableStateFlow(false)
    val billDialogOpen: StateFlow<Boolean> = _billDialogOpen.asStateFlow()

    private val _addSherDialogOpen = MutableStateFlow(false)
    val addSherDialogOpen: StateFlow<Boolean> = _addSherDialogOpen.asStateFlow()

    private val _usedSherIndices = mutableSetOf<Int>()
    private val _currentSher = MutableStateFlow(BUILTIN_REKHTA_SHERS.first())
    val currentSher: StateFlow<RekhtaSher> = _currentSher.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Strict 4-step order flow state
    private val _orderStep = MutableStateFlow(1)
    val orderStep: StateFlow<Int> = _orderStep.asStateFlow()

    private val _draftItems = MutableStateFlow<List<DraftOrderItem>>(emptyList())
    val draftItems: StateFlow<List<DraftOrderItem>> = _draftItems.asStateFlow()

    private val _selectedDraftTableId = MutableStateFlow<String?>(null)
    val selectedDraftTableId: StateFlow<String?> = _selectedDraftTableId.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialDataSeeded().onFailure { err ->
                showToast(err.localizedMessage ?: "Could not initialize cafe data")
            }
        }
    }

    fun selectTable(tableId: String) {
        _selectedTableId.value = tableId
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectPaymentMode(mode: String) {
        _paymentMode.value = mode
    }

    fun updateCashTendered(value: String) {
        _cashTendered.value = value.filter { it.isDigit() }.take(7)
    }

    fun lockCounter() {
        _isLocked.value = true
    }

    fun unlockCounter(pin: String): Boolean {
        return if (pin == STAFF_PIN) {
            _isLocked.value = false
            true
        } else {
            false
        }
    }

    fun openAddSherDialog() {
        _addSherDialogOpen.value = true
    }

    fun closeAddSherDialog() {
        _addSherDialogOpen.value = false
    }

    fun closeBillDialog() {
        _billDialogOpen.value = false
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun combinedShers(snapshot: CafePosSnapshot): List<RekhtaSher> {
        val custom = snapshot.customShers.map {
            RekhtaSher(text = it.text, poet = it.poet, isCustom = true, customId = it.id)
        }
        return custom + BUILTIN_REKHTA_SHERS
    }

    fun pickNextSher(snapshot: CafePosSnapshot) {
        val pool = combinedShers(snapshot)
        if (pool.isEmpty()) return
        var available = pool.indices.filter { it !in _usedSherIndices }
        if (available.isEmpty()) {
            _usedSherIndices.clear()
            available = pool.indices.toList()
        }
        val chosenIdx = available.random()
        _usedSherIndices.add(chosenIdx)
        _currentSher.value = pool[chosenIdx]
    }

    fun openBillPreview(snapshot: CafePosSnapshot) {
        pickNextSher(snapshot)
        _billDialogOpen.value = true
    }

    fun openFinalBillPreview(snapshot: CafePosSnapshot, tableId: String) {
        _selectedTableId.value = tableId
        pickNextSher(snapshot)
        _billDialogOpen.value = true
    }

    // --- STREAMLINED 3-STEP ORDER FLOW (Immediate Customization on Tap) ---

    fun addConfirmedDraftItem(
        menuItem: MenuItem,
        station: String,
        selectedOptions: List<CustomizationOption>,
        customNote: String,
        isNoneSelected: Boolean
    ) {
        val normalizedStation = when (station.uppercase()) {
            "BOTH" -> "BOTH"
            "KITCHEN" -> "KITCHEN"
            else -> "BAR"
        }
        val entry = DraftOrderItem(
            draftId = "draft-${UUID.randomUUID().toString().take(8)}",
            menuItem = menuItem,
            station = normalizedStation,
            selectedOptions = if (isNoneSelected) emptyList() else selectedOptions,
            customNote = if (isNoneSelected) "" else customNote.trim().take(120),
            isNoneSelected = isNoneSelected
        )
        _draftItems.value = _draftItems.value + entry
    }

    fun updateConfirmedDraftItem(
        draftId: String,
        selectedOptions: List<CustomizationOption>,
        customNote: String,
        isNoneSelected: Boolean
    ) {
        _draftItems.value = _draftItems.value.map { item ->
            if (item.draftId != draftId) return@map item
            item.copy(
                selectedOptions = if (isNoneSelected) emptyList() else selectedOptions,
                customNote = if (isNoneSelected) "" else customNote.trim().take(120),
                isNoneSelected = isNoneSelected
            )
        }
    }

    fun removeLastDraftItemForMenu(menuItemId: String) {
        val list = _draftItems.value
        val idx = list.indexOfLast { it.menuItem.id == menuItemId }
        if (idx >= 0) {
            val next = list.toMutableList().apply { removeAt(idx) }
            _draftItems.value = next
            if (next.isEmpty() && _orderStep.value > 1) {
                _orderStep.value = 1
            }
        }
    }

    fun removeDraftItem(draftId: String) {
        val next = _draftItems.value.filterNot { it.draftId == draftId }
        _draftItems.value = next
        if (next.isEmpty() && _orderStep.value > 1) {
            _orderStep.value = 1
        }
    }

    fun clearDraft() {
        _draftItems.value = emptyList()
        _selectedDraftTableId.value = null
        _orderStep.value = 1
    }

    fun selectDraftTable(tableId: String) {
        _selectedDraftTableId.value = tableId
    }

    fun goToOrderStep(step: Int) {
        val target = step.coerceIn(1, 3)
        val items = _draftItems.value
        if (target >= 2 && items.isEmpty()) {
            showToast("Pehle kam se kam 1 menu item confirm karke add karein")
            return
        }
        if (target == 3 && _selectedDraftTableId.value == null) {
            showToast("Pehle table select karein")
            return
        }
        _orderStep.value = target
    }

    fun submitDraftOrder(
        snapshot: CafePosSnapshot,
        paymentChoice: String, // "UPI", "Cash", "PAY_LATER"
        onSuccessNavigateToKot: () -> Unit
    ) {
        val tableId = _selectedDraftTableId.value ?: return
        val table = snapshot.tables.firstOrNull { it.id == tableId } ?: return
        val draft = _draftItems.value
        if (draft.isEmpty()) return
        val existingTableItems = snapshot.orderItems.filter { it.tableId == table.id }
        val isAddon = existingTableItems.isNotEmpty()

        viewModelScope.launch {
            repository.submitDraftOrder(
                table = table,
                existingTableItems = existingTableItems,
                draftItems = draft,
                paymentChoice = paymentChoice,
                currentMeta = snapshot.meta
            ).onSuccess { kotNumbers ->
                val addonLabel = if (isAddon) " (ADD-ON)" else ""
                val modeLabel = when (paymentChoice) {
                    "UPI" -> "UPI Paid"
                    "Cash" -> "Cash Paid"
                    else -> "Pay Later"
                }
                showToast("${table.name}$addonLabel • $modeLabel → ${kotNumbers.joinToString(", ")}")
                _draftItems.value = emptyList()
                _selectedDraftTableId.value = null
                _orderStep.value = 1
                onSuccessNavigateToKot()
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to send KOT")
            }
        }
    }

    fun settleAndClearTable(
        snapshot: CafePosSnapshot,
        tableId: String,
        paymentMode: String // "UPI" or "Cash"
    ) {
        val table = snapshot.tables.firstOrNull { it.id == tableId } ?: return
        val tableItems = snapshot.orderItems.filter { it.tableId == table.id }
        viewModelScope.launch {
            repository.settleAndClearTable(
                table = table,
                tableItems = tableItems,
                paymentMode = paymentMode,
                currentMeta = snapshot.meta
            ).onSuccess { unpaidSettled ->
                val msg = if (unpaidSettled > 0L) {
                    "${table.name} settled ₹$unpaidSettled ($paymentMode) & cleared! KOTs removed."
                } else {
                    "${table.name} cleared! KOTs removed from active board."
                }
                showToast(msg)
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to settle & clear table")
            }
        }
    }

    fun addItemToOrder(
        snapshot: CafePosSnapshot,
        menuItem: MenuItem,
        selectedMods: List<String> = emptyList(),
        extraNote: String = "",
        addonPrice: Long = 0L
    ) {
        val tableId = snapshot.tables.firstOrNull { it.id == _selectedTableId.value }?.id
            ?: snapshot.tables.firstOrNull()?.id
            ?: return
        val category = snapshot.categories.firstOrNull { it.id == menuItem.categoryId }
        val station = category?.station ?: "Barista"
        val allMods = (selectedMods + listOfNotNull(extraNote.trim().takeIf { it.isNotEmpty() }))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val modKey = allMods.sorted().joinToString("|")
        val targetUnitPrice = (menuItem.price + addonPrice.coerceAtLeast(0L)).coerceIn(0L, 100000L)

        val existingMatch = snapshot.orderItems.firstOrNull {
            it.tableId == tableId &&
                it.menuItemId == menuItem.id &&
                it.price == targetUnitPrice &&
                it.status == "pending" &&
                it.modifiers.sorted().joinToString("|") == modKey
        }

        viewModelScope.launch {
            repository.addItemToOrder(
                tableId = tableId,
                menuItem = menuItem,
                station = station,
                modifiers = allMods,
                existingPendingMatch = existingMatch,
                addonPrice = addonPrice
            ).onFailure { showToast(it.localizedMessage ?: "Failed to add item") }
        }
    }

    fun updateOrderQty(item: OrderLineItem, delta: Long) {
        viewModelScope.launch {
            repository.updateOrderQty(item, delta)
                .onFailure { showToast(it.localizedMessage ?: "Failed to update quantity") }
        }
    }

    fun sendToKds(snapshot: CafePosSnapshot) {
        val table = snapshot.tables.firstOrNull { it.id == _selectedTableId.value } ?: return
        val items = snapshot.orderItems.filter { it.tableId == table.id }
        if (items.isEmpty()) {
            showToast("Pehle order mein item add karein")
            return
        }
        viewModelScope.launch {
            repository.sendTableOrderToKot(table = table, tableItems = items, paymentMode = "OPEN TAB")
                .onSuccess { kotNumbers ->
                    if (kotNumbers.isEmpty()) {
                        showToast("${table.name} ke sab items pehle hi KOT par bheje ja chuke hain!")
                    } else {
                        showToast("${table.name} KOT generated: ${kotNumbers.joinToString(", ")}")
                    }
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to generate KOT") }
        }
    }

    fun settleOrder(snapshot: CafePosSnapshot) {
        val table = snapshot.tables.firstOrNull { it.id == _selectedTableId.value } ?: return
        val items = snapshot.orderItems.filter { it.tableId == table.id }
        if (items.isEmpty()) {
            showToast("Bill settle karne ke liye item add karein")
            return
        }
        val activeTotal = items.sumOf { it.price * it.qty }
        val mode = _paymentMode.value
        val tendered = _cashTendered.value.toLongOrNull()
        if (mode == "Cash" && tendered != null && tendered < activeTotal) {
            showToast("Cash received total bill se kam hai!")
            return
        }

        viewModelScope.launch {
            repository.settleTableOrder(
                table = table,
                tableItems = items,
                activeTotal = activeTotal,
                paymentMode = mode,
                currentMeta = snapshot.meta
            ).onSuccess {
                _cashTendered.value = ""
                pickNextSher(snapshot)
                _billDialogOpen.value = true
                showToast("${table.name} Paid ($mode)! Table abhi Occupied hai jab tak guest baithe hain.")
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to settle bill")
            }
        }
    }

    fun markTableVacant(snapshot: CafePosSnapshot, tableId: String) {
        viewModelScope.launch {
            repository.markTableVacant(tableId)
                .onSuccess { showToast("Table ab Vacant (Free) ho gayi hai.") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to mark vacant") }
        }
    }

    fun shiftTable(snapshot: CafePosSnapshot, targetTableId: String) {
        val source = snapshot.tables.firstOrNull { it.id == _selectedTableId.value } ?: return
        val target = snapshot.tables.firstOrNull { it.id == targetTableId } ?: return
        if (source.id == target.id) return
        viewModelScope.launch {
            repository.shiftTable(source, target)
                .onSuccess {
                    _selectedTableId.value = target.id
                    showToast("Table aur running order ${target.name} par shift ho gaya!")
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to shift table") }
        }
    }

    fun addTable(snapshot: CafePosSnapshot, zone: String) {
        viewModelScope.launch {
            repository.addTable(zone, snapshot.tables)
                .onSuccess { added -> showToast("Naya table ${added.name} add ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to add table") }
        }
    }

    fun renameTable(tableId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) {
            showToast("Table ka naam khali nahi ho sakta")
            return
        }
        viewModelScope.launch {
            repository.renameTable(tableId, clean)
                .onSuccess { showToast("Table ka naam '$clean' update ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to rename table") }
        }
    }

    fun deleteTable(snapshot: CafePosSnapshot, tableId: String) {
        if (snapshot.tables.size <= 1) {
            showToast("Kam se kam ek table hona zaroori hai")
            return
        }
        val target = snapshot.tables.firstOrNull { it.id == tableId } ?: return
        viewModelScope.launch {
            repository.deleteTable(tableId)
                .onSuccess {
                    if (_selectedTableId.value == tableId) {
                        val fallback = snapshot.tables.firstOrNull { it.id != tableId }
                        if (fallback != null) _selectedTableId.value = fallback.id
                    }
                    showToast("Table ${target.name} delete ho gaya")
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete table") }
        }
    }

    fun cancelItem(item: OrderLineItem, reason: String) {
        viewModelScope.launch {
            repository.cancelOrderItem(item.id)
                .onSuccess { showToast("Cancelled: ${item.name} ($reason)") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to cancel item") }
        }
    }

    fun addMenuItem(name: String, priceText: String, categoryId: String, note: String, station: String = "") {
        val price = priceText.toLongOrNull()
        if (name.trim().isEmpty() || price == null || price < 0) {
            showToast("Name aur valid Price zaroori hai")
            return
        }
        viewModelScope.launch {
            repository.addMenuItem(name, price, categoryId, note, station)
                .onSuccess { showToast("'${name.trim()}' menu mein add ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to add menu item") }
        }
    }

    fun updateMenuItem(menuItemId: String, name: String, priceText: String, categoryId: String, note: String) {
        val price = priceText.toLongOrNull()
        if (name.trim().isEmpty() || price == null || price < 0) {
            showToast("Name aur valid Price zaroori hai")
            return
        }
        viewModelScope.launch {
            repository.updateMenuItem(menuItemId, name, price, categoryId, note)
                .onSuccess { showToast("Menu item update ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to update menu item") }
        }
    }

    fun deleteMenuItem(menuItemId: String) {
        viewModelScope.launch {
            repository.deleteMenuItem(menuItemId)
                .onSuccess {
                    val nextDraft = _draftItems.value.filterNot { it.menuItem.id == menuItemId }
                    _draftItems.value = nextDraft
                    if (nextDraft.isEmpty() && _orderStep.value > 1) {
                        _orderStep.value = 1
                    }
                    showToast("Menu item permanently deleted")
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete menu item") }
        }
    }

    fun addCategory(name: String, station: String) {
        if (name.trim().isEmpty()) return
        viewModelScope.launch {
            repository.addCategory(name, station)
                .onSuccess { showToast("Category add ho gayi!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to add category") }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategory(categoryId)
                .onFailure { showToast(it.localizedMessage ?: "Failed to remove category") }
        }
    }

    fun addModifierTag(currentModifiers: List<String>, tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.updateModifiers(currentModifiers + clean)
                .onFailure { showToast(it.localizedMessage ?: "Failed to save tag") }
        }
    }

    fun removeModifierTag(currentModifiers: List<String>, tag: String) {
        viewModelScope.launch {
            repository.updateModifiers(currentModifiers.filterNot { it == tag })
                .onFailure { showToast(it.localizedMessage ?: "Failed to remove tag") }
        }
    }

    fun addCustomOptionToMenuItem(
        menuItemName: String,
        label: String,
        priceText: String,
        currentOptions: List<CustomizationOption> = emptyList()
    ) {
        val cleanLabel = label.trim()
        if (cleanLabel.isEmpty()) return
        val price = priceText.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        viewModelScope.launch {
            repository.addCustomOptionToMenuItem(menuItemName, cleanLabel, price, currentOptions)
                .onSuccess { showToast("'$cleanLabel' option $menuItemName mein save ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to add option") }
        }
    }

    fun saveCustomRulesForMenuItem(
        menuItemName: String,
        updatedOptions: List<CustomizationOption>,
        successMessage: String
    ) {
        viewModelScope.launch {
            repository.saveCustomRulesForMenuItem(menuItemName, updatedOptions)
                .onSuccess { showToast(successMessage) }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save custom options") }
        }
    }

    fun setKotServed(kot: KotLog, served: Boolean) {
        viewModelScope.launch {
            repository.setKotServed(kot.id, kot.tableId, served)
                .onSuccess {
                    if (served) {
                        showToast("${kot.kotNumber} (${kot.tableName}) marked Served ✓")
                    } else {
                        showToast("${kot.kotNumber} (${kot.tableName}) moved back to Pending")
                    }
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to update KOT status") }
        }
    }

    fun deleteKot(snapshot: CafePosSnapshot, kot: KotLog) {
        val tableItems = snapshot.orderItems.filter { it.tableId == kot.tableId }
        viewModelScope.launch {
            repository.deleteKotAndSync(kot = kot, tableOrderItems = tableItems)
                .onSuccess { deducted ->
                    val msg = if (deducted > 0L) {
                        "${kot.kotNumber} deleted • ₹$deducted adjusted from ${kot.paymentMode}"
                    } else {
                        "${kot.kotNumber} (${kot.tableName}) deleted"
                    }
                    showToast(msg)
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete KOT") }
        }
    }

    fun togglePaperSize(currentSize: String) {
        val next = if (currentSize == "80mm") "58mm" else "80mm"
        viewModelScope.launch {
            repository.updatePaperSize(next)
                .onSuccess { showToast("Thermal Roll size set to $next") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to switch paper size") }
        }
    }

    fun resetDailyLedger() {
        viewModelScope.launch {
            repository.resetDailyLedger()
                .onSuccess { showToast("Daily shift ledger reset ho gaya") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to reset ledger") }
        }
    }

    fun closeCurrentShift(snapshot: CafePosSnapshot) {
        val occupiedTables = snapshot.tables.filter { table ->
            table.status == "occupied" || snapshot.orderItems.any { it.tableId == table.id }
        }
        if (occupiedTables.isNotEmpty()) {
            val names = occupiedTables.joinToString(", ") { it.name }
            showToast("Abhi $names occupied hai! Pehle sab tables clear karein phir shift close karein.")
            return
        }
        viewModelScope.launch {
            repository.closeCurrentShift(
                currentMeta = snapshot.meta,
                closedHistoryCount = snapshot.closedShifts.size
            ).onSuccess { nextShiftId ->
                showToast("Shift close ho gaya! $nextShiftId ab ₹0 se shuru hua hai.")
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to close shift")
            }
        }
    }

    fun addStockItem(name: String, qtyText: String, unit: String, stepText: String, minAlertText: String) {
        val cleanName = name.trim()
        val parsedQty = qtyText.trim().toDoubleOrNull()
        if (cleanName.isEmpty() || parsedQty == null || parsedQty < 0.0) {
            showToast("Item naam aur valid quantity zaroori hai")
            return
        }
        val parsedStep = stepText.trim().toDoubleOrNull()?.coerceAtLeast(0.01) ?: 1.0
        val parsedAlert = minAlertText.trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.0
        viewModelScope.launch {
            repository.addStockItem(cleanName, parsedQty, unit, parsedStep, parsedAlert)
                .onSuccess { showToast("Stock item '$cleanName' add ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to add stock") }
        }
    }

    fun saveDirectStockQty(stockId: String, qtyText: String) {
        val parsed = qtyText.trim().toDoubleOrNull()
        if (parsed == null || parsed < 0.0) {
            showToast("Valid quantity likhein (e.g. 2.5)")
            return
        }
        viewModelScope.launch {
            repository.updateStockQty(stockId, parsed)
                .onFailure { showToast(it.localizedMessage ?: "Failed to update stock") }
        }
    }

    fun stepStock(stock: StockItem, direction: Int) {
        val stepVal = if (stock.step > 0.0) stock.step else 1.0
        val nextQty = (stock.qty + direction * stepVal).coerceAtLeast(0.0)
        viewModelScope.launch {
            repository.updateStockQty(stock.id, nextQty)
                .onFailure { showToast(it.localizedMessage ?: "Failed to update stock") }
        }
    }

    fun customizeStockItem(
        stockId: String,
        name: String,
        qtyText: String,
        unit: String,
        stepText: String,
        minAlertText: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            showToast("Item naam khali nahi ho sakta")
            return
        }
        val parsedQty = qtyText.trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val parsedStep = stepText.trim().toDoubleOrNull()?.coerceAtLeast(0.01) ?: 1.0
        val parsedAlert = minAlertText.trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        viewModelScope.launch {
            repository.updateStockItem(stockId, cleanName, parsedQty, unit, parsedStep, parsedAlert)
                .onSuccess { showToast("Stock item '$cleanName' update ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to update stock item") }
        }
    }

    fun deleteStockItem(stockId: String) {
        viewModelScope.launch {
            repository.deleteStockItem(stockId)
                .onSuccess { showToast("Stock item delete ho gaya") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete stock") }
        }
    }

    fun addSopItem(type: String, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            repository.addSopItem(type, text)
                .onSuccess { showToast("SOP task add ho gaya!") }
                .onFailure { showToast(it.localizedMessage ?: "Failed to add SOP") }
        }
    }

    fun toggleSopCompleted(sop: SopItem) {
        viewModelScope.launch {
            repository.toggleSopCompleted(sop)
                .onFailure { showToast(it.localizedMessage ?: "Failed to update SOP") }
        }
    }

    fun deleteSopItem(sopId: String) {
        viewModelScope.launch {
            repository.deleteSopItem(sopId)
                .onFailure { showToast(it.localizedMessage ?: "Failed to delete SOP") }
        }
    }

    fun addCustomSher(text: String, poet: String) {
        val cleanText = text.trim()
        val cleanPoet = poet.trim()
        if (cleanText.length < 2 || cleanPoet.isEmpty()) {
            showToast("Sher aur Shayar ka naam dono likhein")
            return
        }
        viewModelScope.launch {
            repository.addCustomSher(cleanText, cleanPoet)
                .onSuccess {
                    _currentSher.value = RekhtaSher(text = cleanText, poet = cleanPoet, isCustom = true)
                    _addSherDialogOpen.value = false
                    showToast("Naya Rekhta Sher bill list mein save ho gaya!")
                }
                .onFailure { showToast(it.localizedMessage ?: "Failed to save sher") }
        }
    }

    companion object {
        private const val TAG = "CafePosVM"
        const val STAFF_PIN = "1928"

        fun provideFactory(repository: CafeRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CafePosViewModel(repository = repository)
            }
        }
    }
}
