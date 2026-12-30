package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatShiftTimestamp(millis: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.forLanguageTag("en-IN"))
    return fmt.format(Date(millis))
}

fun formatKotTime(millis: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    return fmt.format(Date(millis))
}

fun formatStockQty(value: Double): String {
    val rounded = kotlin.math.round(value * 100.0) / 100.0
    return if (rounded == rounded.toLong().toDouble()) {
        rounded.toLong().toString()
    } else {
        rounded.toString().trimEnd('0').trimEnd('.')
    }
}

data class CafeTable(
    val id: String = "",
    val name: String = "",
    val zone: String = "I",
    val status: String = "vacant",
    val paid: Boolean = false,
    val guestNote: String = "",
    val sortOrder: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class OrderLineItem(
    val id: String = "",
    val tableId: String = "",
    val menuItemId: String = "",
    val name: String = "",
    val price: Long = 0L,
    val qty: Long = 1L,
    val station: String = "BAR",
    val modifiers: List<String> = emptyList(),
    val status: String = "kot_sent",
    val paid: Boolean = false,
    val served: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class MenuCategory(
    val id: String = "",
    val name: String = "",
    val station: String = "BAR",
    val colorHex: String = "#D97706",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class MenuItem(
    val id: String = "",
    val name: String = "",
    val price: Long = 0L,
    val categoryId: String = "",
    val note: String = "",
    val station: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class DraftOrderItem(
    val draftId: String,
    val menuItem: MenuItem,
    val station: String,
    val selectedOptions: List<CustomizationOption> = emptyList(),
    val customNote: String = "",
    val isNoneSelected: Boolean = false
) {
    val isCustomizedOrNone: Boolean
        get() = isNoneSelected || selectedOptions.isNotEmpty() || customNote.trim().isNotEmpty()

    val addonTotal: Long
        get() = selectedOptions.sumOf { it.price }

    val totalPrice: Long
        get() = menuItem.price + addonTotal

    val modifiersList: List<String>
        get() = (selectedOptions.map { it.label } + listOfNotNull(customNote.trim().takeIf { it.isNotEmpty() }))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

data class StockItem(
    val id: String = "",
    val name: String = "",
    val qty: Double = 0.0,
    val unit: String = "pkt",
    val step: Double = 1.0,
    val minAlert: Double = 1.0,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    val lowStock: Boolean
        get() = qty <= minAlert

    val displayQty: String
        get() = "${formatStockQty(qty)} $unit"
}

val STOCK_UNITS = listOf("pkt", "btl", "pcs", "gm", "ml", "box", "kg", "ltr")

data class SopItem(
    val id: String = "",
    val type: String = "Opening",
    val text: String = "",
    val completed: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class CustomSher(
    val id: String = "",
    val text: String = "",
    val poet: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class ClosedShiftRecord(
    val id: String = "",
    val shiftId: String = "",
    val openedAt: String = "",
    val closedAt: String = "",
    val total: Long = 0L,
    val upi: Long = 0L,
    val cash: Long = 0L,
    val billsCount: Long = 0L,
    val closedAtMillis: Long = 0L
)

data class PosMetaConfig(
    val id: String = "pos_config",
    val shiftId: String = "SHIFT-01",
    val shiftOpenedAt: String = "",
    val upiSales: Long = 0L,
    val cashSales: Long = 0L,
    val billsCount: Long = 0L,
    val paperSize: String = "80mm",
    val modifiers: List<String> = DEFAULT_MODIFIERS,
    val seeded: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class KotLineItem(
    val qty: Long = 1L,
    val name: String = "",
    val note: String = "",
    val lineId: String = "",
    val price: Long = 0L
)

data class KotLog(
    val id: String = "",
    val kotNumber: String = "",
    val station: String = "BARISTA",
    val tableId: String = "",
    val tableName: String = "",
    val items: List<KotLineItem> = emptyList(),
    val time: String = "",
    val paymentMode: String = "PAY LATER",
    val isAddon: Boolean = false,
    val served: Boolean = false,
    val createdAtMillis: Long = 0L
)

data class CafePosSnapshot(
    val tables: List<CafeTable> = emptyList(),
    val orderItems: List<OrderLineItem> = emptyList(),
    val categories: List<MenuCategory> = emptyList(),
    val menuItems: List<MenuItem> = emptyList(),
    val stockItems: List<StockItem> = emptyList(),
    val sops: List<SopItem> = emptyList(),
    val customShers: List<CustomSher> = emptyList(),
    val closedShifts: List<ClosedShiftRecord> = emptyList(),
    val kotLogs: List<KotLog> = emptyList(),
    val itemCustomOptions: Map<String, List<CustomizationOption>> = emptyMap(),
    val itemCustomRules: Map<String, List<CustomizationOption>> = emptyMap(),
    val meta: PosMetaConfig = PosMetaConfig()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

val DEFAULT_MODIFIERS = listOf(
    "Less Sugar", "No Sugar", "Extra Hot", "Less Ice",
    "No Ice", "Oat Milk", "Extra Shot", "Warm / Heated"
)

data class CustomizationOption(
    val label: String,
    val price: Long = 0L
)

/**
 * Splits a combo item (`station == "BOTH"`) into Barista & Kitchen KOT lines.
 */
fun splitComboItemForKot(itemName: String): Pair<String, String> {
    return when {
        itemName.equals("Latte with Croissant", ignoreCase = true) ->
            "Latte (Hot) [Combo]" to "Butter Croissant [Combo]"
        itemName.equals("Hot Chocolate with Croissant", ignoreCase = true) ->
            "Hot Chocolate [Combo]" to "Butter Croissant [Combo]"
        itemName.equals("Tea with Teacake", ignoreCase = true) ->
            "Tea [Combo]" to "Teacake [Combo]"
        itemName.contains(" with ", ignoreCase = true) -> {
            val parts = itemName.split(Regex(" with ", RegexOption.IGNORE_CASE), limit = 2)
            "${parts[0].trim()} [Combo]" to "${parts[1].trim()} [Combo]"
        }
        else -> "$itemName [Drink]" to "$itemName [Food]"
    }
}

val MENU_CUSTOMIZATIONS: Map<String, List<CustomizationOption>> = mapOf(
    // Coffee (Hot)
    "Espresso" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("With Hot Water", 0L),
        CustomizationOption("No Sugar", 0L)
    ),
    "Doppio" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Ristretto Style", 0L)
    ),
    "Americano (Hot)" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Hot Water Side", 0L),
        CustomizationOption("No Sugar", 0L)
    ),
    "Flat White" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Less Foam", 0L),
        CustomizationOption("Extra Hot", 0L)
    ),
    "Cappuccino" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Dry (Extra Foam)", 0L),
        CustomizationOption("Wet (Less Foam)", 0L),
        CustomizationOption("Extra Hot", 0L),
        CustomizationOption("Cocoa Dusting", 0L)
    ),
    "Latte (Hot)" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Irish Syrup", 30L),
        CustomizationOption("Caramel Sauce", 30L),
        CustomizationOption("Extra Hot", 0L)
    ),
    "Hot Chocolate" to listOf(
        CustomizationOption("Extra Thick (Dark)", 30L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Unsweetened", 0L),
        CustomizationOption("Caramel Drizzle", 20L)
    ),
    "Mocha (Hot)" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Extra Cocoa", 20L),
        CustomizationOption("Extra Hot", 0L)
    ),

    // Combos
    "Latte with Croissant" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Warm / Heated", 0L),
        CustomizationOption("Less Sugar", 0L)
    ),
    "Hot Chocolate with Croissant" to listOf(
        CustomizationOption("Extra Thick (Dark)", 30L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Warm / Heated", 0L)
    ),
    "Tea with Teacake" to listOf(
        CustomizationOption("Less Sugar", 0L),
        CustomizationOption("No Sugar", 0L),
        CustomizationOption("Warm / Heated", 0L)
    ),

    // Iced Coffee
    "Americano (Iced)" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L)
    ),
    "Latte (Iced)" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Irish Syrup", 30L),
        CustomizationOption("Caramel Sauce", 30L)
    ),
    "Mocha (Iced)" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Extra Cocoa", 20L)
    ),
    "Sunset Americano" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L)
    ),
    "Cranberry Americano" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Extra Cranberry", 20L)
    ),
    "Vietnamese Iced Coffee" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("Less Sweet", 0L)
    ),
    "Tonic Americano" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L)
    ),
    "Red Bull Espresso" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L)
    ),
    "Cold Coffee" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("Less Sugar", 0L)
    ),
    "Salted Honey Iced Coffee" to listOf(
        CustomizationOption("Extra Shot", 40L),
        CustomizationOption("Oat Milk", 40L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L)
    ),

    // Tea & Coolers
    "Tea" to listOf(
        CustomizationOption("Less Sugar", 0L),
        CustomizationOption("No Sugar", 0L),
        CustomizationOption("Extra Adrak", 0L),
        CustomizationOption("Extra Elaichi", 0L)
    ),
    "Kashmiri Kahwa" to listOf(
        CustomizationOption("Less Sugar", 0L),
        CustomizationOption("No Sugar", 0L),
        CustomizationOption("Extra Honey", 15L)
    ),
    "Lemon / Orange Iced Tea" to listOf(
        CustomizationOption("Lemon Flavour", 0L),
        CustomizationOption("Orange Flavour", 0L),
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Less Sweet", 0L)
    ),
    "Mint Mojito" to listOf(
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Less Sweet", 0L),
        CustomizationOption("Extra Mint", 0L)
    ),
    "Cranberry Mojito" to listOf(
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Less Sweet", 0L),
        CustomizationOption("Extra Mint", 0L)
    ),
    "Spicy Guava" to listOf(
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Spicy", 0L)
    ),
    "Cucumber Cooler" to listOf(
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("Extra Tangy (Lemon)", 0L)
    ),
    "Roohafza" to listOf(
        CustomizationOption("Less Ice", 0L),
        CustomizationOption("No Ice", 0L),
        CustomizationOption("With Soda", 10L),
        CustomizationOption("With Water", 0L)
    ),

    // Food & Bakery
    "Butter Croissant" to listOf(
        CustomizationOption("Warm / Heated", 0L),
        CustomizationOption("Extra Butter", 15L),
        CustomizationOption("Cut in Half", 0L)
    ),
    "Almond Croissant" to listOf(
        CustomizationOption("Warm / Heated", 0L),
        CustomizationOption("Cut in Half", 0L)
    ),
    "Fries with Cheese Ball" to listOf(
        CustomizationOption("Peri Peri", 10L),
        CustomizationOption("Extra Cheese Dip", 30L),
        CustomizationOption("Extra Crispy", 0L)
    ),
    "Cream Cheese Toast (Mushroom & Sauteed Veg)" to listOf(
        CustomizationOption("Extra Cheese", 30L),
        CustomizationOption("Spicy", 0L),
        CustomizationOption("Less Spicy", 0L),
        CustomizationOption("Extra Crispy", 0L)
    ),
    "Garden Pesto Croissant" to listOf(
        CustomizationOption("Warm / Heated", 0L),
        CustomizationOption("Extra Cheese", 30L),
        CustomizationOption("Cut in Half", 0L)
    ),
    "Loaded Hummus with Jalapeno Sourdough Toast" to listOf(
        CustomizationOption("Extra Toast", 40L),
        CustomizationOption("Less Jalapeno", 0L),
        CustomizationOption("Extra Crispy", 0L)
    ),
    "Mashed Potato" to listOf(
        CustomizationOption("Extra Butter", 15L),
        CustomizationOption("Extra Pepper", 0L),
        CustomizationOption("No Garlic", 0L)
    ),
    "Mushroom Chilli Dry" to listOf(
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Medium Spicy", 0L),
        CustomizationOption("Less Spicy", 0L)
    ),

    // Mains & Bowls
    "Spaghetti Aglio Olio" to listOf(
        CustomizationOption("Extra Cheese", 30L),
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Oil", 0L),
        CustomizationOption("No Garlic", 0L)
    ),
    "Spaghetti Pesto" to listOf(
        CustomizationOption("Extra Cheese", 30L),
        CustomizationOption("Less Spicy", 0L),
        CustomizationOption("Extra Pesto", 40L)
    ),
    "Spaghetti Bolognese" to listOf(
        CustomizationOption("Extra Cheese", 30L),
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Spicy", 0L)
    ),
    "लहसुनी आलू" to listOf(
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Spicy", 0L),
        CustomizationOption("Extra Crispy", 0L)
    ),
    "खिले-खिले चावल और सुनहरी करी" to listOf(
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Spicy", 0L),
        CustomizationOption("Extra Rice", 40L)
    ),
    "हरे-भरे चावल और मलाईदार मशरूम" to listOf(
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Spicy", 0L),
        CustomizationOption("Extra Mushroom", 40L)
    ),
    "खावसा" to listOf(
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("Less Spicy", 0L),
        CustomizationOption("Extra Crispy Noodles", 20L)
    ),
    "समोसा चाट" to listOf(
        CustomizationOption("Extra Sweet Chutney", 0L),
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("No Onion", 0L)
    ),
    "आलू टिक्की" to listOf(
        CustomizationOption("Extra Sweet Chutney", 0L),
        CustomizationOption("Extra Spicy", 0L),
        CustomizationOption("No Onion", 0L)
    )
)

val DEFAULT_ITEM_OPTIONS: List<CustomizationOption> = listOf(
    CustomizationOption("Less Ice", 0L),
    CustomizationOption("No Ice", 0L),
    CustomizationOption("No Sugar", 0L),
    CustomizationOption("Warm / Heated", 0L),
    CustomizationOption("Extra Spicy", 0L)
)

fun getBaseCustomizationOptions(itemName: String): List<CustomizationOption> {
    val clean = itemName.trim()
    return MENU_CUSTOMIZATIONS.entries.firstOrNull { it.key.equals(clean, ignoreCase = true) }?.value
        ?: run {
            val lower = clean.lowercase()
            when {
                lower.contains("croissant") -> listOf(
                    CustomizationOption("Warm / Heated", 0L),
                    CustomizationOption("Cut in Half", 0L)
                )
                lower.contains("iced") -> listOf(
                    CustomizationOption("Less Ice", 0L),
                    CustomizationOption("No Ice", 0L),
                    CustomizationOption("Extra Shot", 40L)
                )
                else -> MENU_CUSTOMIZATIONS.entries
                    .sortedByDescending { it.key.length }
                    .firstOrNull { lower.contains(it.key.lowercase()) }
                    ?.value
                    ?: DEFAULT_ITEM_OPTIONS
            }
        }
}

fun getCustomizationOptionsForItem(
    itemName: String,
    savedOverrides: Map<String, List<CustomizationOption>> = emptyMap(),
    customRules: Map<String, List<CustomizationOption>> = emptyMap()
): List<CustomizationOption> {
    val clean = itemName.trim()
    // Full per-item rule override takes strict precedence (supports editing & deleting default options, even to empty list)
    val ruleEntry = customRules.entries.firstOrNull { it.key.equals(clean, ignoreCase = true) }
    if (ruleEntry != null) {
        return ruleEntry.value
    }
    val baseOptions = getBaseCustomizationOptions(clean)
    val extraForItem = savedOverrides.entries
        .firstOrNull { it.key.equals(clean, ignoreCase = true) }
        ?.value
        .orEmpty()
    if (extraForItem.isEmpty()) return baseOptions
    val seen = baseOptions.map { it.label.lowercase() }.toMutableSet()
    val merged = baseOptions.toMutableList()
    extraForItem.forEach { opt ->
        if (seen.add(opt.label.lowercase())) {
            merged.add(opt)
        }
    }
    return merged
}

data class TableSeed(val id: String, val name: String, val zone: String, val status: String, val guestNote: String, val sortOrder: Long)
data class CategorySeed(val id: String, val name: String, val station: String, val colorHex: String)
data class MenuSeed(val id: String, val name: String, val price: Long, val categoryId: String, val note: String)
data class StockSeed(val id: String, val name: String, val qty: Double, val unit: String, val step: Double, val minAlert: Double)
data class SopSeed(val id: String, val type: String, val text: String, val completed: Boolean)

val INITIAL_TABLE_SEEDS = listOf(
    // 1. INSIDE (I-01 to I-09) — 9 Tables
    TableSeed("i-1", "I-01", "I", "vacant", "", 0L),
    TableSeed("i-2", "I-02", "I", "vacant", "", 1L),
    TableSeed("i-3", "I-03", "I", "vacant", "", 2L),
    TableSeed("i-4", "I-04", "I", "vacant", "", 3L),
    TableSeed("i-5", "I-05", "I", "vacant", "", 4L),
    TableSeed("i-6", "I-06", "I", "vacant", "", 5L),
    TableSeed("i-7", "I-07", "I", "vacant", "", 6L),
    TableSeed("i-8", "I-08", "I", "vacant", "", 7L),
    TableSeed("i-9", "I-09", "I", "vacant", "", 8L),

    // 2. OS (OS-01 to OS-03) — 3 Tables
    TableSeed("os-1", "OS-01", "OS", "vacant", "", 9L),
    TableSeed("os-2", "OS-02", "OS", "vacant", "", 10L),
    TableSeed("os-3", "OS-03", "OS", "vacant", "", 11L),

    // 3. OUTSIDE (O-01 to O-08) — 8 Tables
    TableSeed("o-1", "O-01", "O", "vacant", "", 12L),
    TableSeed("o-2", "O-02", "O", "vacant", "", 13L),
    TableSeed("o-3", "O-03", "O", "vacant", "", 14L),
    TableSeed("o-4", "O-04", "O", "vacant", "", 15L),
    TableSeed("o-5", "O-05", "O", "vacant", "", 16L),
    TableSeed("o-6", "O-06", "O", "vacant", "", 17L),
    TableSeed("o-7", "O-07", "O", "vacant", "", 18L),
    TableSeed("o-8", "O-08", "O", "vacant", "", 19L)
)

val ZONE_CONFIG: List<Pair<String, String>> = listOf(
    "I" to "Inside (I)",
    "OS" to "OS (OS)",
    "O" to "Outside (O)"
)

val INITIAL_CATEGORY_SEEDS = listOf(
    CategorySeed("cat-coffee", "Coffee", "BAR", "#D97706"),
    CategorySeed("cat-combos", "Combos", "BOTH", "#EBB744"),
    CategorySeed("cat-iced", "Iced Coffee", "BAR", "#0EA5E9"),
    CategorySeed("cat-tea", "Tea & Coolers", "BAR", "#059669"),
    CategorySeed("cat-food", "Food & Bakery", "KITCHEN", "#EA580C"),
    CategorySeed("cat-mains", "Mains & Bowls", "KITCHEN", "#DC2626")
)

val INITIAL_MENU_SEEDS = listOf(
    // ==================== COFFEE (BAR) ====================
    MenuSeed("c-1", "Espresso", 100L, "cat-coffee", ""),
    MenuSeed("c-2", "Doppio", 120L, "cat-coffee", ""),
    MenuSeed("c-3", "Americano (Hot)", 150L, "cat-coffee", ""),
    MenuSeed("c-4", "Flat White", 160L, "cat-coffee", ""),
    MenuSeed("c-5", "Cappuccino", 170L, "cat-coffee", ""),
    MenuSeed("c-6", "Latte (Hot)", 200L, "cat-coffee", ""),
    MenuSeed("c-8", "Hot Chocolate", 170L, "cat-coffee", ""),
    MenuSeed("c-10", "Mocha (Hot)", 220L, "cat-coffee", ""),

    // ==================== COMBOS (BOTH: BAR + KITCHEN) ====================
    MenuSeed("cb-1", "Latte with Croissant", 350L, "cat-combos", "Splits to Barista + Kitchen KOT"),
    MenuSeed("cb-2", "Hot Chocolate with Croissant", 320L, "cat-combos", "Splits to Barista + Kitchen KOT"),
    MenuSeed("cb-3", "Tea with Teacake", 100L, "cat-combos", "Splits to Barista + Kitchen KOT"),

    // ==================== ICED COFFEE (BAR) ====================
    MenuSeed("ic-1", "Americano (Iced)", 150L, "cat-iced", ""),
    MenuSeed("ic-2", "Latte (Iced)", 200L, "cat-iced", ""),
    MenuSeed("ic-3", "Mocha (Iced)", 220L, "cat-iced", ""),
    MenuSeed("ic-4", "Sunset Americano", 170L, "cat-iced", ""),
    MenuSeed("ic-5", "Cranberry Americano", 170L, "cat-iced", ""),
    MenuSeed("ic-6", "Vietnamese Iced Coffee", 180L, "cat-iced", ""),
    MenuSeed("ic-7", "Tonic Americano", 210L, "cat-iced", ""),
    MenuSeed("ic-8", "Red Bull Espresso", 260L, "cat-iced", ""),
    MenuSeed("ic-9", "Cold Coffee", 180L, "cat-iced", ""),
    MenuSeed("ic-10", "Salted Honey Iced Coffee", 180L, "cat-iced", ""),

    // ==================== TEA & COOLERS (BAR) ====================
    MenuSeed("t-1", "Tea", 60L, "cat-tea", ""),
    MenuSeed("t-3", "Kashmiri Kahwa", 90L, "cat-tea", ""),
    MenuSeed("t-4", "Lemon / Orange Iced Tea", 150L, "cat-tea", ""),
    MenuSeed("t-5", "Mint Mojito", 160L, "cat-tea", ""),
    MenuSeed("t-6", "Cranberry Mojito", 160L, "cat-tea", ""),
    MenuSeed("t-7", "Spicy Guava", 160L, "cat-tea", ""),
    MenuSeed("t-8", "Cucumber Cooler", 160L, "cat-tea", ""),
    MenuSeed("t-9", "Roohafza", 150L, "cat-tea", ""),

    // ==================== FOOD & BAKERY (KITCHEN) ====================
    MenuSeed("f-1", "Butter Croissant", 200L, "cat-food", ""),
    MenuSeed("f-2", "Almond Croissant", 230L, "cat-food", ""),
    MenuSeed("f-3", "Fries with Cheese Ball", 200L, "cat-food", ""),
    MenuSeed("f-4", "Cream Cheese Toast (Mushroom & Sauteed Veg)", 240L, "cat-food", ""),
    MenuSeed("f-5", "Garden Pesto Croissant", 310L, "cat-food", ""),
    MenuSeed("f-6", "Loaded Hummus with Jalapeno Sourdough Toast", 250L, "cat-food", ""),
    MenuSeed("f-7", "Mashed Potato", 180L, "cat-food", ""),
    MenuSeed("f-8", "Mushroom Chilli Dry", 210L, "cat-food", ""),

    // ==================== MAINS & BOWLS (KITCHEN) ====================
    MenuSeed("m-1", "Spaghetti Aglio Olio", 300L, "cat-mains", ""),
    MenuSeed("m-2", "Spaghetti Pesto", 320L, "cat-mains", ""),
    MenuSeed("m-3", "Spaghetti Bolognese", 330L, "cat-mains", ""),
    MenuSeed("m-4", "लहसुनी आलू", 180L, "cat-mains", ""),
    MenuSeed("m-5", "खिले-खिले चावल और सुनहरी करी", 320L, "cat-mains", ""),
    MenuSeed("m-6", "हरे-भरे चावल और मलाईदार मशरूम", 310L, "cat-mains", ""),
    MenuSeed("m-7", "खावसा", 190L, "cat-mains", ""),
    MenuSeed("m-8", "समोसा चाट", 140L, "cat-mains", ""),
    MenuSeed("m-9", "आलू टिक्की", 140L, "cat-mains", "")
)

val INITIAL_STOCK_SEEDS = listOf(
    StockSeed("stk-beans", "Coffee Beans (Attikan / Malnad)", 3.0, "pkt", 0.5, 1.0),
    StockSeed("stk-milk", "Full Cream Milk", 6.0, "pkt", 1.0, 2.0),
    StockSeed("stk-cocoa", "DaVinci Cocoa Powder", 1.0, "pkt", 0.25, 0.5),
    StockSeed("stk-cranberry", "Real Cranberry Juice (No Sugar)", 4.0, "btl", 0.5, 1.0),
    StockSeed("stk-irish", "DaVinci Irish Syrup", 1.0, "btl", 0.25, 0.5),
    StockSeed("stk-caramel", "Caramel Sauce", 1.0, "btl", 0.25, 0.5),
    StockSeed("stk-cups", "Takeaway Cups", 80.0, "pcs", 10.0, 20.0)
)

val INITIAL_SOP_SEEDS = listOf(
    SopSeed("sop-1", "Opening", "Espresso machine boiler pressure & group head flush check", true),
    SopSeed("sop-2", "Opening", "Kyoto slow-dripper set to 1 drop/sec", true),
    SopSeed("sop-3", "Opening", "I, OS & O tables wipe + Ghazal playlist ON", false),
    SopSeed("sop-4", "Closing", "Steam wand purge & backflush espresso group", false),
    SopSeed("sop-5", "Closing", "Cash drawer & UPI daily ledger tally", false)
)
