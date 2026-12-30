package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CafePosSnapshot
import com.example.data.CafeTable
import com.example.data.OrderLineItem
import com.example.data.ZONE_CONFIG
import com.example.ui.theme.AmberRunning
import com.example.ui.theme.AmberRunningContainer
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SubtleBorderTeal

@Composable
fun FloorScreen(
    snapshot: CafePosSnapshot,
    onAddTable: (zone: String) -> Unit,
    onRenameTable: (tableId: String, newName: String) -> Unit,
    onDeleteTable: (tableId: String) -> Unit,
    onGenerateFinalBill: (tableId: String) -> Unit,
    onViewBillSlip: (tableId: String) -> Unit,
    onSettleAndClear: (tableId: String, paymentMode: String) -> Unit,
    onStartOrderForTable: (tableId: String) -> Unit
) {
    var editTables by remember { mutableStateOf(false) }
    var editingTableId by remember { mutableStateOf<String?>(null) }
    var tempTableName by remember { mutableStateOf("") }
    var activeSummaryTableId by remember { mutableStateOf<String?>(null) }

    val runningAmberCount = remember(snapshot.tables, snapshot.orderItems, snapshot.kotLogs) {
        snapshot.tables.count { t ->
            val items = snapshot.orderItems.filter { it.tableId == t.id }
            val kots = snapshot.kotLogs.filter { it.tableId == t.id }
            val isOccupied = t.status == "occupied" || items.isNotEmpty()
            val allKotsServed = kots.isNotEmpty() && kots.all { it.served }
            val isFullyPaid = items.isNotEmpty() && items.all { it.paid }
            isOccupied && !allKotsServed && !isFullyPaid
        }
    }
    val runningEmeraldCount = remember(snapshot.tables, snapshot.orderItems, snapshot.kotLogs) {
        snapshot.tables.count { t ->
            val items = snapshot.orderItems.filter { it.tableId == t.id }
            val kots = snapshot.kotLogs.filter { it.tableId == t.id }
            val isOccupied = t.status == "occupied" || items.isNotEmpty()
            val allKotsServed = kots.isNotEmpty() && kots.all { it.served }
            val isFullyPaid = items.isNotEmpty() && items.all { it.paid }
            isOccupied && (allKotsServed || isFullyPaid)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Edit Tables Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Floor View (I • OS • O)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GhazalGoldBright
                )
                Text(
                    text = "Tap a running table for Final Bill & Settle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("floor_edit_tables_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (editTables) Icons.Rounded.Check else Icons.Rounded.Edit,
                    contentDescription = if (editTables) "Done editing tables" else "Edit tables",
                    tint = if (editTables) DeepTealObsidian else GhazalGoldBright,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (editTables) "Done" else "Edit Tables",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (editTables) DeepTealObsidian else GhazalGoldBright
                )
            }
        }

        // Color Legend Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LegendPill(
                label = "Vacant (${(snapshot.tables.size - runningAmberCount - runningEmeraldCount).coerceAtLeast(0)})",
                bg = MidnightSlate,
                dotColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LegendPill(
                label = "Pending ($runningAmberCount)",
                bg = AmberRunningContainer,
                dotColor = AmberRunning
            )
            LegendPill(
                label = "Served/Paid ($runningEmeraldCount)",
                bg = EmeraldContainer,
                dotColor = EmeraldMint
            )
        }

        // Exact Zone Loop: Inside (I) -> OS (OS) -> Outside (O)
        ZONE_CONFIG.forEach { (zone, label) ->
            val zoneTables = snapshot.tables.filter { it.zone == zone }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$label (${zoneTables.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (editTables) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GhazalGold.copy(alpha = 0.16f))
                                .border(1.dp, GhazalGold.copy(alpha = 0.38f), RoundedCornerShape(8.dp))
                                .clickable { onAddTable(zone) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("floor_add_table_$zone"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add $zone table", tint = GhazalGoldBright, modifier = Modifier.size(14.dp))
                            Text("Add $zone", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GhazalGoldBright)
                        }
                    }
                }

                zoneTables.chunked(3).forEach { rowTables ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTables.forEach { table ->
                            val tItems = snapshot.orderItems.filter { it.tableId == table.id }
                            val tKots = snapshot.kotLogs.filter { it.tableId == table.id }
                            val isOccupied = table.status == "occupied" || tItems.isNotEmpty()
                            val unpaidAmt = tItems.filter { !it.paid }.sumOf { it.price * it.qty }
                            val totalAmt = tItems.sumOf { it.price * it.qty }
                            val isFullyPaid = isOccupied && tItems.isNotEmpty() && unpaidAmt == 0L
                            val allKotsServed = isOccupied && tKots.isNotEmpty() && tKots.all { it.served }
                            val isEmerald = isFullyPaid || allKotsServed

                            val bg = when {
                                isEmerald -> EmeraldContainer
                                isOccupied -> AmberRunningContainer
                                else -> MidnightSlate
                            }
                            val borderCol = when {
                                isEmerald -> EmeraldMint.copy(alpha = 0.65f)
                                isOccupied -> AmberRunning.copy(alpha = 0.65f)
                                else -> SubtleBorderTeal
                            }
                            val accentCol = when {
                                isEmerald -> EmeraldMint
                                isOccupied -> AmberRunning
                                else -> IvoryCream
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .border(1.2.dp, borderCol, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !editTables) {
                                        if (isOccupied) {
                                            activeSummaryTableId = table.id
                                        } else {
                                            onStartOrderForTable(table.id)
                                        }
                                    }
                                    .padding(10.dp)
                                    .testTag("floor_table_${table.name}"),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (editTables && editingTableId == table.id) {
                                    OutlinedTextField(
                                        value = tempTableName,
                                        onValueChange = { tempTableName = it.take(16) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GhazalGold,
                                            unfocusedBorderColor = SubtleBorderTeal,
                                            focusedContainerColor = DeepTealObsidian,
                                            unfocusedContainerColor = DeepTealObsidian
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = {
                                                onRenameTable(table.id, tempTableName)
                                                editingTableId = null
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Save name", tint = EmeraldMint, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { editingTableId = null },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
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
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accentCol,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (editTables) {
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        editingTableId = table.id
                                                        tempTableName = table.name
                                                    },
                                                    modifier = Modifier.size(26.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Edit, contentDescription = "Rename ${table.name}", tint = GhazalGoldBright, modifier = Modifier.size(13.dp))
                                                }
                                                IconButton(
                                                    onClick = { onDeleteTable(table.id) },
                                                    modifier = Modifier.size(26.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete ${table.name}", tint = RoseCrimson, modifier = Modifier.size(13.dp))
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = when {
                                            allKotsServed && isFullyPaid -> "Served • Paid ₹$totalAmt"
                                            allKotsServed && unpaidAmt > 0L -> "Served • Due ₹$unpaidAmt"
                                            allKotsServed -> "Served ✓"
                                            isFullyPaid -> "Paid • ₹$totalAmt"
                                            isOccupied -> "Unpaid ₹$unpaidAmt"
                                            else -> "Vacant"
                                        },
                                        fontSize = 10.sp,
                                        fontFamily = JetBrainsMonoFont,
                                        color = accentCol.copy(alpha = 0.9f),
                                        maxLines = 1
                                    )
                                    if (tItems.isNotEmpty()) {
                                        Text(
                                            text = "${tItems.size} item${if (tItems.size == 1) "" else "s"}",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - rowTables.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    val summaryTable = activeSummaryTableId?.let { id -> snapshot.tables.firstOrNull { it.id == id } }
    if (summaryTable != null) {
        val tableItems = snapshot.orderItems.filter { it.tableId == summaryTable.id }
        RunningTableSummaryDialog(
            table = summaryTable,
            items = tableItems,
            onGenerateBill = {
                activeSummaryTableId = null
                onGenerateFinalBill(summaryTable.id)
            },
            onViewBillSlip = {
                activeSummaryTableId = null
                onViewBillSlip(summaryTable.id)
            },
            onSettleUpiAndClear = {
                activeSummaryTableId = null
                onSettleAndClear(summaryTable.id, "UPI")
            },
            onSettleCashAndClear = {
                activeSummaryTableId = null
                onSettleAndClear(summaryTable.id, "Cash")
            },
            onAddMoreItems = {
                activeSummaryTableId = null
                onStartOrderForTable(summaryTable.id)
            },
            onDismiss = { activeSummaryTableId = null }
        )
    }
}

@Composable
private fun LegendPill(label: String, bg: Color, dotColor: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, dotColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(dotColor)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = IvoryCream
        )
    }
}

@Composable
private fun RunningTableSummaryDialog(
    table: CafeTable,
    items: List<OrderLineItem>,
    onGenerateBill: () -> Unit,
    onViewBillSlip: () -> Unit,
    onSettleUpiAndClear: () -> Unit,
    onSettleCashAndClear: () -> Unit,
    onAddMoreItems: () -> Unit,
    onDismiss: () -> Unit
) {
    val totalAmount = items.sumOf { it.price * it.qty }
    val paidAmount = items.filter { it.paid }.sumOf { it.price * it.qty }
    val unpaidAmount = items.filter { !it.paid }.sumOf { it.price * it.qty }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp)
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Table ${table.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = GhazalGoldBright
                        )
                        Text(
                            text = if (unpaidAmount > 0L) "Running • Unpaid ₹$unpaidAmount" else "Running • Fully Paid",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (unpaidAmount > 0L) AmberRunning else EmeraldMint
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close table summary", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                HorizontalDivider(color = SubtleBorderTeal)

                if (items.isEmpty()) {
                    Text(
                        text = "No active line items on this table.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DeepTealObsidian)
                                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${item.qty}× ${item.name}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IvoryCream
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (item.paid) EmeraldContainer else AmberRunningContainer)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (item.paid) "PAID" else "UNPAID",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (item.paid) EmeraldMint else AmberRunning
                                            )
                                        }
                                        if (item.served) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(EmeraldContainer)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "SERVED",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldMint
                                                )
                                            }
                                        }
                                    }
                                    if (item.modifiers.isNotEmpty()) {
                                        Text(
                                            text = "[${item.modifiers.joinToString(", ")}]",
                                            fontSize = 11.sp,
                                            color = GhazalGoldBright
                                        )
                                    }
                                }
                                Text(
                                    text = "₹${item.price * item.qty}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = IvoryCream
                                )
                            }
                        }
                    }
                }

                // Totals Breakdown
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DeepTealObsidian)
                        .border(1.dp, GhazalGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Bill", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$totalAmount", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, color = IvoryCream)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Paid", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$paidAmount", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, color = EmeraldMint)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Balance Due", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "₹$unpaidAmount",
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unpaidAmount > 0L) AmberRunning else EmeraldMint
                        )
                    }
                }

                // Generate & Print Final Bill (+ optional View Slip preview)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onGenerateBill,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("generate_final_bill_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold)
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate & Print Bill", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = onViewBillSlip,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("view_bill_slip_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("View Slip", fontSize = 12.sp, color = GhazalGoldBright)
                    }
                }

                // Settle & Clear Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSettleUpiAndClear,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settle_upi_clear_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyPaidBlue, contentColor = DeepTealObsidian)
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("UPI & Clear", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = onSettleCashAndClear,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settle_cash_clear_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = DeepTealObsidian)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cash & Clear", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                OutlinedButton(
                    onClick = onAddMoreItems,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = GhazalGoldBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add-on Order for ${table.name}", color = GhazalGoldBright)
                }
            }
        }
    }
}
