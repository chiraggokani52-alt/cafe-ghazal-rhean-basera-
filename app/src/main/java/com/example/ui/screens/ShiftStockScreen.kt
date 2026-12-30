package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.CafePosSnapshot
import com.example.data.STOCK_UNITS
import com.example.data.SopItem
import com.example.data.StockItem
import com.example.data.formatStockQty
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SubtleBorderTeal

@Composable
fun ShiftStockScreen(
    snapshot: CafePosSnapshot,
    onCloseShift: () -> Unit,
    onAddStock: (name: String, qty: String, unit: String, step: String, minAlert: String) -> Unit,
    onSaveDirectStockQty: (stockId: String, qtyText: String) -> Unit,
    onStepStock: (stock: StockItem, direction: Int) -> Unit,
    onCustomizeStock: (stockId: String, name: String, qty: String, unit: String, step: String, minAlert: String) -> Unit,
    onDeleteStock: (String) -> Unit,
    onAddSop: (type: String, text: String) -> Unit,
    onToggleSop: (SopItem) -> Unit,
    onDeleteSop: (String) -> Unit,
    onLockCounter: () -> Unit
) {
    var quickQtyId by remember { mutableStateOf<String?>(null) }
    var quickQtyVal by remember { mutableStateOf("") }
    var customizingItem by remember { mutableStateOf<StockItem?>(null) }
    var newStockName by remember { mutableStateOf("") }
    var newStockQty by remember { mutableStateOf("") }
    var newStockUnit by remember { mutableStateOf("pkt") }
    var newStockStep by remember { mutableStateOf("0.5") }
    var newStockMinAlert by remember { mutableStateOf("1") }

    var editingSops by remember { mutableStateOf(false) }
    var newSopType by remember { mutableStateOf("Opening") }
    var newSopText by remember { mutableStateOf("") }
    var unpaidWarningNames by remember { mutableStateOf<String?>(null) }
    var confirmCloseShiftOpen by remember { mutableStateOf(false) }

    val totalRevenue = snapshot.meta.upiSales + snapshot.meta.cashSales

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. MANUAL SHIFT LEDGER & CLOSED HISTORY
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSlate)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldContainer)
                                    .border(1.dp, EmeraldMint.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "MANUAL SHIFT • NO 12 AM AUTO-RESET",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldMint
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${snapshot.meta.shiftId} (Active)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GhazalGoldBright
                            )
                            Text(
                                text = "Started: ${snapshot.meta.shiftOpenedAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Collection",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "₹$totalRevenue",
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.ExtraBold,
                                color = GhazalGoldBright
                            )
                        }
                    }

                    // UPI vs CASH vs BILLS BREAKDOWN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text("UPI", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹${snapshot.meta.upiSales}",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = SkyPaidBlue
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text("Cash", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹${snapshot.meta.cashSales}",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldMint
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text("Bills", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${snapshot.meta.billsCount}",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // MANUAL CLOSE BUTTON
                    Button(
                        onClick = {
                            val occupiedTables = snapshot.tables.filter { table ->
                                table.status == "occupied" || snapshot.orderItems.any { it.tableId == table.id }
                            }
                            if (occupiedTables.isNotEmpty()) {
                                unpaidWarningNames = occupiedTables.joinToString(", ") { it.name }
                            } else {
                                confirmCloseShiftOpen = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("close_shift_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseCrimson,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Close Shift Manually & Start Next Shift",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // PREVIOUS CLOSED SHIFTS LOG
                    if (snapshot.closedShifts.isNotEmpty()) {
                        HorizontalDivider(color = SubtleBorderTeal)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Previous Closed Shifts",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            snapshot.closedShifts.forEach { record ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DeepTealObsidian)
                                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("closed_shift_${record.shiftId}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = record.shiftId,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${record.openedAt} → ${record.closedAt}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "₹${record.total}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFont,
                                            fontWeight = FontWeight.Bold,
                                            color = GhazalGoldBright
                                        )
                                        Text(
                                            text = "UPI ₹${record.upi} • Cash ₹${record.cash}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. CAFE GHAZAL • CUSTOM STOCK
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSlate)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Cafe Ghazal • Custom Stock",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GhazalGoldBright
                        )
                        Text(
                            text = "Qty par tap karke direct number likhein, ya ⚙️ se har item ki unit aur step customize karein",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    snapshot.stockItems.forEach { stock ->
                        val isLow = stock.lowStock
                        val isQuickEditing = quickQtyId == stock.id
                        val stepLabel = formatStockQty(stock.step)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isLow) RoseContainer else DeepTealObsidian)
                                .border(
                                    1.dp,
                                    if (isLow) RoseCrimson.copy(alpha = 0.45f) else SubtleBorderTeal,
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("stock_row_${stock.id}"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ElevatedCardTeal)
                                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(8.dp))
                                        .clickable { customizingItem = stock }
                                        .testTag("customize_stock_${stock.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Customize ${stock.name}",
                                        tint = GhazalGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = stock.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isLow) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(RoseCrimson.copy(alpha = 0.22f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "LOW",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = RoseCrimson
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "Step: ±$stepLabel ${stock.unit} • Alert ≤ ${formatStockQty(stock.minAlert)} ${stock.unit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isQuickEditing) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = quickQtyVal,
                                        onValueChange = { input ->
                                            val cleaned = input.filter { it.isDigit() || it == '.' }
                                            if (cleaned.count { it == '.' } <= 1) {
                                                quickQtyVal = cleaned.take(8)
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        suffix = { Text(stock.unit, style = MaterialTheme.typography.labelSmall) },
                                        textStyle = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMonoFont,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("stock_qty_input_${stock.id}"),
                                        colors = posInputColors(),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Button(
                                        onClick = {
                                            onSaveDirectStockQty(stock.id, quickQtyVal)
                                            quickQtyId = null
                                            quickQtyVal = ""
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldMint,
                                            contentColor = DeepTealObsidian
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("save_stock_qty_${stock.id}")
                                    ) {
                                        Text("Save", fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = {
                                            quickQtyId = null
                                            quickQtyVal = ""
                                        }
                                    ) {
                                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ElevatedCardTeal)
                                            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(10.dp))
                                            .clickable { onStepStock(stock, -1) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("stock_minus_${stock.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "-$stepLabel",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = RoseCrimson
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .widthIn(min = 84.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(GhazalGold.copy(alpha = 0.16f))
                                            .border(1.dp, GhazalGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                            .clickable {
                                                quickQtyId = stock.id
                                                quickQtyVal = formatStockQty(stock.qty)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("stock_qty_tap_${stock.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stock.displayQty,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = JetBrainsMonoFont,
                                            fontWeight = FontWeight.Bold,
                                            color = GhazalGoldBright
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ElevatedCardTeal)
                                            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(10.dp))
                                            .clickable { onStepStock(stock, 1) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("stock_plus_${stock.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "+$stepLabel",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldMint
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // NAYA CUSTOM ITEM ADD FORM
                    HorizontalDivider(color = SubtleBorderTeal)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "+ Add New Custom Stock Item",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = newStockName,
                            onValueChange = { newStockName = it.take(100) },
                            placeholder = { Text("Item Name", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("new_stock_name_input"),
                            colors = posInputColors(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newStockQty,
                                onValueChange = { input ->
                                    val cleaned = input.filter { it.isDigit() || it == '.' }
                                    if (cleaned.count { it == '.' } <= 1) newStockQty = cleaned.take(8)
                                },
                                label = { Text("Qty") },
                                placeholder = { Text("3", style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("new_stock_qty_input"),
                                colors = posInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = newStockStep,
                                onValueChange = { input ->
                                    val cleaned = input.filter { it.isDigit() || it == '.' }
                                    if (cleaned.count { it == '.' } <= 1) newStockStep = cleaned.take(8)
                                },
                                label = { Text("Step") },
                                placeholder = { Text("0.5", style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("new_stock_step_input"),
                                colors = posInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = newStockMinAlert,
                                onValueChange = { input ->
                                    val cleaned = input.filter { it.isDigit() || it == '.' }
                                    if (cleaned.count { it == '.' } <= 1) newStockMinAlert = cleaned.take(8)
                                },
                                label = { Text("Alert ≤") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("new_stock_alert_input"),
                                colors = posInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(STOCK_UNITS) { unitKey ->
                                FilterChip(
                                    selected = newStockUnit == unitKey,
                                    onClick = { newStockUnit = unitKey },
                                    label = { Text(unitKey, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GhazalGold,
                                        selectedLabelColor = OnGhazalGold
                                    ),
                                    modifier = Modifier.testTag("stock_unit_$unitKey")
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (newStockName.isNotBlank() && newStockQty.isNotBlank()) {
                                    onAddStock(newStockName, newStockQty, newStockUnit, newStockStep, newStockMinAlert)
                                    newStockName = ""
                                    newStockQty = ""
                                    newStockUnit = "pkt"
                                    newStockStep = "0.5"
                                    newStockMinAlert = "1"
                                }
                            },
                            enabled = newStockName.isNotBlank() && newStockQty.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("add_stock_submit_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GhazalGold,
                                contentColor = OnGhazalGold
                            )
                        ) {
                            Text("+ Add", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. OPENING & CLOSING SOPS
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Opening & Closing SOPs", style = MaterialTheme.typography.titleLarge, color = GhazalGoldBright)
                        OutlinedButton(
                            onClick = { editingSops = !editingSops },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("edit_sops_button")
                        ) {
                            Text(if (editingSops) "Done" else "Edit SOPs", color = GhazalGoldBright)
                        }
                    }

                    if (editingSops) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = newSopType == "Opening", onClick = { newSopType = "Opening" }, label = { Text("Opening") })
                            FilterChip(selected = newSopType == "Closing", onClick = { newSopType = "Closing" }, label = { Text("Closing") })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newSopText,
                                onValueChange = { newSopText = it.take(240) },
                                placeholder = { Text("Naya checklist task...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = posInputColors(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Button(
                                onClick = {
                                    if (newSopText.isNotBlank()) {
                                        onAddSop(newSopType, newSopText)
                                        newSopText = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Add")
                            }
                        }
                    }

                    snapshot.sops.forEach { sop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                                .clickable { onToggleSop(sop) }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("sop_row_${sop.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = sop.completed,
                                onCheckedChange = { onToggleSop(sop) },
                                colors = CheckboxDefaults.colors(checkedColor = GhazalGold, checkmarkColor = OnGhazalGold)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sop.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = GhazalGold)
                                Text(
                                    text = sop.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (sop.completed) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (sop.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (editingSops) {
                                IconButton(onClick = { onDeleteSop(sop.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete SOP", tint = RoseCrimson, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. STAFF PIN & OFFLINE STORAGE CARD
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Staff PIN Protected POS", style = MaterialTheme.typography.titleSmall, color = GhazalGoldBright)
                        Text(
                            text = "Offline-first local storage • PIN protected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onLockCounter,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("shift_lock_counter_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GhazalGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lock POS", color = GhazalGoldBright)
                    }
                }
            }
        }
    }

    customizingItem?.let { item ->
        CustomizeStockItemDialog(
            item = item,
            onSave = { name, qty, unit, step, minAlert ->
                onCustomizeStock(item.id, name, qty, unit, step, minAlert)
                customizingItem = null
            },
            onDelete = {
                if (quickQtyId == item.id) quickQtyId = null
                onDeleteStock(item.id)
                customizingItem = null
            },
            onDismiss = { customizingItem = null }
        )
    }

    unpaidWarningNames?.let { names ->
        AlertDialog(
            onDismissRequest = { unpaidWarningNames = null },
            containerColor = MidnightSlate,
            title = {
                Text(
                    text = "Tables Still Occupied",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoseCrimson
                )
            },
            text = {
                Text(
                    text = "Abhi $names occupied hai! Pehle sab tables clear karein phir shift close karein.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = { unpaidWarningNames = null },
                    colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold)
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (confirmCloseShiftOpen) {
        AlertDialog(
            onDismissRequest = { confirmCloseShiftOpen = false },
            containerColor = MidnightSlate,
            title = {
                Text(
                    text = "Close ${snapshot.meta.shiftId}?",
                    style = MaterialTheme.typography.titleMedium,
                    color = GhazalGoldBright
                )
            },
            text = {
                Text(
                    text = "Kya aap abhi ka Shift band karna chahte hain?\n\nTotal: ₹$totalRevenue (UPI: ₹${snapshot.meta.upiSales} | Cash: ₹${snapshot.meta.cashSales})\n\nConfirm karne par aaj ka hisab save hokar naya Shift 0 se shuru hoga.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmCloseShiftOpen = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmCloseShiftOpen = false
                        onCloseShift()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseCrimson, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_close_shift_button")
                ) {
                    Text("Close Shift")
                }
            }
        )
    }
}

@Composable
private fun CustomizeStockItemDialog(
    item: StockItem,
    onSave: (name: String, qty: String, unit: String, step: String, minAlert: String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var qty by remember(item.id) { mutableStateOf(formatStockQty(item.qty)) }
    var unit by remember(item.id) { mutableStateOf(item.unit) }
    var step by remember(item.id) { mutableStateOf(formatStockQty(item.step)) }
    var minAlert by remember(item.id) { mutableStateOf(formatStockQty(item.minAlert)) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Customize Stock Item",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GhazalGoldBright
                    )
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_stock_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete stock item",
                            tint = RoseCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", color = RoseCrimson, style = MaterialTheme.typography.labelMedium)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customize_stock_name_input"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { input ->
                            val cleaned = input.filter { it.isDigit() || it == '.' }
                            if (cleaned.count { it == '.' } <= 1) qty = cleaned.take(8)
                        },
                        label = { Text("Current Qty") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customize_stock_qty_input"),
                        colors = posInputColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = step,
                        onValueChange = { input ->
                            val cleaned = input.filter { it.isDigit() || it == '.' }
                            if (cleaned.count { it == '.' } <= 1) step = cleaned.take(8)
                        },
                        label = { Text("Button Step (+/-)") },
                        placeholder = { Text("0.5 ya 1") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customize_stock_step_input"),
                        colors = posInputColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = minAlert,
                    onValueChange = { input ->
                        val cleaned = input.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) minAlert = cleaned.take(8)
                    },
                    label = { Text("Low Stock Alert ≤") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customize_stock_alert_input"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Unit (pkt / btl / gm / ltr)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(STOCK_UNITS) { unitKey ->
                            FilterChip(
                                selected = unit == unitKey,
                                onClick = { unit = unitKey },
                                label = { Text(unitKey, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GhazalGold,
                                    selectedLabelColor = OnGhazalGold
                                ),
                                modifier = Modifier.testTag("customize_unit_$unitKey")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, qty, unit, step, minAlert)
                            }
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("save_customize_stock_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GhazalGold,
                            contentColor = OnGhazalGold
                        )
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
