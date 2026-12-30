package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CafePosSnapshot
import com.example.data.CafeTable
import com.example.data.MenuItem
import com.example.data.OrderLineItem
import com.example.ui.theme.AmberRunning
import com.example.ui.theme.AmberRunningContainer
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SkyPaidContainer
import com.example.ui.theme.SubtleBorderTeal
import com.example.viewmodel.CafePosViewModel

@Composable
fun CounterPosScreen(
    snapshot: CafePosSnapshot,
    selectedTableId: String,
    selectedCategoryId: String,
    searchQuery: String,
    paymentMode: String,
    cashTendered: String,
    viewModel: CafePosViewModel
) {
    val selectedTable = snapshot.tables.firstOrNull { it.id == selectedTableId }
        ?: snapshot.tables.firstOrNull()
        ?: CafeTable(id = "i-1", name = "I-01", zone = "I")

    val activeOrderItems = remember(snapshot.orderItems, selectedTable.id) {
        snapshot.orderItems.filter { it.tableId == selectedTable.id }
    }
    val activeTotal = activeOrderItems.sumOf { it.price * it.qty }
    val activeQty = activeOrderItems.sumOf { it.qty }

    var customizeTarget by remember { mutableStateOf<MenuItem?>(null) }
    var editItemTarget by remember { mutableStateOf<MenuItem?>(null) }
    var shiftModalOpen by remember { mutableStateOf(false) }
    var newItemModalOpen by remember { mutableStateOf(false) }
    var editMetaModalOpen by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 860.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(0.95f).fillMaxHeight()) {
                    FloorZonesPane(
                        snapshot = snapshot,
                        selectedTableId = selectedTable.id,
                        onSelectTable = { viewModel.selectTable(it) },
                        onMarkVacant = { viewModel.markTableVacant(snapshot, it) },
                        onAddTable = { zone -> viewModel.addTable(snapshot, zone) },
                        onRenameTable = { id, newName -> viewModel.renameTable(id, newName) },
                        onDeleteTable = { id -> viewModel.deleteTable(snapshot, id) }
                    )
                }
                Box(modifier = Modifier.weight(1.45f).fillMaxHeight()) {
                    MenuCatalogPane(
                        snapshot = snapshot,
                        selectedCategoryId = selectedCategoryId,
                        searchQuery = searchQuery,
                        onCategorySelect = viewModel::selectCategory,
                        onSearchChange = viewModel::updateSearchQuery,
                        onAddItem = { viewModel.addItemToOrder(snapshot, it) },
                        onCustomize = { customizeTarget = it },
                        onEditItem = { editItemTarget = it },
                        onOpenNewItem = { newItemModalOpen = true },
                        onOpenEditMeta = { editMetaModalOpen = true }
                    )
                }
                Box(modifier = Modifier.weight(1.15f).fillMaxHeight()) {
                    ActiveOrderPane(
                        selectedTable = selectedTable,
                        activeOrderItems = activeOrderItems,
                        activeTotal = activeTotal,
                        activeQty = activeQty,
                        paymentMode = paymentMode,
                        cashTendered = cashTendered,
                        onShiftTable = { shiftModalOpen = true },
                        onUpdateQty = viewModel::updateOrderQty,
                        onSendToKds = { viewModel.sendToKds(snapshot) },
                        onSelectPaymentMode = viewModel::selectPaymentMode,
                        onCashChange = viewModel::updateCashTendered,
                        onSettle = { viewModel.settleOrder(snapshot) },
                        onOpenBill = { viewModel.openBillPreview(snapshot) }
                    )
                }
            }
        } else {
            // Compact Phone Layout: Crisp 3-segment switcher (Floor / Menu / Order) + Active Table Strip
            var activePane by remember { mutableIntStateOf(1) } // Start on Menu for fast punching

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Active Table & Quick Switcher Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MidnightSlate)
                        .border(1.dp, GhazalGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { activePane = 0 }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        selectedTable.status == "occupied" && selectedTable.paid -> SkyPaidBlue
                                        selectedTable.status == "occupied" -> AmberRunning
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = selectedTable.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = GhazalGoldBright
                            )
                            Text(
                                text = "${selectedTable.zone} • ${if (selectedTable.paid) "Paid & Seated" else if (selectedTable.status == "occupied") "Running Tab" else "Vacant"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (activeTotal > 0) GhazalGold else ElevatedCardTeal,
                            modifier = Modifier
                                .clickable { activePane = 2 }
                                .testTag("compact_order_badge")
                        ) {
                            Text(
                                text = "₹$activeTotal ($activeQty)",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFont,
                                color = if (activeTotal > 0) OnGhazalGold else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3-Segment Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MidnightSlate)
                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val occupiedCount = snapshot.tables.count { it.status == "occupied" }
                    listOf(
                        "Floor ($occupiedCount/${snapshot.tables.size})",
                        "Menu (${snapshot.menuItems.size})",
                        "Bill • ₹$activeTotal"
                    ).forEachIndexed { idx, label ->
                        val selected = activePane == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) GhazalGold else Color.Transparent)
                                .clickable { activePane = idx }
                                .padding(vertical = 10.dp)
                                .testTag("pos_segment_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) OnGhazalGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (activePane) {
                        0 -> FloorZonesPane(
                            snapshot = snapshot,
                            selectedTableId = selectedTable.id,
                            onSelectTable = {
                                viewModel.selectTable(it)
                                activePane = 1
                            },
                            onMarkVacant = { viewModel.markTableVacant(snapshot, it) },
                            onAddTable = { zone -> viewModel.addTable(snapshot, zone) },
                            onRenameTable = { id, newName -> viewModel.renameTable(id, newName) },
                            onDeleteTable = { id -> viewModel.deleteTable(snapshot, id) }
                        )
                        1 -> MenuCatalogPane(
                            snapshot = snapshot,
                            selectedCategoryId = selectedCategoryId,
                            searchQuery = searchQuery,
                            onCategorySelect = viewModel::selectCategory,
                            onSearchChange = viewModel::updateSearchQuery,
                            onAddItem = { viewModel.addItemToOrder(snapshot, it) },
                            onCustomize = { customizeTarget = it },
                            onEditItem = { editItemTarget = it },
                            onOpenNewItem = { newItemModalOpen = true },
                            onOpenEditMeta = { editMetaModalOpen = true }
                        )
                        else -> ActiveOrderPane(
                            selectedTable = selectedTable,
                            activeOrderItems = activeOrderItems,
                            activeTotal = activeTotal,
                            activeQty = activeQty,
                            paymentMode = paymentMode,
                            cashTendered = cashTendered,
                            onShiftTable = { shiftModalOpen = true },
                            onUpdateQty = viewModel::updateOrderQty,
                            onSendToKds = { viewModel.sendToKds(snapshot) },
                            onSelectPaymentMode = viewModel::selectPaymentMode,
                            onCashChange = viewModel::updateCashTendered,
                            onSettle = { viewModel.settleOrder(snapshot) },
                            onOpenBill = { viewModel.openBillPreview(snapshot) }
                        )
                    }
                }
            }
        }
    }

    customizeTarget?.let { item ->
        CustomizeItemDialog(
            item = item,
            savedItemOptions = snapshot.itemCustomOptions,
            onAddOptionToItem = { label, priceText ->
                viewModel.addCustomOptionToMenuItem(item.name, label, priceText)
            },
            onConfirm = { mods, note, addonTotal ->
                viewModel.addItemToOrder(snapshot, item, mods, note, addonTotal)
                customizeTarget = null
            },
            onDismiss = { customizeTarget = null }
        )
    }

    if (shiftModalOpen) {
        ShiftTableDialog(
            sourceTable = selectedTable,
            tables = snapshot.tables,
            onSelectTarget = { targetId ->
                viewModel.shiftTable(snapshot, targetId)
                shiftModalOpen = false
            },
            onDismiss = { shiftModalOpen = false }
        )
    }

    if (newItemModalOpen) {
        AddMenuItemDialog(
            categories = snapshot.categories,
            onSave = viewModel::addMenuItem,
            onDismiss = { newItemModalOpen = false }
        )
    }

    editItemTarget?.let { item ->
        AddMenuItemDialog(
            categories = snapshot.categories,
            existingItem = item,
            onSave = { name, price, catId, note ->
                viewModel.updateMenuItem(item.id, name, price, catId, note)
            },
            onDelete = { viewModel.deleteMenuItem(item.id) },
            onDismiss = { editItemTarget = null }
        )
    }

    if (editMetaModalOpen) {
        EditCategoriesAndModifiersDialog(
            categories = snapshot.categories,
            modifiers = snapshot.meta.modifiers,
            onAddCategory = viewModel::addCategory,
            onDeleteCategory = viewModel::deleteCategory,
            onAddModifier = { tag -> viewModel.addModifierTag(snapshot.meta.modifiers, tag) },
            onRemoveModifier = { tag -> viewModel.removeModifierTag(snapshot.meta.modifiers, tag) },
            onDismiss = { editMetaModalOpen = false }
        )
    }
}

@Composable
private fun FloorZonesPane(
    snapshot: CafePosSnapshot,
    selectedTableId: String,
    onSelectTable: (String) -> Unit,
    onMarkVacant: (String) -> Unit,
    onAddTable: (String) -> Unit,
    onRenameTable: (String, String) -> Unit,
    onDeleteTable: (String) -> Unit
) {
    var editTables by remember { mutableStateOf(false) }
    var editingTableId by remember { mutableStateOf<String?>(null) }
    var tempTableName by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tables (I • OS • O)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = GhazalGoldBright
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (editTables) EmeraldMint else ElevatedCardTeal)
                        .border(
                            1.dp,
                            if (editTables) EmeraldMint else SubtleBorderTeal,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            editTables = !editTables
                            editingTableId = null
                            tempTableName = ""
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("toggle_edit_tables_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (editTables) Icons.Rounded.Check else Icons.Rounded.Edit,
                        contentDescription = if (editTables) "Done editing tables" else "Edit or add table",
                        tint = if (editTables) DeepTealObsidian else GhazalGoldBright,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (editTables) "Done" else "Edit / Add Table",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (editTables) DeepTealObsidian else GhazalGoldBright
                    )
                }
            }

            listOf(
                "I" to "Inside (I)",
                "OS" to "OS (OS)",
                "O" to "Outside (O)"
            ).forEach { (zone, label) ->
                val zoneTables = snapshot.tables.filter { it.zone == zone }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$label (${zoneTables.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GhazalGold.copy(alpha = 0.16f))
                                .border(1.dp, GhazalGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                .clickable { onAddTable(zone) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("add_table_zone_$zone"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add table to $zone",
                                tint = GhazalGoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Add $zone",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = GhazalGoldBright
                            )
                        }
                    }

                    zoneTables.chunked(2).forEach { rowTables ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowTables.forEach { table ->
                                val items = snapshot.orderItems.filter { it.tableId == table.id }
                                val itemCount = items.sumOf { it.qty }
                                val total = items.sumOf { it.price * it.qty }
                                val hasReady = items.any { it.status == "ready" }
                                TableCard(
                                    table = table,
                                    itemCount = itemCount,
                                    total = total,
                                    hasReady = hasReady,
                                    isSelected = table.id == selectedTableId,
                                    editMode = editTables,
                                    isEditingName = editingTableId == table.id,
                                    tempTableName = if (editingTableId == table.id) tempTableName else table.name,
                                    onTempNameChange = { tempTableName = it.take(30) },
                                    onStartRename = {
                                        editingTableId = table.id
                                        tempTableName = table.name
                                    },
                                    onConfirmRename = {
                                        if (tempTableName.isNotBlank()) {
                                            onRenameTable(table.id, tempTableName)
                                        }
                                        editingTableId = null
                                        tempTableName = ""
                                    },
                                    onDelete = {
                                        if (editingTableId == table.id) {
                                            editingTableId = null
                                            tempTableName = ""
                                        }
                                        onDeleteTable(table.id)
                                    },
                                    onSelect = { onSelectTable(table.id) },
                                    onMarkVacant = { onMarkVacant(table.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowTables.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Legend
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepTealObsidian)
                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LegendRow(AmberRunning, "Yellow: Order chal raha hai (Unpaid)")
                LegendRow(SkyPaidBlue, "Blue: Counter par Paid • Guest baithe hain")
            }
        }
    }
}

@Composable
private fun TableCard(
    table: CafeTable,
    itemCount: Long,
    total: Long,
    hasReady: Boolean,
    isSelected: Boolean,
    editMode: Boolean,
    isEditingName: Boolean,
    tempTableName: String,
    onTempNameChange: (String) -> Unit,
    onStartRename: () -> Unit,
    onConfirmRename: () -> Unit,
    onDelete: () -> Unit,
    onSelect: () -> Unit,
    onMarkVacant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected && !editMode -> GhazalGold.copy(alpha = 0.16f)
        table.status == "occupied" && table.paid -> SkyPaidContainer
        table.status == "occupied" || itemCount > 0L -> AmberRunningContainer
        else -> DeepTealObsidian
    }
    val borderColor = when {
        isSelected && !editMode -> GhazalGold
        table.status == "occupied" && table.paid -> SkyPaidBlue.copy(alpha = 0.6f)
        table.status == "occupied" || itemCount > 0L -> AmberRunning.copy(alpha = 0.6f)
        else -> SubtleBorderTeal
    }
    val statusText = when {
        table.status == "occupied" && table.paid -> "Paid • Seated"
        table.status == "occupied" || itemCount > 0L -> "Running Tab"
        else -> "Vacant"
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (isSelected && !editMode) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = !editMode, onClick = onSelect)
            .padding(10.dp)
            .testTag("table_card_${table.id}")
    ) {
        if (editMode && isEditingName) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = tempTableName,
                    onValueChange = onTempNameChange,
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_table_name_input_${table.id}"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(10.dp),
                    textStyle = MaterialTheme.typography.titleSmall
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(EmeraldMint)
                        .clickable(onClick = onConfirmRename)
                        .testTag("save_table_name_${table.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Save table name",
                        tint = DeepTealObsidian,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = table.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected && !editMode) GhazalGoldBright else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (editMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElevatedCardTeal)
                                .clickable(onClick = onStartRename)
                                .testTag("rename_table_${table.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Rename ${table.name}",
                                tint = GhazalGoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(RoseCrimson.copy(alpha = 0.18f))
                                .clickable(onClick = onDelete)
                                .testTag("delete_table_${table.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete ${table.name}",
                                tint = RoseCrimson,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (hasReady) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldMint)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "READY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTealObsidian,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (itemCount > 0L) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(RoseCrimson.copy(alpha = 0.22f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$itemCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFont,
                                    color = RoseCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (total > 0L) {
                Text("₹$total", style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFont, color = GhazalGoldBright)
            }
        }
        if (!editMode && table.status == "occupied") {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ElevatedCardTeal)
                    .clickable(onClick = onMarkVacant)
                    .padding(vertical = 6.dp)
                    .testTag("mark_vacant_${table.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text("Mark Vacant", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
            }
        }
    }
}

@Composable
private fun LegendRow(dotColor: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MenuCatalogPane(
    snapshot: CafePosSnapshot,
    selectedCategoryId: String,
    searchQuery: String,
    onCategorySelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddItem: (MenuItem) -> Unit,
    onCustomize: (MenuItem) -> Unit,
    onEditItem: (MenuItem) -> Unit,
    onOpenNewItem: () -> Unit,
    onOpenEditMeta: () -> Unit
) {
    val filteredMenu = remember(snapshot.menuItems, selectedCategoryId, searchQuery) {
        snapshot.menuItems.filter { item ->
            val catMatch = selectedCategoryId == "all" || item.categoryId == selectedCategoryId
            val queryMatch = searchQuery.isBlank() || item.name.contains(searchQuery, ignoreCase = true)
            catMatch && queryMatch
        }
    }

    Card(
        modifier = Modifier
            .fillMaxSize()
            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search coffee, tea, toast...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("menu_search_input"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                IconButton(
                    onClick = onOpenNewItem,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GhazalGold)
                        .testTag("add_menu_item_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add new menu item", tint = OnGhazalGold)
                }
                IconButton(
                    onClick = onOpenEditMeta,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElevatedCardTeal)
                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                        .testTag("edit_categories_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit categories and tags", tint = GhazalGold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == "all",
                        onClick = { onCategorySelect("all") },
                        label = { Text("All (${snapshot.menuItems.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GhazalGold,
                            selectedLabelColor = OnGhazalGold
                        )
                    )
                }
                items(snapshot.categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { onCategorySelect(cat.id) },
                        label = { Text(cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GhazalGold,
                            selectedLabelColor = OnGhazalGold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredMenu, key = { it.id }) { item ->
                    val station = snapshot.categories.firstOrNull { it.id == item.categoryId }?.station ?: "Barista"
                    MenuItemCard(
                        item = item,
                        station = station,
                        onQuickAdd = { onAddItem(item) },
                        onCustomize = { onCustomize(item) },
                        onEdit = { onEditItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItem,
    station: String,
    onQuickAdd: () -> Unit,
    onCustomize: () -> Unit,
    onEdit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DeepTealObsidian)
            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(16.dp))
            .clickable(onClick = onCustomize)
            .padding(14.dp)
            .testTag("menu_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (item.note.isNotBlank()) {
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Text(
                text = "₹${item.price}",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFont,
                color = GhazalGoldBright
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = SubtleBorderTeal.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElevatedCardTeal
            ) {
                Text(
                    text = station,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedCardTeal)
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("edit_menu_item_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${item.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElevatedCardTeal)
                        .clickable(onClick = onCustomize)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("customize_${item.id}")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = GhazalGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Customize", style = MaterialTheme.typography.labelMedium, color = GhazalGoldBright)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GhazalGold)
                        .clickable(onClick = onQuickAdd)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("quick_add_${item.id}")
                ) {
                    Text("+1", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = OnGhazalGold)
                }
            }
        }
    }
}

@Composable
private fun ActiveOrderPane(
    selectedTable: CafeTable,
    activeOrderItems: List<OrderLineItem>,
    activeTotal: Long,
    activeQty: Long,
    paymentMode: String,
    cashTendered: String,
    onShiftTable: () -> Unit,
    onUpdateQty: (OrderLineItem, Long) -> Unit,
    onSendToKds: () -> Unit,
    onSelectPaymentMode: (String) -> Unit,
    onCashChange: (String) -> Unit,
    onSettle: () -> Unit,
    onOpenBill: () -> Unit
) {
    val cashLong = cashTendered.toLongOrNull() ?: 0L
    val changeReturn = if (cashLong >= activeTotal && activeTotal > 0L) cashLong - activeTotal else 0L

    Card(
        modifier = Modifier
            .fillMaxSize()
            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(selectedTable.name, style = MaterialTheme.typography.titleLarge, color = GhazalGoldBright)
                        if (selectedTable.paid) {
                            Surface(shape = RoundedCornerShape(12.dp), color = SkyPaidContainer) {
                                Text(
                                    text = "PAID • SEATED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyPaidBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text("Zone: ${selectedTable.zone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                OutlinedButton(
                    onClick = onShiftTable,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("shift_table_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = GhazalGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Shift", color = GhazalGoldBright)
                }
            }

            HorizontalDivider(color = SubtleBorderTeal)

            if (activeOrderItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Coffee,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Table chunein aur menu se item tap karein",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeOrderItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (item.status == "ready") EmeraldMint.copy(alpha = 0.2f) else ElevatedCardTeal
                                    ) {
                                        Text(
                                            text = item.status.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.status == "ready") EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (item.modifiers.isNotEmpty()) {
                                    Text(
                                        text = "[${item.modifiers.joinToString(", ")}]",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GhazalGold
                                    )
                                }
                                Text(
                                    text = "₹${item.price} × ${item.qty} = ₹${item.price * item.qty}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFont,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { onUpdateQty(item, -1L) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ElevatedCardTeal)
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease qty", modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "${item.qty}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = JetBrainsMonoFont,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = { onUpdateQty(item, 1L) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ElevatedCardTeal)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase qty", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onSendToKds,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("send_kds_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Send to Barista / Kitchen (Keep Tab Open)", color = GhazalGoldBright)
            }

            // Total Payable Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DeepTealObsidian)
                    .border(1.dp, GhazalGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Payable", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Items: ${activeOrderItems.size} • Qty: $activeQty", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = "₹$activeTotal",
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = JetBrainsMonoFont,
                    color = GhazalGoldBright
                )
            }

            // Payment Mode Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("UPI", "Cash").forEach { mode ->
                    val selected = paymentMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) GhazalGold else DeepTealObsidian)
                            .border(1.dp, if (selected) GhazalGold else SubtleBorderTeal, RoundedCornerShape(12.dp))
                            .clickable { onSelectPaymentMode(mode) }
                            .padding(vertical = 11.dp)
                            .testTag("payment_mode_$mode"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) OnGhazalGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (paymentMode == "Cash") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DeepTealObsidian)
                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = cashTendered,
                        onValueChange = onCashChange,
                        label = { Text("Cash Diya (₹)") },
                        placeholder = { Text("e.g. 500") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = posInputColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(100, 200, 500, 2000).forEach { note ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ElevatedCardTeal)
                                    .clickable { onCashChange(note.toString()) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("₹$note", style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMonoFont)
                            }
                        }
                    }
                    if (cashLong >= activeTotal && activeTotal > 0L) {
                        HorizontalDivider(color = SubtleBorderTeal)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Return Change:", style = MaterialTheme.typography.titleSmall, color = EmeraldMint)
                            Text("₹$changeReturn", style = MaterialTheme.typography.titleMedium, fontFamily = JetBrainsMonoFont, color = EmeraldMint)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSettle,
                    modifier = Modifier
                        .weight(1.7f)
                        .height(52.dp)
                        .testTag("settle_order_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = DeepTealObsidian)
                ) {
                    Text("Settle ($paymentMode)", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onOpenBill,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("open_bill_preview_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold)
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bill", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
