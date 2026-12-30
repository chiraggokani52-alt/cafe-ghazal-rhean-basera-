package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class CafeRepository(
    private val dao: CafeDao
) {
    constructor(context: Context) : this(CafeDatabase.getInstance(context).cafeDao())

    suspend fun ensureInitialDataSeeded(): Result<Unit> = runCatching {
        dao.seedInitialDataIfEmpty(System.currentTimeMillis())
    }

    fun observeCafePos(): Flow<CafePosSnapshot> {
        val tablesFlow = dao.observeTables().map { list ->
            list.map {
                CafeTable(
                    id = it.id,
                    name = it.name,
                    zone = it.zone,
                    status = it.status,
                    paid = it.paid,
                    guestNote = it.guestNote,
                    sortOrder = it.sortOrder,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val ordersFlow = dao.observeOrderItems().map { list ->
            list.map {
                OrderLineItem(
                    id = it.id,
                    tableId = it.tableId,
                    menuItemId = it.menuItemId,
                    name = it.name,
                    price = it.price,
                    qty = it.qty,
                    station = it.station,
                    modifiers = it.modifiers,
                    status = it.status,
                    paid = it.paid,
                    served = it.served,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val categoriesFlow = dao.observeCategories().map { list ->
            list.map {
                MenuCategory(
                    id = it.id,
                    name = it.name,
                    station = it.station,
                    colorHex = it.colorHex,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val menuFlow = dao.observeMenuItems().map { list ->
            list.map {
                MenuItem(
                    id = it.id,
                    name = it.name,
                    price = it.price,
                    categoryId = it.categoryId,
                    note = it.note,
                    station = it.station,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val stockFlow = dao.observeStockItems().map { list ->
            list.map {
                StockItem(
                    id = it.id,
                    name = it.name,
                    qty = it.qty,
                    unit = it.unit,
                    step = it.step,
                    minAlert = it.minAlert,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val sopsFlow = dao.observeSops().map { list ->
            list.map {
                SopItem(
                    id = it.id,
                    type = it.type,
                    text = it.text,
                    completed = it.completed,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val shersFlow = dao.observeCustomShers().map { list ->
            list.map {
                CustomSher(
                    id = it.id,
                    text = it.text,
                    poet = it.poet,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
        }
        val closedShiftsFlow = dao.observeClosedShifts().map { list ->
            list.map {
                ClosedShiftRecord(
                    id = it.id,
                    shiftId = it.shiftId,
                    openedAt = it.openedAt,
                    closedAt = it.closedAt,
                    total = it.total,
                    upi = it.upi,
                    cash = it.cash,
                    billsCount = it.billsCount,
                    closedAtMillis = it.closedAtMillis
                )
            }
        }
        val customOptionsFlow = dao.observeMenuCustomOptions().map { list ->
            list.groupBy { it.menuItemName }.mapValues { (_, entries) ->
                entries.map { CustomizationOption(label = it.label, price = it.price) }
            }
        }
        val customRulesFlow = dao.observeItemCustomRules().map { list ->
            list.associate { it.menuItemName to decodeCustomRules(it.optionsJson) }
        }
        val kotLogsFlow = dao.observeKotLogs().map { list ->
            list.map {
                KotLog(
                    id = it.id,
                    kotNumber = it.kotNumber,
                    station = it.station,
                    tableId = it.tableId,
                    tableName = it.tableName,
                    items = decodeKotItems(it.itemsJson),
                    time = it.time,
                    paymentMode = it.paymentMode,
                    isAddon = it.isAddon,
                    served = it.served,
                    createdAtMillis = it.createdAtMillis
                )
            }
        }
        val metaFlow = dao.observeMeta().map { m ->
            if (m != null) {
                val safeOpenedAt = m.shiftOpenedAt.ifBlank {
                    formatShiftTimestamp(if (m.createdAt > 0L) m.createdAt else System.currentTimeMillis())
                }
                PosMetaConfig(
                    id = m.id,
                    shiftId = m.shiftId.ifBlank { "SHIFT-01" },
                    shiftOpenedAt = safeOpenedAt,
                    upiSales = m.upiSales,
                    cashSales = m.cashSales,
                    billsCount = m.billsCount,
                    paperSize = m.paperSize,
                    modifiers = m.modifiers,
                    seeded = m.seeded,
                    createdAt = m.createdAt,
                    updatedAt = m.updatedAt
                )
            } else {
                PosMetaConfig(shiftOpenedAt = formatShiftTimestamp())
            }
        }

        val part1 = combine(tablesFlow, ordersFlow, categoriesFlow, menuFlow) { t, o, c, m ->
            Quad(t, o, c, m)
        }
        val part2 = combine(stockFlow, sopsFlow, shersFlow, closedShiftsFlow) { st, sop, sh, cs ->
            Quad(st, sop, sh, cs)
        }
        val part3 = combine(customOptionsFlow, customRulesFlow, kotLogsFlow, metaFlow) { customOpts, customRules, kots, meta ->
            Quad(customOpts, customRules, kots, meta)
        }
        return combine(part1, part2, part3) { p1, p2, p3 ->
            CafePosSnapshot(
                tables = p1.a,
                orderItems = p1.b,
                categories = p1.c,
                menuItems = p1.d,
                stockItems = p2.a,
                sops = p2.b,
                customShers = p2.c,
                closedShifts = p2.d,
                kotLogs = p3.c,
                itemCustomOptions = p3.a,
                itemCustomRules = p3.b,
                meta = p3.d
            )
        }
    }

    // --- POS ORDER MUTATIONS ---

    suspend fun addItemToOrder(
        tableId: String,
        menuItem: MenuItem,
        station: String,
        modifiers: List<String>,
        existingPendingMatch: OrderLineItem?,
        addonPrice: Long = 0L
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        if (existingPendingMatch != null && existingPendingMatch.id.isNotBlank()) {
            val nextQty = (existingPendingMatch.qty + 1L).coerceAtMost(100L)
            dao.updateOrderItemQty(existingPendingMatch.id, nextQty, now)
        } else {
            val safeMods = modifiers.map { it.trim() }.filter { it.isNotEmpty() }.take(20)
            val unitPrice = (menuItem.price + addonPrice.coerceAtLeast(0L)).coerceIn(0L, 100000L)
            dao.upsertOrderItem(
                OrderLineItemEntity(
                    id = "ord-${UUID.randomUUID()}",
                    tableId = tableId,
                    menuItemId = menuItem.id.ifBlank { "custom" },
                    name = menuItem.name.take(100),
                    price = unitPrice,
                    qty = 1L,
                    station = if (station == "Kitchen") "Kitchen" else "Barista",
                    modifiers = safeMods,
                    status = "pending",
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
        dao.updateTableStatus(tableId, "occupied", now)
    }

    suspend fun updateOrderQty(item: OrderLineItem, delta: Long): Result<Unit> = runCatching {
        require(item.id.isNotBlank())
        val nextQty = item.qty + delta
        if (nextQty <= 0L) {
            dao.deleteOrderItem(item.id)
        } else {
            dao.updateOrderItemQty(item.id, nextQty.coerceAtMost(100L), System.currentTimeMillis())
        }
    }

    suspend fun markTableOccupied(tableId: String): Result<Unit> = runCatching {
        dao.updateTableStatus(tableId, "occupied", System.currentTimeMillis())
    }

    suspend fun sendTableOrderToKot(
        table: CafeTable,
        tableItems: List<OrderLineItem>,
        paymentMode: String = "OPEN TAB"
    ): Result<List<String>> = runCatching {
        val now = System.currentTimeMillis()
        val timeStr = formatKotTime(now)
        val pendingItems = tableItems.filter { it.status == "pending" }
        val createdNumbers = mutableListOf<String>()

        if (pendingItems.isNotEmpty()) {
            var kotSeq = dao.countKotLogs()
            listOf("Barista" to "BARISTA", "Kitchen" to "KITCHEN").forEachIndexed { idx, (srcStation, displayStation) ->
                val stationPending = pendingItems.filter { it.station.equals(srcStation, ignoreCase = true) }
                if (stationPending.isNotEmpty()) {
                    val isAddon = tableItems.any {
                        it.station.equals(srcStation, ignoreCase = true) && it.status != "pending"
                    }
                    kotSeq += 1
                    val kotNumber = "KOT-${kotSeq.toString().padStart(3, '0')}"
                    val kotItems = stationPending.map { line ->
                        KotLineItem(
                            qty = line.qty,
                            name = line.name,
                            note = line.modifiers.joinToString(", "),
                            lineId = line.id,
                            price = line.price
                        )
                    }
                    dao.insertKotLog(
                        KotLogEntity(
                            id = "kot-${UUID.randomUUID().toString().take(8)}",
                            kotNumber = kotNumber,
                            station = displayStation,
                            tableId = table.id,
                            tableName = table.name,
                            itemsJson = encodeKotItems(kotItems),
                            time = timeStr,
                            paymentMode = paymentMode,
                            isAddon = isAddon,
                            createdAtMillis = now + idx
                        )
                    )
                    stationPending.forEach { line ->
                        dao.updateOrderItemStatus(line.id, "kot_sent", now)
                    }
                    createdNumbers.add(kotNumber)
                }
            }
        }
        dao.updateTableStatus(table.id, "occupied", now)
        createdNumbers
    }

    suspend fun settleTableOrder(
        table: CafeTable,
        tableItems: List<OrderLineItem>,
        activeTotal: Long,
        paymentMode: String,
        currentMeta: PosMetaConfig
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        // Dispatch any unsent items as KOTs tagged with the settled payment mode
        sendTableOrderToKot(table = table, tableItems = tableItems, paymentMode = paymentMode).getOrThrow()
        // Update earlier OPEN TAB KOTs for this table to the settled payment mode
        dao.updateKotPaymentModeForTable(table.id, paymentMode)
        dao.settleTableTransaction(
            tableId = table.id,
            alreadyPaid = table.paid,
            activeTotal = activeTotal,
            paymentMode = paymentMode,
            currentUpi = currentMeta.upiSales,
            currentCash = currentMeta.cashSales,
            currentBills = currentMeta.billsCount,
            now = now
        )
    }

    /**
     * Submits a finalized draft from Step 4 (Payment Choice & Automatic Dual KOT).
     * Splits BAR / KITCHEN / BOTH (combos split drink to BARISTA KOT, food to KITCHEN KOT).
     */
    suspend fun submitDraftOrder(
        table: CafeTable,
        existingTableItems: List<OrderLineItem>,
        draftItems: List<DraftOrderItem>,
        paymentChoice: String, // "UPI", "Cash", or "PAY_LATER"
        currentMeta: PosMetaConfig
    ): Result<List<String>> = runCatching {
        require(draftItems.isNotEmpty()) { "Draft order is empty." }
        val now = System.currentTimeMillis()
        val timeStr = formatKotTime(now)
        val isAddon = existingTableItems.isNotEmpty()
        val isPaidNow = paymentChoice == "UPI" || paymentChoice == "Cash"
        val paymentTag = when (paymentChoice) {
            "UPI" -> "UPI PAID"
            "Cash" -> "CASH PAID"
            else -> "PAY LATER"
        }

        val baristaKotLines = mutableListOf<KotLineItem>()
        val kitchenKotLines = mutableListOf<KotLineItem>()
        var draftTotal = 0L

        draftItems.forEachIndexed { idx, draft ->
            val mods = draft.modifiersList
            val noteStr = mods.joinToString(", ")
            val unitPrice = draft.totalPrice.coerceIn(0L, 100000L)
            draftTotal += unitPrice

            val lineId = "ord-${UUID.randomUUID()}"
            // Persist order line item for billing & floor view tracking
            dao.upsertOrderItem(
                OrderLineItemEntity(
                    id = lineId,
                    tableId = table.id,
                    menuItemId = draft.menuItem.id.ifBlank { "custom" },
                    name = draft.menuItem.name.take(100),
                    price = unitPrice,
                    qty = 1L,
                    station = draft.station,
                    modifiers = mods,
                    status = "kot_sent",
                    paid = isPaidNow,
                    createdAt = now + idx,
                    updatedAt = now + idx
                )
            )

            // Route to Barista and/or Kitchen KOT (combos split into BOTH with shared lineId so revenue never double-deducts)
            when (draft.station.uppercase()) {
                "BOTH" -> {
                    val (drinkName, foodName) = splitComboItemForKot(draft.menuItem.name)
                    baristaKotLines.add(KotLineItem(qty = 1L, name = drinkName, note = noteStr, lineId = lineId, price = unitPrice))
                    kitchenKotLines.add(KotLineItem(qty = 1L, name = foodName, note = noteStr, lineId = lineId, price = unitPrice))
                }
                "KITCHEN" -> {
                    kitchenKotLines.add(KotLineItem(qty = 1L, name = draft.menuItem.name, note = noteStr, lineId = lineId, price = unitPrice))
                }
                else -> {
                    baristaKotLines.add(KotLineItem(qty = 1L, name = draft.menuItem.name, note = noteStr, lineId = lineId, price = unitPrice))
                }
            }
        }

        val createdKotNumbers = mutableListOf<String>()
        var kotSeq = dao.countKotLogs()

        listOf("BARISTA" to baristaKotLines, "KITCHEN" to kitchenKotLines).forEachIndexed { idx, (stationLabel, lines) ->
            if (lines.isNotEmpty()) {
                kotSeq += 1
                val kotNumber = "KOT-${kotSeq.toString().padStart(2, '0')}"
                dao.insertKotLog(
                    KotLogEntity(
                        id = "kot-${UUID.randomUUID().toString().take(8)}",
                        kotNumber = kotNumber,
                        station = stationLabel,
                        tableId = table.id,
                        tableName = table.name,
                        itemsJson = encodeKotItems(lines),
                        time = timeStr,
                        paymentMode = paymentTag,
                        isAddon = isAddon,
                        createdAtMillis = now + idx
                    )
                )
                createdKotNumbers.add(kotNumber)
            }
        }

        // Update shift ledger immediately if paid now (UPI or Cash)
        if (isPaidNow && draftTotal > 0L) {
            val nextUpi = if (paymentChoice == "UPI") currentMeta.upiSales + draftTotal else currentMeta.upiSales
            val nextCash = if (paymentChoice == "Cash") currentMeta.cashSales + draftTotal else currentMeta.cashSales
            dao.updateLedger(nextUpi, nextCash, currentMeta.billsCount + 1L, now)
        }

        // Table is marked paid ONLY if all existing items AND these new items are paid
        val allExistingPaid = existingTableItems.all { it.paid }
        val tableFullyPaid = isPaidNow && allExistingPaid
        dao.updateTableState(table.id, "occupied", tableFullyPaid, table.guestNote, now)

        createdKotNumbers
    }

    suspend fun settleAndClearTable(
        table: CafeTable,
        tableItems: List<OrderLineItem>,
        paymentMode: String, // "UPI" or "Cash"
        currentMeta: PosMetaConfig
    ): Result<Long> = runCatching {
        val unpaidAmount = tableItems.filter { !it.paid }.sumOf { it.price * it.qty }
        dao.settleAndClearTableTransaction(
            tableId = table.id,
            unpaidAmount = unpaidAmount,
            paymentMode = paymentMode,
            currentUpi = currentMeta.upiSales,
            currentCash = currentMeta.cashSales,
            currentBills = currentMeta.billsCount,
            now = System.currentTimeMillis()
        )
        unpaidAmount
    }

    suspend fun markTableVacant(tableId: String): Result<Unit> = runCatching {
        dao.markTableVacantTransaction(tableId, System.currentTimeMillis())
    }

    suspend fun shiftTable(sourceTable: CafeTable, targetTable: CafeTable): Result<Unit> = runCatching {
        dao.shiftTableTransaction(
            sourceTableId = sourceTable.id,
            targetTableId = targetTable.id,
            targetTableName = targetTable.name,
            mergedPaid = sourceTable.paid || targetTable.paid,
            now = System.currentTimeMillis()
        )
    }

    suspend fun addTable(zone: String, existingTables: List<CafeTable>): Result<CafeTable> = runCatching {
        val safeZone = if (zone in listOf("I", "O", "OS")) zone else "I"
        val zoneTables = existingTables.filter { it.zone == safeZone }
        val nextNum = (zoneTables.size + 1).toString().padStart(2, '0')
        val name = "$safeZone-$nextNum"
        val nextSortOrder = (existingTables.maxOfOrNull { it.sortOrder } ?: -1L) + 1L
        val now = System.currentTimeMillis()
        val id = "${safeZone.lowercase()}-${UUID.randomUUID().toString().take(8)}"
        val entity = TableEntity(
            id = id,
            name = name,
            zone = safeZone,
            status = "vacant",
            paid = false,
            guestNote = "",
            sortOrder = nextSortOrder,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertTable(entity)
        CafeTable(
            id = entity.id,
            name = entity.name,
            zone = entity.zone,
            status = entity.status,
            paid = entity.paid,
            guestNote = entity.guestNote,
            sortOrder = entity.sortOrder,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    suspend fun renameTable(tableId: String, newName: String): Result<Unit> = runCatching {
        val trimmed = newName.trim().take(60)
        require(tableId.isNotBlank() && trimmed.isNotEmpty()) { "Table name cannot be empty." }
        dao.renameTable(tableId, trimmed, System.currentTimeMillis())
    }

    suspend fun deleteTable(tableId: String): Result<Unit> = runCatching {
        require(tableId.isNotBlank())
        dao.deleteTableTransaction(tableId)
    }

    // --- KDS MUTATIONS ---

    suspend fun advanceTicketStatus(items: List<OrderLineItem>, nextStatus: String): Result<Unit> = runCatching {
        val validStatus = if (nextStatus in listOf("pending", "preparing", "ready", "served")) nextStatus else "preparing"
        val now = System.currentTimeMillis()
        items.forEach { item ->
            if (item.id.isNotBlank() && item.status != "served") {
                dao.updateOrderItemStatus(item.id, validStatus, now)
            }
        }
    }

    suspend fun setKotServed(kotId: String, tableId: String, served: Boolean): Result<Unit> = runCatching {
        require(kotId.isNotBlank() && tableId.isNotBlank())
        dao.setKotServedTransaction(
            kotId = kotId,
            tableId = tableId,
            served = served,
            now = System.currentTimeMillis()
        )
    }

    suspend fun deleteKotAndSync(
        kot: KotLog,
        tableOrderItems: List<OrderLineItem>
    ): Result<Long> = runCatching {
        require(kot.id.isNotBlank())
        val currentMeta = dao.getMetaOnce() ?: PosMetaEntity()
        val matchedOrders = mutableListOf<OrderLineItem>()
        val usedOrderIds = mutableSetOf<String>()

        kot.items.forEach { kotLine ->
            val matchedById = if (kotLine.lineId.isNotBlank()) {
                tableOrderItems.firstOrNull { it.id == kotLine.lineId && it.id !in usedOrderIds }
            } else {
                null
            }
            val matched = matchedById ?: tableOrderItems.firstOrNull { orderItem ->
                orderItem.id !in usedOrderIds &&
                    (orderItem.name.equals(kotLine.name, ignoreCase = true) ||
                        (kotLine.name.contains("[Combo]", ignoreCase = true) &&
                            orderItem.station.equals("BOTH", ignoreCase = true))) &&
                    orderItem.modifiers.joinToString(", ").equals(kotLine.note, ignoreCase = true)
            } ?: tableOrderItems.firstOrNull { orderItem ->
                orderItem.id !in usedOrderIds &&
                    orderItem.name.equals(kotLine.name, ignoreCase = true)
            }
            if (matched != null) {
                usedOrderIds.add(matched.id)
                matchedOrders.add(matched)
            }
        }

        val isPaidKot = kot.paymentMode.contains("UPI", ignoreCase = true) ||
            kot.paymentMode.contains("CASH", ignoreCase = true)
        val deductAmount = if (isPaidKot) {
            matchedOrders.filter { it.paid }.sumOf { it.price * it.qty }
        } else {
            0L
        }

        dao.deleteKotTransaction(
            kotId = kot.id,
            tableId = kot.tableId,
            lineIdsToDelete = matchedOrders.map { it.id },
            deductAmount = deductAmount,
            paymentMode = kot.paymentMode,
            currentMeta = currentMeta,
            now = System.currentTimeMillis()
        )
        deductAmount
    }

    suspend fun cancelOrderItem(itemId: String): Result<Unit> = runCatching {
        require(itemId.isNotBlank())
        dao.deleteOrderItem(itemId)
    }

    // --- MENU, CATEGORY & MODIFIER MUTATIONS ---

    suspend fun addMenuItem(
        name: String,
        price: Long,
        categoryId: String,
        note: String,
        station: String = ""
    ): Result<Unit> = runCatching {
        val trimmed = name.trim().take(100)
        require(trimmed.isNotEmpty()) { "Item name cannot be empty." }
        val normalizedStation = when (station.uppercase()) {
            "BAR", "BARISTA" -> "BAR"
            "KITCHEN" -> "KITCHEN"
            "BOTH" -> "BOTH"
            else -> ""
        }
        val now = System.currentTimeMillis()
        dao.upsertMenuItem(
            MenuItemEntity(
                id = "m-${UUID.randomUUID().toString().take(8)}",
                name = trimmed,
                price = price.coerceIn(0L, 100000L),
                categoryId = categoryId,
                note = note.trim().take(240),
                station = normalizedStation,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateMenuItem(
        menuItemId: String,
        name: String,
        price: Long,
        categoryId: String,
        note: String
    ): Result<Unit> = runCatching {
        val trimmed = name.trim().take(100)
        require(menuItemId.isNotBlank() && trimmed.isNotEmpty())
        dao.updateMenuItem(
            id = menuItemId,
            name = trimmed,
            price = price.coerceIn(0L, 100000L),
            categoryId = categoryId,
            note = note.trim().take(240),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteMenuItem(menuItemId: String): Result<Unit> = runCatching {
        require(menuItemId.isNotBlank())
        dao.deleteMenuItem(menuItemId)
    }

    suspend fun addCategory(name: String, station: String): Result<Unit> = runCatching {
        val trimmed = name.trim().take(60)
        require(trimmed.isNotEmpty())
        val now = System.currentTimeMillis()
        dao.upsertCategory(
            MenuCategoryEntity(
                id = "cat-${UUID.randomUUID()}",
                name = trimmed,
                station = when (station.uppercase()) {
                    "KITCHEN" -> "KITCHEN"
                    "BOTH" -> "BOTH"
                    else -> "BAR"
                },
                colorHex = "#D97706",
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> = runCatching {
        dao.deleteCategory(categoryId)
    }

    suspend fun updateModifiers(nextModifiers: List<String>): Result<Unit> = runCatching {
        val bounded = nextModifiers.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(40)
        dao.updateModifiers(bounded, System.currentTimeMillis())
    }

    suspend fun saveCustomRulesForMenuItem(
        menuItemName: String,
        options: List<CustomizationOption>
    ): Result<Unit> = runCatching {
        val cleanItem = menuItemName.trim().take(100)
        require(cleanItem.isNotEmpty())
        val cleaned = options
            .map { CustomizationOption(label = it.label.trim().take(60), price = it.price.coerceIn(0L, 10000L)) }
            .filter { it.label.isNotEmpty() }
            .distinctBy { it.label.lowercase() }
        dao.upsertItemCustomRule(
            ItemCustomRuleEntity(
                menuItemName = cleanItem,
                optionsJson = encodeCustomRules(cleaned),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addCustomOptionToMenuItem(
        menuItemName: String,
        label: String,
        price: Long,
        currentResolvedOptions: List<CustomizationOption> = emptyList()
    ): Result<Unit> = runCatching {
        val cleanItem = menuItemName.trim().take(100)
        val cleanLabel = label.trim().take(60)
        require(cleanItem.isNotEmpty() && cleanLabel.isNotEmpty())
        val safePrice = price.coerceIn(0L, 10000L)
        val nextList = (currentResolvedOptions + CustomizationOption(cleanLabel, safePrice))
            .distinctBy { it.label.lowercase() }
        dao.upsertItemCustomRule(
            ItemCustomRuleEntity(
                menuItemName = cleanItem,
                optionsJson = encodeCustomRules(nextList),
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.upsertMenuCustomOption(
            MenuCustomOptionEntity(
                id = "opt-${UUID.randomUUID().toString().take(8)}",
                menuItemName = cleanItem,
                label = cleanLabel,
                price = safePrice,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updatePaperSize(paperSize: String): Result<Unit> = runCatching {
        val safe = if (paperSize == "58mm") "58mm" else "80mm"
        dao.updatePaperSize(safe, System.currentTimeMillis())
    }

    suspend fun resetDailyLedger(): Result<Unit> = runCatching {
        dao.updateLedger(0L, 0L, 0L, System.currentTimeMillis())
    }

    suspend fun closeCurrentShift(
        currentMeta: PosMetaConfig,
        closedHistoryCount: Int
    ): Result<String> = runCatching {
        val now = System.currentTimeMillis()
        val nowFormatted = formatShiftTimestamp(now)
        val total = currentMeta.upiSales + currentMeta.cashSales
        val currentShiftId = currentMeta.shiftId.ifBlank { "SHIFT-01" }
        val currentOpenedAt = currentMeta.shiftOpenedAt.ifBlank { nowFormatted }

        val closedRecord = ClosedShiftEntity(
            id = "shift-${UUID.randomUUID()}",
            shiftId = currentShiftId,
            openedAt = currentOpenedAt,
            closedAt = nowFormatted,
            total = total,
            upi = currentMeta.upiSales,
            cash = currentMeta.cashSales,
            billsCount = currentMeta.billsCount,
            closedAtMillis = now
        )
        val nextShiftNum = closedHistoryCount + 2
        val nextShiftId = "SHIFT-${nextShiftNum.toString().padStart(2, '0')}"

        dao.closeShiftTransaction(
            closedRecord = closedRecord,
            nextShiftId = nextShiftId,
            nextOpenedAt = nowFormatted,
            now = now
        )
        nextShiftId
    }

    // --- STOCK, SOP & SHER MUTATIONS ---

    suspend fun addStockItem(
        name: String,
        qty: Double,
        unit: String,
        step: Double,
        minAlert: Double
    ): Result<Unit> = runCatching {
        val trimmedName = name.trim().take(100)
        require(trimmedName.isNotEmpty())
        val safeQty = kotlin.math.round(qty.coerceAtLeast(0.0) * 100.0) / 100.0
        val safeStep = kotlin.math.round(step.coerceAtLeast(0.01) * 100.0) / 100.0
        val safeAlert = kotlin.math.round(minAlert.coerceAtLeast(0.0) * 100.0) / 100.0
        val safeUnit = unit.trim().ifEmpty { "pkt" }.take(20)
        val now = System.currentTimeMillis()
        dao.upsertStockItem(
            StockItemEntity(
                id = "stk-${UUID.randomUUID().toString().take(8)}",
                name = trimmedName,
                qty = safeQty,
                unit = safeUnit,
                step = safeStep,
                minAlert = safeAlert,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateStockQty(stockId: String, nextQty: Double): Result<Unit> = runCatching {
        require(stockId.isNotBlank())
        val safeQty = kotlin.math.round(nextQty.coerceAtLeast(0.0) * 100.0) / 100.0
        dao.updateStockQty(stockId, safeQty, System.currentTimeMillis())
    }

    suspend fun updateStockItem(
        stockId: String,
        name: String,
        qty: Double,
        unit: String,
        step: Double,
        minAlert: Double
    ): Result<Unit> = runCatching {
        val trimmedName = name.trim().take(100)
        require(stockId.isNotBlank() && trimmedName.isNotEmpty())
        val safeQty = kotlin.math.round(qty.coerceAtLeast(0.0) * 100.0) / 100.0
        val safeStep = kotlin.math.round(step.coerceAtLeast(0.01) * 100.0) / 100.0
        val safeAlert = kotlin.math.round(minAlert.coerceAtLeast(0.0) * 100.0) / 100.0
        val safeUnit = unit.trim().ifEmpty { "pkt" }.take(20)
        dao.updateStockItem(
            id = stockId,
            name = trimmedName,
            qty = safeQty,
            unit = safeUnit,
            step = safeStep,
            minAlert = safeAlert,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteStockItem(stockId: String): Result<Unit> = runCatching {
        dao.deleteStockItem(stockId)
    }

    suspend fun addSopItem(type: String, text: String): Result<Unit> = runCatching {
        val trimmed = text.trim().take(240)
        require(trimmed.isNotEmpty())
        val now = System.currentTimeMillis()
        dao.upsertSopItem(
            SopItemEntity(
                id = "sop-${UUID.randomUUID()}",
                type = if (type == "Closing") "Closing" else "Opening",
                text = trimmed,
                completed = false,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun toggleSopCompleted(sop: SopItem): Result<Unit> = runCatching {
        dao.updateSopCompleted(sop.id, !sop.completed, System.currentTimeMillis())
    }

    suspend fun deleteSopItem(sopId: String): Result<Unit> = runCatching {
        dao.deleteSopItem(sopId)
    }

    suspend fun addCustomSher(text: String, poet: String): Result<Unit> = runCatching {
        val safeText = text.trim().take(600)
        val safePoet = poet.trim().take(100)
        require(safeText.length >= 2 && safePoet.isNotEmpty())
        val now = System.currentTimeMillis()
        dao.upsertCustomSher(
            CustomSherEntity(
                id = "sher-${UUID.randomUUID()}",
                text = safeText,
                poet = safePoet,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    private fun encodeKotItems(items: List<KotLineItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("qty", item.qty)
                    put("name", item.name)
                    put("note", item.note)
                    if (item.lineId.isNotBlank()) put("lineId", item.lineId)
                    if (item.price > 0L) put("price", item.price)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeKotItems(raw: String): List<KotLineItem> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.optJSONObject(idx) ?: return@List null
                KotLineItem(
                    qty = obj.optLong("qty", 1L),
                    name = obj.optString("name", ""),
                    note = obj.optString("note", ""),
                    lineId = obj.optString("lineId", ""),
                    price = obj.optLong("price", 0L)
                )
            }.filterNotNull()
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomRules(options: List<CustomizationOption>): String {
        val arr = JSONArray()
        options.forEach { opt ->
            arr.put(
                JSONObject().apply {
                    put("label", opt.label)
                    put("price", opt.price)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeCustomRules(raw: String): List<CustomizationOption> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx ->
                val obj = arr.optJSONObject(idx) ?: return@List null
                val label = obj.optString("label", "").trim()
                if (label.isEmpty()) return@List null
                CustomizationOption(
                    label = label,
                    price = obj.optLong("price", 0L).coerceAtLeast(0L)
                )
            }.filterNotNull()
        }.getOrDefault(emptyList())
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
