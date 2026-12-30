package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray

@Entity(tableName = "cafe_tables")
data class TableEntity(
    @PrimaryKey val id: String,
    val name: String,
    val zone: String,
    val status: String,
    val paid: Boolean,
    val guestNote: String,
    val sortOrder: Long,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "order_items")
data class OrderLineItemEntity(
    @PrimaryKey val id: String,
    val tableId: String,
    val menuItemId: String,
    val name: String,
    val price: Long,
    val qty: Long,
    val station: String,
    val modifiers: List<String>,
    val status: String,
    val paid: Boolean = false,
    val served: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "menu_categories")
data class MenuCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val station: String,
    val colorHex: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val price: Long,
    val categoryId: String,
    val note: String,
    val station: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val qty: Double,
    val unit: String,
    val step: Double,
    val minAlert: Double,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "sop_items")
data class SopItemEntity(
    @PrimaryKey val id: String,
    val type: String,
    val text: String,
    val completed: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "custom_shers")
data class CustomSherEntity(
    @PrimaryKey val id: String,
    val text: String,
    val poet: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "closed_shifts")
data class ClosedShiftEntity(
    @PrimaryKey val id: String,
    val shiftId: String,
    val openedAt: String,
    val closedAt: String,
    val total: Long,
    val upi: Long,
    val cash: Long,
    val billsCount: Long,
    val closedAtMillis: Long
)

@Entity(tableName = "menu_custom_options")
data class MenuCustomOptionEntity(
    @PrimaryKey val id: String,
    val menuItemName: String,
    val label: String,
    val price: Long,
    val createdAt: Long
)

@Entity(tableName = "item_custom_rules")
data class ItemCustomRuleEntity(
    @PrimaryKey val menuItemName: String,
    val optionsJson: String,
    val updatedAt: Long
)

@Entity(tableName = "kot_logs")
data class KotLogEntity(
    @PrimaryKey val id: String,
    val kotNumber: String,
    val station: String,
    val tableId: String,
    val tableName: String,
    val itemsJson: String,
    val time: String,
    val paymentMode: String,
    val isAddon: Boolean,
    val served: Boolean = false,
    val createdAtMillis: Long
)

@Entity(tableName = "pos_meta")
data class PosMetaEntity(
    @PrimaryKey val id: String = "pos_config",
    val shiftId: String = "SHIFT-01",
    val shiftOpenedAt: String = "",
    val upiSales: Long = 0L,
    val cashSales: Long = 0L,
    val billsCount: Long = 0L,
    val paperSize: String = "80mm",
    val modifiers: List<String> = DEFAULT_MODIFIERS,
    val seeded: Boolean = true,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

class CafeTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.optString(idx, "") }.filter { it.isNotEmpty() }
        }.getOrDefault(emptyList())
    }
}

@Dao
interface CafeDao {
    @Query("SELECT * FROM cafe_tables ORDER BY sortOrder ASC")
    fun observeTables(): Flow<List<TableEntity>>

    @Query("SELECT * FROM order_items ORDER BY createdAt ASC")
    fun observeOrderItems(): Flow<List<OrderLineItemEntity>>

    @Query("SELECT * FROM menu_categories ORDER BY createdAt ASC")
    fun observeCategories(): Flow<List<MenuCategoryEntity>>

    @Query("SELECT * FROM menu_items ORDER BY createdAt ASC")
    fun observeMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT * FROM stock_items ORDER BY createdAt ASC")
    fun observeStockItems(): Flow<List<StockItemEntity>>

    @Query("SELECT * FROM sop_items ORDER BY createdAt ASC")
    fun observeSops(): Flow<List<SopItemEntity>>

    @Query("SELECT * FROM custom_shers ORDER BY createdAt DESC")
    fun observeCustomShers(): Flow<List<CustomSherEntity>>

    @Query("SELECT * FROM closed_shifts ORDER BY closedAtMillis DESC")
    fun observeClosedShifts(): Flow<List<ClosedShiftEntity>>

    @Query("SELECT * FROM menu_custom_options ORDER BY createdAt ASC")
    fun observeMenuCustomOptions(): Flow<List<MenuCustomOptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMenuCustomOption(option: MenuCustomOptionEntity)

    @Query("SELECT * FROM item_custom_rules")
    fun observeItemCustomRules(): Flow<List<ItemCustomRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItemCustomRule(rule: ItemCustomRuleEntity)

    @Query("SELECT * FROM kot_logs ORDER BY createdAtMillis DESC")
    fun observeKotLogs(): Flow<List<KotLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKotLog(entry: KotLogEntity)

    @Query("SELECT COUNT(*) FROM kot_logs")
    suspend fun countKotLogs(): Int

    @Query("SELECT COUNT(*) FROM kot_logs WHERE tableId = :tableId AND station = :station")
    suspend fun countKotLogsForTableStation(tableId: String, station: String): Int

    @Query("SELECT COUNT(*) FROM kot_logs WHERE tableId = :tableId AND served = 0")
    suspend fun countUnservedKotLogsForTable(tableId: String): Int

    @Query("UPDATE kot_logs SET served = :served WHERE id = :kotId")
    suspend fun updateKotServed(kotId: String, served: Boolean)

    @Query("UPDATE order_items SET served = :served, status = :status, updatedAt = :updatedAt WHERE tableId = :tableId")
    suspend fun updateOrderItemsServedForTable(tableId: String, served: Boolean, status: String, updatedAt: Long)

    @Query("UPDATE kot_logs SET paymentMode = :paymentMode WHERE tableId = :tableId AND paymentMode = 'OPEN TAB'")
    suspend fun updateKotPaymentModeForTable(tableId: String, paymentMode: String)

    @Query("UPDATE kot_logs SET tableId = :targetTableId, tableName = :targetTableName WHERE tableId = :sourceTableId")
    suspend fun moveKotLogsToTable(sourceTableId: String, targetTableId: String, targetTableName: String)

    @Query("DELETE FROM kot_logs WHERE id = :kotId")
    suspend fun deleteKotLogById(kotId: String)

    @Query("DELETE FROM kot_logs WHERE tableId = :tableId")
    suspend fun deleteKotLogsForTable(tableId: String)

    @Query("SELECT * FROM order_items WHERE tableId = :tableId")
    suspend fun getOrderItemsForTableOnce(tableId: String): List<OrderLineItemEntity>

    @Query("DELETE FROM kot_logs")
    suspend fun deleteAllKotLogs()

    @Query("SELECT * FROM pos_meta WHERE id = 'pos_config' LIMIT 1")
    fun observeMeta(): Flow<PosMetaEntity?>

    @Query("SELECT * FROM pos_meta WHERE id = 'pos_config' LIMIT 1")
    suspend fun getMetaOnce(): PosMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTables(items: List<TableEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTable(item: TableEntity)

    @Query("UPDATE cafe_tables SET name = :name, updatedAt = :updatedAt WHERE id = :tableId")
    suspend fun renameTable(tableId: String, name: String, updatedAt: Long)

    @Query("DELETE FROM cafe_tables WHERE id = :tableId")
    suspend fun deleteTableById(tableId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<MenuCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItems(items: List<MenuItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItems(items: List<StockItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSops(items: List<SopItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: PosMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrderItem(item: OrderLineItemEntity)

    @Query("UPDATE order_items SET qty = :qty, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateOrderItemQty(id: String, qty: Long, updatedAt: Long)

    @Query("UPDATE order_items SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateOrderItemStatus(id: String, status: String, updatedAt: Long)

    @Query("UPDATE order_items SET tableId = :targetTableId, updatedAt = :updatedAt WHERE tableId = :sourceTableId")
    suspend fun moveOrderItemsToTable(sourceTableId: String, targetTableId: String, updatedAt: Long)

    @Query("DELETE FROM order_items WHERE id = :id")
    suspend fun deleteOrderItem(id: String)

    @Query("DELETE FROM order_items WHERE tableId = :tableId")
    suspend fun deleteOrderItemsForTable(tableId: String)

    @Query("DELETE FROM order_items")
    suspend fun deleteAllOrderItems()

    @Query("UPDATE cafe_tables SET status = :status, updatedAt = :updatedAt WHERE id = :tableId")
    suspend fun updateTableStatus(tableId: String, status: String, updatedAt: Long)

    @Query("UPDATE cafe_tables SET status = :status, paid = :paid, guestNote = :guestNote, updatedAt = :updatedAt WHERE id = :tableId")
    suspend fun updateTableState(tableId: String, status: String, paid: Boolean, guestNote: String, updatedAt: Long)

    @Query("UPDATE cafe_tables SET status = 'vacant', paid = 0, guestNote = '', updatedAt = :updatedAt")
    suspend fun resetAllTablesVacant(updatedAt: Long)

    @Query("UPDATE pos_meta SET upiSales = :upiSales, cashSales = :cashSales, billsCount = :billsCount, updatedAt = :updatedAt WHERE id = 'pos_config'")
    suspend fun updateLedger(upiSales: Long, cashSales: Long, billsCount: Long, updatedAt: Long)

    @Query("UPDATE pos_meta SET shiftId = :shiftId, shiftOpenedAt = :shiftOpenedAt, upiSales = 0, cashSales = 0, billsCount = 0, updatedAt = :updatedAt WHERE id = 'pos_config'")
    suspend fun startNewShift(shiftId: String, shiftOpenedAt: String, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClosedShift(record: ClosedShiftEntity)

    @Query("UPDATE pos_meta SET paperSize = :paperSize, updatedAt = :updatedAt WHERE id = 'pos_config'")
    suspend fun updatePaperSize(paperSize: String, updatedAt: Long)

    @Query("UPDATE pos_meta SET modifiers = :modifiers, updatedAt = :updatedAt WHERE id = 'pos_config'")
    suspend fun updateModifiers(modifiers: List<String>, updatedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMenuItem(item: MenuItemEntity)

    @Query("UPDATE menu_items SET name = :name, price = :price, categoryId = :categoryId, note = :note, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMenuItem(id: String, name: String, price: Long, categoryId: String, note: String, updatedAt: Long)

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteMenuItem(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(item: MenuCategoryEntity)

    @Query("DELETE FROM menu_categories WHERE id = :id")
    suspend fun deleteCategory(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStockItem(item: StockItemEntity)

    @Query("UPDATE stock_items SET qty = :qty, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStockQty(id: String, qty: Double, updatedAt: Long)

    @Query("UPDATE stock_items SET name = :name, qty = :qty, unit = :unit, step = :step, minAlert = :minAlert, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateStockItem(
        id: String,
        name: String,
        qty: Double,
        unit: String,
        step: Double,
        minAlert: Double,
        updatedAt: Long
    )

    @Query("DELETE FROM stock_items WHERE id = :id")
    suspend fun deleteStockItem(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSopItem(item: SopItemEntity)

    @Query("UPDATE sop_items SET completed = :completed, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSopCompleted(id: String, completed: Boolean, updatedAt: Long)

    @Query("DELETE FROM sop_items WHERE id = :id")
    suspend fun deleteSopItem(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomSher(item: CustomSherEntity)

    @Transaction
    suspend fun seedInitialDataIfEmpty(now: Long) {
        if (getMetaOnce() != null) return
        upsertMeta(
            PosMetaEntity(
                id = "pos_config",
                shiftId = "SHIFT-01",
                shiftOpenedAt = formatShiftTimestamp(now),
                upiSales = 0L,
                cashSales = 0L,
                billsCount = 0L,
                paperSize = "80mm",
                modifiers = DEFAULT_MODIFIERS,
                seeded = true,
                createdAt = now,
                updatedAt = now
            )
        )
        insertTables(
            INITIAL_TABLE_SEEDS.map { t ->
                TableEntity(t.id, t.name, t.zone, t.status, false, t.guestNote, t.sortOrder, now, now)
            }
        )
        insertCategories(
            INITIAL_CATEGORY_SEEDS.mapIndexed { idx, c ->
                MenuCategoryEntity(c.id, c.name, c.station, c.colorHex, now + idx, now + idx)
            }
        )
        insertMenuItems(
            INITIAL_MENU_SEEDS.mapIndexed { idx, m ->
                MenuItemEntity(
                    id = m.id,
                    name = m.name,
                    price = m.price,
                    categoryId = m.categoryId,
                    note = m.note,
                    station = "",
                    createdAt = now + idx,
                    updatedAt = now + idx
                )
            }
        )
        insertStockItems(
            INITIAL_STOCK_SEEDS.mapIndexed { idx, s ->
                StockItemEntity(s.id, s.name, s.qty, s.unit, s.step, s.minAlert, now + idx, now + idx)
            }
        )
        insertSops(
            INITIAL_SOP_SEEDS.mapIndexed { idx, sop ->
                SopItemEntity(sop.id, sop.type, sop.text, sop.completed, now + idx, now + idx)
            }
        )
    }

    @Transaction
    suspend fun settleTableTransaction(
        tableId: String,
        alreadyPaid: Boolean,
        activeTotal: Long,
        paymentMode: String,
        currentUpi: Long,
        currentCash: Long,
        currentBills: Long,
        now: Long
    ) {
        updateTableState(tableId, "occupied", true, "", now)
        if (!alreadyPaid && activeTotal > 0L) {
            val nextUpi = if (paymentMode == "UPI") currentUpi + activeTotal else currentUpi
            val nextCash = if (paymentMode == "Cash") currentCash + activeTotal else currentCash
            updateLedger(nextUpi, nextCash, currentBills + 1L, now)
        }
    }

    @Transaction
    suspend fun markTableVacantTransaction(tableId: String, now: Long) {
        updateTableState(tableId, "vacant", false, "", now)
        deleteOrderItemsForTable(tableId)
        deleteKotLogsForTable(tableId)
    }

    @Transaction
    suspend fun settleAndClearTableTransaction(
        tableId: String,
        unpaidAmount: Long,
        paymentMode: String,
        currentUpi: Long,
        currentCash: Long,
        currentBills: Long,
        now: Long
    ) {
        if (unpaidAmount > 0L) {
            val nextUpi = if (paymentMode == "UPI") currentUpi + unpaidAmount else currentUpi
            val nextCash = if (paymentMode == "Cash") currentCash + unpaidAmount else currentCash
            updateLedger(nextUpi, nextCash, currentBills + 1L, now)
        }
        updateTableState(tableId, "vacant", false, "", now)
        deleteOrderItemsForTable(tableId)
        deleteKotLogsForTable(tableId)
    }

    @Transaction
    suspend fun shiftTableTransaction(
        sourceTableId: String,
        targetTableId: String,
        targetTableName: String,
        mergedPaid: Boolean,
        now: Long
    ) {
        moveOrderItemsToTable(sourceTableId, targetTableId, now)
        moveKotLogsToTable(sourceTableId, targetTableId, targetTableName)
        updateTableState(sourceTableId, "vacant", false, "", now)
        updateTableState(targetTableId, "occupied", mergedPaid, "", now)
    }

    @Transaction
    suspend fun deleteTableTransaction(tableId: String) {
        deleteOrderItemsForTable(tableId)
        deleteTableById(tableId)
    }

    @Transaction
    suspend fun setKotServedTransaction(
        kotId: String,
        tableId: String,
        served: Boolean,
        now: Long
    ) {
        updateKotServed(kotId, served)
        if (served) {
            val remaining = countUnservedKotLogsForTable(tableId)
            if (remaining == 0) {
                updateOrderItemsServedForTable(tableId, true, "served", now)
            }
        } else {
            updateOrderItemsServedForTable(tableId, false, "kot_sent", now)
        }
    }

    @Transaction
    suspend fun deleteKotTransaction(
        kotId: String,
        tableId: String,
        lineIdsToDelete: List<String>,
        deductAmount: Long,
        paymentMode: String,
        currentMeta: PosMetaEntity,
        now: Long
    ) {
        deleteKotLogById(kotId)
        lineIdsToDelete.distinct().forEach { id ->
            deleteOrderItem(id)
        }
        if (deductAmount > 0L) {
            val isUpi = paymentMode.contains("UPI", ignoreCase = true)
            val isCash = paymentMode.contains("CASH", ignoreCase = true)
            val nextUpi = if (isUpi) (currentMeta.upiSales - deductAmount).coerceAtLeast(0L) else currentMeta.upiSales
            val nextCash = if (isCash) (currentMeta.cashSales - deductAmount).coerceAtLeast(0L) else currentMeta.cashSales
            updateLedger(nextUpi, nextCash, currentMeta.billsCount, now)
        }
        val remaining = getOrderItemsForTableOnce(tableId)
        if (remaining.isEmpty()) {
            updateTableState(tableId, "vacant", false, "", now)
            deleteKotLogsForTable(tableId)
        } else {
            val allRemainingPaid = remaining.all { it.paid }
            updateTableState(tableId, "occupied", allRemainingPaid, "", now)
        }
    }

    @Transaction
    suspend fun closeShiftTransaction(
        closedRecord: ClosedShiftEntity,
        nextShiftId: String,
        nextOpenedAt: String,
        now: Long
    ) {
        insertClosedShift(closedRecord)
        startNewShift(nextShiftId, nextOpenedAt, now)
        resetAllTablesVacant(now)
        deleteAllOrderItems()
        deleteAllKotLogs()
    }
}

@Database(
    entities = [
        TableEntity::class,
        OrderLineItemEntity::class,
        MenuCategoryEntity::class,
        MenuItemEntity::class,
        StockItemEntity::class,
        SopItemEntity::class,
        CustomSherEntity::class,
        ClosedShiftEntity::class,
        MenuCustomOptionEntity::class,
        ItemCustomRuleEntity::class,
        KotLogEntity::class,
        PosMetaEntity::class
    ],
    version = 11,
    exportSchema = false
)
@TypeConverters(CafeTypeConverters::class)
abstract class CafeDatabase : RoomDatabase() {
    abstract fun cafeDao(): CafeDao

    companion object {
        @Volatile
        private var INSTANCE: CafeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pos_meta ADD COLUMN shiftId TEXT NOT NULL DEFAULT 'SHIFT-01'")
                db.execSQL("ALTER TABLE pos_meta ADD COLUMN shiftOpenedAt TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS closed_shifts (
                        id TEXT NOT NULL PRIMARY KEY,
                        shiftId TEXT NOT NULL,
                        openedAt TEXT NOT NULL,
                        closedAt TEXT NOT NULL,
                        total INTEGER NOT NULL,
                        upi INTEGER NOT NULL,
                        cash INTEGER NOT NULL,
                        billsCount INTEGER NOT NULL,
                        closedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS stock_items")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stock_items (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        qty REAL NOT NULL,
                        unit TEXT NOT NULL,
                        step REAL NOT NULL,
                        minAlert REAL NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                val now = System.currentTimeMillis()
                INITIAL_STOCK_SEEDS.forEachIndexed { idx, s ->
                    val ts = now + idx
                    db.execSQL(
                        "INSERT INTO stock_items (id, name, qty, unit, step, minAlert, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        arrayOf<Any>(s.id, s.name, s.qty, s.unit, s.step, s.minAlert, ts, ts)
                    )
                }
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS menu_custom_options (
                        id TEXT NOT NULL PRIMARY KEY,
                        menuItemName TEXT NOT NULL,
                        label TEXT NOT NULL,
                        price INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                INITIAL_TABLE_SEEDS.forEach { t ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO cafe_tables (id, name, zone, status, paid, guestNote, sortOrder, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        arrayOf<Any>(t.id, t.name, t.zone, t.status, 0, t.guestNote, t.sortOrder, now, now)
                    )
                    db.execSQL(
                        "UPDATE cafe_tables SET sortOrder = ? WHERE id = ?",
                        arrayOf<Any>(t.sortOrder, t.id)
                    )
                }
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val now = System.currentTimeMillis()
                db.execSQL("DELETE FROM menu_categories")
                INITIAL_CATEGORY_SEEDS.forEachIndexed { idx, c ->
                    val ts = now + idx
                    db.execSQL(
                        "INSERT OR REPLACE INTO menu_categories (id, name, station, colorHex, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?)",
                        arrayOf<Any>(c.id, c.name, c.station, c.colorHex, ts, ts)
                    )
                }
                db.execSQL("DELETE FROM menu_items")
                INITIAL_MENU_SEEDS.forEachIndexed { idx, m ->
                    val ts = now + idx
                    db.execSQL(
                        "INSERT OR REPLACE INTO menu_items (id, name, price, categoryId, note, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        arrayOf<Any>(m.id, m.name, m.price, m.categoryId, m.note, ts, ts)
                    )
                }
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                INITIAL_TABLE_SEEDS.forEach { t ->
                    db.execSQL(
                        "UPDATE cafe_tables SET sortOrder = ? WHERE id = ?",
                        arrayOf<Any>(t.sortOrder, t.id)
                    )
                }
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS kot_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        kotNumber TEXT NOT NULL,
                        station TEXT NOT NULL,
                        tableId TEXT NOT NULL,
                        tableName TEXT NOT NULL,
                        itemsJson TEXT NOT NULL,
                        time TEXT NOT NULL,
                        paymentMode TEXT NOT NULL,
                        isAddon INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE order_items ADD COLUMN paid INTEGER NOT NULL DEFAULT 0")
                val now = System.currentTimeMillis()
                db.execSQL("DELETE FROM menu_categories")
                INITIAL_CATEGORY_SEEDS.forEachIndexed { idx, c ->
                    val ts = now + idx
                    db.execSQL(
                        "INSERT OR REPLACE INTO menu_categories (id, name, station, colorHex, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?)",
                        arrayOf<Any>(c.id, c.name, c.station, c.colorHex, ts, ts)
                    )
                }
                db.execSQL("DELETE FROM menu_items")
                INITIAL_MENU_SEEDS.forEachIndexed { idx, m ->
                    val ts = now + idx
                    db.execSQL(
                        "INSERT OR REPLACE INTO menu_items (id, name, price, categoryId, note, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        arrayOf<Any>(m.id, m.name, m.price, m.categoryId, m.note, ts, ts)
                    )
                }
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE order_items ADD COLUMN served INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE kot_logs ADD COLUMN served INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS item_custom_rules (
                        menuItemName TEXT NOT NULL PRIMARY KEY,
                        optionsJson TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE menu_items ADD COLUMN station TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): CafeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CafeDatabase::class.java,
                    "cafe_ghazal_pos.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
