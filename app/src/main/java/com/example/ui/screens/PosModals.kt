package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.CafeTable
import com.example.data.CustomizationOption
import com.example.data.MenuCategory
import com.example.data.MenuItem
import com.example.data.getCustomizationOptionsForItem
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SubtleBorderTeal
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeItemDialog(
    item: MenuItem,
    savedItemOptions: Map<String, List<CustomizationOption>>,
    onAddOptionToItem: (label: String, priceText: String) -> Unit,
    onConfirm: (selectedMods: List<String>, extraNote: String, addonTotal: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val itemOptions = remember(item.name, savedItemOptions) {
        getCustomizationOptionsForItem(item.name, savedItemOptions)
    }
    var selectedOptions by remember(item.id) { mutableStateOf(setOf<CustomizationOption>()) }
    var extraNote by remember(item.id) { mutableStateOf("") }
    var newOptLabel by remember(item.id) { mutableStateOf("") }
    var newOptPrice by remember(item.id) { mutableStateOf("") }

    val addonTotal = selectedOptions.sumOf { it.price }
    val finalPrice = item.price + addonTotal

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CUSTOMIZE ITEM",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GhazalGold
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Base Price: ₹${item.price}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                // ITEM-SPECIFIC OPTIONS CHIPS
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Options for ${item.name}:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemOptions.forEach { option ->
                            val active = selectedOptions.any { it.label == option.label }
                            val chipLabel = if (option.price > 0L) {
                                "${option.label} (+₹${option.price})"
                            } else {
                                option.label
                            }
                            FilterChip(
                                selected = active,
                                onClick = {
                                    selectedOptions = if (active) {
                                        selectedOptions.filterNot { it.label == option.label }.toSet()
                                    } else {
                                        selectedOptions + option
                                    }
                                },
                                label = {
                                    Text(
                                        text = chipLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GhazalGold,
                                    selectedLabelColor = OnGhazalGold
                                ),
                                modifier = Modifier.testTag("option_${option.label.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }

                // ADD NEW CUSTOM OPTION SPECIFIC TO THIS MENU ITEM
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepTealObsidian)
                        .border(1.dp, SubtleBorderTeal, RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "+ Is item ke liye naya option jodein (e.g. Hazelnut Syrup +₹30):",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newOptLabel,
                            onValueChange = { newOptLabel = it.take(50) },
                            placeholder = { Text("Option name", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("new_item_option_label"),
                            colors = posInputColors(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = newOptPrice,
                            onValueChange = { newOptPrice = it.filter { ch -> ch.isDigit() }.take(4) },
                            placeholder = { Text("₹0", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .size(width = 74.dp, height = 56.dp)
                                .testTag("new_item_option_price"),
                            colors = posInputColors(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Button(
                            onClick = {
                                if (newOptLabel.isNotBlank()) {
                                    onAddOptionToItem(newOptLabel, newOptPrice)
                                    newOptLabel = ""
                                    newOptPrice = ""
                                }
                            },
                            enabled = newOptLabel.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GhazalGold.copy(alpha = 0.2f),
                                contentColor = GhazalGoldBright
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_item_option_button")
                        ) {
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // MANUAL FREE-TEXT NOTE
                OutlinedTextField(
                    value = extraNote,
                    onValueChange = { extraNote = it.take(80) },
                    placeholder = { Text("Special note (e.g. Serve with hot water, Extra crisp...)", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customize_special_note_input"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(14.dp)
                )

                // ADD TO ORDER BUTTON
                Button(
                    onClick = {
                        val optionLabels = selectedOptions.map { opt ->
                            if (opt.price > 0L) "${opt.label} +₹${opt.price}" else opt.label
                        }
                        onConfirm(optionLabels, extraNote, addonTotal)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_customize_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold)
                ) {
                    Text(
                        text = "Add to Table • ₹$finalPrice",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun ShiftTableDialog(
    sourceTable: CafeTable,
    tables: List<CafeTable>,
    onSelectTarget: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val targets = remember(tables, sourceTable.id) { tables.filter { it.id != sourceTable.id } }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Shift ${sourceTable.name} To:",
                        style = MaterialTheme.typography.titleLarge,
                        color = GhazalGoldBright
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                targets.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { target ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DeepTealObsidian)
                                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(14.dp))
                                    .clickable { onSelectTarget(target.id) }
                                    .padding(12.dp)
                                    .testTag("shift_target_${target.id}")
                            ) {
                                Text(target.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = "${target.zone} • ${target.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun AddMenuItemDialog(
    categories: List<MenuCategory>,
    existingItem: MenuItem? = null,
    onSave: (name: String, priceText: String, categoryId: String, note: String) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var name by remember(existingItem) { mutableStateOf(existingItem?.name ?: "") }
    var price by remember(existingItem) { mutableStateOf(existingItem?.price?.toString() ?: "") }
    var selectedCatId by remember(existingItem) {
        mutableStateOf(existingItem?.categoryId ?: categories.firstOrNull()?.id ?: "cat-coffee")
    }
    var note by remember(existingItem) { mutableStateOf(existingItem?.note ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existingItem == null) "Add New Menu Item" else "Edit Menu Item",
                        style = MaterialTheme.typography.titleLarge,
                        color = GhazalGoldBright
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(100) },
                    label = { Text("Item Name") },
                    placeholder = { Text("e.g. Zafrani Chai") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_item_name_input"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Price (₹)") },
                    placeholder = { Text("e.g. 120") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("new_item_price_input"),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(14.dp)
                )

                Text("Category & KDS Station", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text("${cat.name} (${cat.station})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(240) },
                    label = { Text("Recipe / KDS Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (existingItem != null && onDelete != null) {
                        Button(
                            onClick = {
                                onDelete()
                                onDismiss()
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("delete_menu_item_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoseCrimson.copy(alpha = 0.2f),
                                contentColor = RoseCrimson
                            )
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete menu item")
                        }
                    }
                    Button(
                        onClick = {
                            onSave(name, price, selectedCatId, note)
                            if (name.isNotBlank() && price.toLongOrNull() != null) onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_menu_item_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold)
                    ) {
                        Text(
                            text = if (existingItem == null) "Save Item to Menu" else "Update Item",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditCategoriesAndModifiersDialog(
    categories: List<MenuCategory>,
    modifiers: List<String>,
    onAddCategory: (name: String, station: String) -> Unit,
    onDeleteCategory: (categoryId: String) -> Unit,
    onAddModifier: (String) -> Unit,
    onRemoveModifier: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newCatName by remember { mutableStateOf("") }
    var newCatStation by remember { mutableStateOf("Barista") }
    var newModText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Categories & Modifiers", style = MaterialTheme.typography.titleLarge, color = GhazalGoldBright)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Text("Categories (Station Routing)", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it.take(60) },
                    placeholder = { Text("New Category Name...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = posInputColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = newCatStation == "Barista",
                        onClick = { newCatStation = "Barista" },
                        label = { Text("Barista") }
                    )
                    FilterChip(
                        selected = newCatStation == "Kitchen",
                        onClick = { newCatStation = "Kitchen" },
                        label = { Text("Kitchen") }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            if (newCatName.isNotBlank()) {
                                onAddCategory(newCatName, newCatStation)
                                newCatName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Add")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${cat.name} (${cat.station})", style = MaterialTheme.typography.bodyMedium)
                            IconButton(
                                onClick = { onDeleteCategory(cat.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete category", tint = RoseCrimson, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorderTeal)

                Text("Customize Preset Tags", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newModText,
                        onValueChange = { newModText = it.take(40) },
                        placeholder = { Text("Almond Milk, Extra Ginger...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = posInputColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (newModText.isNotBlank()) {
                                onAddModifier(newModText)
                                newModText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Add")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    modifiers.forEach { mod ->
                        InputChip(
                            selected = false,
                            onClick = { onRemoveModifier(mod) },
                            label = { Text(mod, style = MaterialTheme.typography.labelMedium) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove $mod",
                                    tint = RoseCrimson,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun posInputColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GhazalGold,
    unfocusedBorderColor = SubtleBorderTeal,
    focusedContainerColor = DeepTealObsidian,
    unfocusedContainerColor = DeepTealObsidian
)
