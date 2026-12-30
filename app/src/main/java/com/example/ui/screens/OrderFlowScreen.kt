package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CafePosSnapshot
import com.example.data.CafeTable
import com.example.data.CustomizationOption
import com.example.data.DraftOrderItem
import com.example.data.MenuCategory
import com.example.data.MenuItem
import com.example.data.ZONE_CONFIG
import com.example.data.getCustomizationOptionsForItem
import com.example.data.splitComboItemForKot
import com.example.ui.theme.AmberRunning
import com.example.ui.theme.AmberRunningContainer
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldActionGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.GhazalGoldContainer
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.KitchenOrange
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseActionRed
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SubtleBorderTeal

private data class ModalTarget(
    val menuItem: MenuItem,
    val station: String,
    val editingDraft: DraftOrderItem? = null
)

@Composable
fun OrderFlowScreen(
    snapshot: CafePosSnapshot,
    orderStep: Int,
    draftItems: List<DraftOrderItem>,
    selectedTableId: String?,
    selectedCategoryId: String,
    searchQuery: String,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddConfirmedDraftItem: (MenuItem, String, List<CustomizationOption>, String, Boolean) -> Unit,
    onUpdateConfirmedDraftItem: (String, List<CustomizationOption>, String, Boolean) -> Unit,
    onRemoveLastDraftForMenu: (String) -> Unit,
    onRemoveDraftItem: (String) -> Unit,
    onClearDraft: () -> Unit,
    onAddPermanentOption: (menuItemName: String, label: String, priceText: String, currentOptions: List<CustomizationOption>) -> Unit,
    onSaveCustomRules: (menuItemName: String, updatedOptions: List<CustomizationOption>, successMessage: String) -> Unit,
    onAddMenuItem: (name: String, priceText: String, categoryId: String, station: String) -> Unit,
    onDeleteMenuItem: (menuItemId: String) -> Unit,
    onSelectTable: (String) -> Unit,
    onGoToStep: (Int) -> Unit,
    onSubmitPaymentChoice: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Streamlined 3-Step Progress Bar
        OrderStepHeader(
            currentStep = orderStep,
            draftCount = draftItems.size,
            selectedTableName = snapshot.tables.firstOrNull { it.id == selectedTableId }?.name,
            onStepClick = { step ->
                if (step < orderStep) onGoToStep(step)
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (orderStep) {
                1 -> Step1MenuWithImmediateCustomization(
                    snapshot = snapshot,
                    draftItems = draftItems,
                    selectedCategoryId = selectedCategoryId,
                    searchQuery = searchQuery,
                    onSelectCategory = onSelectCategory,
                    onSearchChange = onSearchChange,
                    onConfirmNewItem = onAddConfirmedDraftItem,
                    onConfirmEditItem = onUpdateConfirmedDraftItem,
                    onRemoveLastForMenu = onRemoveLastDraftForMenu,
                    onRemoveDraftItem = onRemoveDraftItem,
                    onClearDraft = onClearDraft,
                    onAddPermanentOption = onAddPermanentOption,
                    onSaveCustomRules = onSaveCustomRules,
                    onAddMenuItem = onAddMenuItem,
                    onDeleteMenuItem = onDeleteMenuItem,
                    onNextSelectTable = { onGoToStep(2) }
                )
                2 -> Step2SelectTable(
                    snapshot = snapshot,
                    selectedTableId = selectedTableId,
                    onSelectTable = onSelectTable,
                    onBack = { onGoToStep(1) },
                    onNext = { onGoToStep(3) }
                )
                else -> Step3PaymentAndKot(
                    snapshot = snapshot,
                    draftItems = draftItems,
                    selectedTable = snapshot.tables.firstOrNull { it.id == selectedTableId },
                    onBack = { onGoToStep(2) },
                    onSubmitPaymentChoice = onSubmitPaymentChoice
                )
            }
        }
    }
}

@Composable
private fun OrderStepHeader(
    currentStep: Int,
    draftCount: Int,
    selectedTableName: String?,
    onStepClick: (Int) -> Unit
) {
    val steps = listOf(
        1 to "Items",
        2 to "Table",
        3 to "Send KOT"
    )
    Surface(
        color = MidnightSlate,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, SubtleBorderTeal)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEach { (stepNum, label) ->
                val active = stepNum == currentStep
                val done = stepNum < currentStep
                val badge = when (stepNum) {
                    1 -> if (draftCount > 0) " ($draftCount)" else ""
                    2 -> if (selectedTableName != null) " ($selectedTableName)" else ""
                    else -> ""
                }
                val bg = when {
                    active -> GhazalGold
                    done -> EmeraldContainer
                    else -> DeepTealObsidian
                }
                val fg = when {
                    active -> OnGhazalGold
                    done -> EmeraldMint
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .border(
                            1.dp,
                            when {
                                active -> GhazalGold
                                done -> EmeraldMint.copy(alpha = 0.45f)
                                else -> SubtleBorderTeal
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(enabled = done) { onStepClick(stepNum) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("order_step_tab_$stepNum"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$stepNum. $label$badge",
                        fontSize = 11.sp,
                        fontWeight = if (active || done) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun Step1MenuWithImmediateCustomization(
    snapshot: CafePosSnapshot,
    draftItems: List<DraftOrderItem>,
    selectedCategoryId: String,
    searchQuery: String,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onConfirmNewItem: (MenuItem, String, List<CustomizationOption>, String, Boolean) -> Unit,
    onConfirmEditItem: (String, List<CustomizationOption>, String, Boolean) -> Unit,
    onRemoveLastForMenu: (String) -> Unit,
    onRemoveDraftItem: (String) -> Unit,
    onClearDraft: () -> Unit,
    onAddPermanentOption: (String, String, String, List<CustomizationOption>) -> Unit,
    onSaveCustomRules: (String, List<CustomizationOption>, String) -> Unit,
    onAddMenuItem: (name: String, priceText: String, categoryId: String, station: String) -> Unit,
    onDeleteMenuItem: (menuItemId: String) -> Unit,
    onNextSelectTable: () -> Unit
) {
    var modalTarget by remember { mutableStateOf<ModalTarget?>(null) }
    var isEditMenuMode by remember { mutableStateOf(false) }
    var showAddMenuDialog by remember { mutableStateOf(false) }
    var menuItemToDelete by remember { mutableStateOf<MenuItem?>(null) }

    val categoryMap = remember(snapshot.categories) {
        snapshot.categories.associateBy { it.id }
    }
    val draftCountByMenuId = remember(draftItems) {
        draftItems.groupingBy { it.menuItem.id }.eachCount()
    }
    val filteredMenu = remember(snapshot.menuItems, selectedCategoryId, searchQuery) {
        val q = searchQuery.trim().lowercase()
        snapshot.menuItems.filter { item ->
            val catOk = selectedCategoryId == "all" || item.categoryId == selectedCategoryId
            val queryOk = q.isEmpty() || item.name.lowercase().contains(q)
            catOk && queryOk
        }
    }
    val draftTotal = remember(draftItems) { draftItems.sumOf { it.totalPrice } }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + Menu Controls + Categories
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditMenuMode) "Edit Menu Mode" else "Tap any item to customize",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isEditMenuMode) RoseCrimson else GhazalGoldBright
                    )
                    Text(
                        text = if (isEditMenuMode) {
                            "Ordering paused • Tap trash to delete"
                        } else {
                            "Use − or ✕ to deselect items"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showAddMenuDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, EmeraldMint.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .testTag("add_menu_item_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add menu item",
                                tint = EmeraldMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Add Item",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldMint
                            )
                        }
                    }
                    Surface(
                        onClick = { isEditMenuMode = !isEditMenuMode },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isEditMenuMode) RoseActionRed else ElevatedCardTeal,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                1.dp,
                                if (isEditMenuMode) RoseCrimson else SubtleBorderTeal,
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("edit_menu_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isEditMenuMode) Icons.Rounded.Check else Icons.Rounded.Edit,
                                contentDescription = if (isEditMenuMode) "Done editing menu" else "Edit menu",
                                tint = if (isEditMenuMode) Color.White else GhazalGoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isEditMenuMode) "Done" else "Edit Menu",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isEditMenuMode) Color.White else GhazalGoldBright
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search coffee, croissant, pasta, चाट...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search menu") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("step1_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GhazalGold,
                    unfocusedBorderColor = SubtleBorderTeal,
                    focusedContainerColor = MidnightSlate,
                    unfocusedContainerColor = MidnightSlate
                ),
                shape = RoundedCornerShape(14.dp)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == "all",
                        onClick = { onSelectCategory("all") },
                        label = { Text("All (${snapshot.menuItems.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GhazalGold,
                            selectedLabelColor = OnGhazalGold
                        ),
                        modifier = Modifier.testTag("cat_chip_all")
                    )
                }
                items(snapshot.categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { onSelectCategory(cat.id) },
                        label = { Text(cat.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GhazalGold,
                            selectedLabelColor = OnGhazalGold
                        ),
                        modifier = Modifier.testTag("cat_chip_${cat.id}")
                    )
                }
            }
        }

        // Menu Grid with amber selected highlights + direct `−` deselect button
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredMenu, key = { it.id }) { item ->
                val cat = categoryMap[item.categoryId]
                val station = item.station.ifBlank { cat?.station ?: "BAR" }.uppercase()
                val addedCount = draftCountByMenuId[item.id] ?: 0
                val isSelected = addedCount > 0 && !isEditMenuMode
                val stationColor = when (station) {
                    "BOTH" -> GhazalGoldBright
                    "KITCHEN" -> KitchenOrange
                    else -> SkyPaidBlue
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            when {
                                isEditMenuMode -> RoseContainer.copy(alpha = 0.25f)
                                isSelected -> AmberRunningContainer.copy(alpha = 0.65f)
                                else -> MidnightSlate
                            }
                        )
                        .border(
                            width = if (isSelected || isEditMenuMode) 1.5.dp else 1.dp,
                            color = when {
                                isEditMenuMode -> RoseCrimson.copy(alpha = 0.55f)
                                isSelected -> AmberRunning
                                else -> SubtleBorderTeal
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !isEditMenuMode) {
                            modalTarget = ModalTarget(menuItem = item, station = station)
                        }
                        .padding(11.dp)
                        .testTag("menu_card_${item.id}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(stationColor.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = station,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = stationColor
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AmberRunning)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("selected_badge_${item.id}")
                            ) {
                                Text(
                                    text = "$addedCount selected",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepTealObsidian
                                )
                            }
                        }
                    }

                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = IvoryCream,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.height(40.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "₹${item.price}",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = GhazalGoldBright
                        )
                        if (isEditMenuMode) {
                            IconButton(
                                onClick = { menuItemToDelete = item },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RoseActionRed)
                                    .testTag("delete_menu_item_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete ${item.name}",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    // Direct − Deselect button on card corner
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(RoseContainer)
                                            .border(1.dp, RoseCrimson.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                            .clickable { onRemoveLastForMenu(item.id) }
                                            .testTag("deselect_one_${item.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Remove one ${item.name}",
                                            tint = RoseCrimson,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GhazalGoldContainer)
                                        .border(1.dp, GhazalGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add ${item.name}",
                                        tint = GhazalGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Confirmed Draft Items Strip (with Edit & Deselect ✕)
        if (draftItems.isNotEmpty()) {
            Surface(
                color = ElevatedCardTeal,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, AmberRunning.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Confirmed Draft (${draftItems.size}) • ₹$draftTotal",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GhazalGoldBright
                        )
                        Text(
                            text = "Clear All",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoseCrimson,
                            modifier = Modifier
                                .clickable { onClearDraft() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("clear_draft_button")
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(draftItems, key = { it.draftId }) { draft ->
                            val modSummary = if (draft.isNoneSelected) {
                                "[None]"
                            } else {
                                "[${draft.modifiersList.joinToString(", ")}]"
                            }
                            Row(
                                modifier = Modifier
                                    .widthIn(min = 190.dp, max = 260.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MidnightSlate)
                                    .border(1.dp, AmberRunning.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("draft_strip_item_${draft.draftId}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${draft.menuItem.name} • ₹${draft.totalPrice}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IvoryCream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = modSummary,
                                        fontSize = 10.sp,
                                        color = if (draft.isNoneSelected) MaterialTheme.colorScheme.onSurfaceVariant else GhazalGoldBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        modalTarget = ModalTarget(
                                            menuItem = draft.menuItem,
                                            station = draft.station,
                                            editingDraft = draft
                                        )
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(GhazalGoldContainer)
                                        .testTag("edit_draft_${draft.draftId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit ${draft.menuItem.name}",
                                        tint = GhazalGoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveDraftItem(draft.draftId) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(RoseContainer)
                                        .testTag("remove_draft_${draft.draftId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove ${draft.menuItem.name}",
                                        tint = RoseCrimson,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Single Streamlined Primary Button Bar
        Surface(
            color = MidnightSlate,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, SubtleBorderTeal)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                val countLabel = if (draftItems.size == 1) "1 item" else "${draftItems.size} items"
                Button(
                    onClick = onNextSelectTable,
                    enabled = draftItems.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GhazalGold,
                        contentColor = OnGhazalGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("next_select_table_button")
                ) {
                    Text(
                        text = if (draftItems.isEmpty()) {
                            "Select & Customize Items to Continue"
                        } else {
                            "Next: Select Table ($countLabel)"
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (draftItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    // Immediate Mandatory Customization Modal (Add OR Edit)
    modalTarget?.let { target ->
        ImmediateItemCustomizationDialog(
            menuItem = target.menuItem,
            station = target.station,
            editingDraft = target.editingDraft,
            savedOverrides = snapshot.itemCustomOptions,
            customRules = snapshot.itemCustomRules,
            onSaveNewPermanentOption = { label, priceText, currentOptions ->
                onAddPermanentOption(target.menuItem.name, label, priceText, currentOptions)
            },
            onSaveCustomRules = { updatedOptions, msg ->
                onSaveCustomRules(target.menuItem.name, updatedOptions, msg)
            },
            onConfirm = { options, note, isNone ->
                val editing = target.editingDraft
                if (editing != null) {
                    onConfirmEditItem(editing.draftId, options, note, isNone)
                } else {
                    onConfirmNewItem(target.menuItem, target.station, options, note, isNone)
                }
                modalTarget = null
            },
            onDismiss = { modalTarget = null }
        )
    }

    if (showAddMenuDialog) {
        AddMenuItemDialog(
            categories = snapshot.categories,
            onSave = { name, priceText, categoryId, station ->
                onAddMenuItem(name, priceText, categoryId, station)
                showAddMenuDialog = false
            },
            onDismiss = { showAddMenuDialog = false }
        )
    }

    menuItemToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { menuItemToDelete = null },
            containerColor = MidnightSlate,
            title = {
                Text("Delete Menu Item?", fontWeight = FontWeight.Bold, color = IvoryCream)
            },
            text = {
                Text(
                    text = "Permanently remove \"${target.name}\" (₹${target.price}) from the Cafe Ghazal menu?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMenuItem(target.id)
                        menuItemToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseActionRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_menu_item_button")
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { menuItemToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMenuItemDialog(
    categories: List<MenuCategory>,
    onSave: (name: String, priceText: String, categoryId: String, station: String) -> Unit,
    onDismiss: () -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf("") }
    val defaultCat = categories.firstOrNull { it.name.equals("Coffee", ignoreCase = true) } ?: categories.firstOrNull()
    var selectedCategoryId by remember { mutableStateOf(defaultCat?.id ?: "cat-coffee") }
    var selectedStation by remember { mutableStateOf((defaultCat?.station ?: "BAR").uppercase()) }

    val canSave = itemName.trim().isNotEmpty() && itemPrice.trim().toLongOrNull() != null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp)
                .border(1.dp, EmeraldMint.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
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
                    Text(
                        text = "Add Menu Item",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldMint
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close add menu item dialog", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it.take(100) },
                    label = { Text("Item Name (English / हिंदी)") },
                    placeholder = { Text("e.g., Hazelnut Latte / मसाला चाय") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_menu_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GhazalGold,
                        unfocusedBorderColor = SubtleBorderTeal,
                        focusedContainerColor = DeepTealObsidian,
                        unfocusedContainerColor = DeepTealObsidian
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = itemPrice,
                    onValueChange = { s -> itemPrice = s.filter { it.isDigit() }.take(5) },
                    label = { Text("Price (₹)") },
                    placeholder = { Text("e.g., 180") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_menu_price_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GhazalGold,
                        unfocusedBorderColor = SubtleBorderTeal,
                        focusedContainerColor = DeepTealObsidian,
                        unfocusedContainerColor = DeepTealObsidian
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val selected = selectedCategoryId == cat.id
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedCategoryId = cat.id
                                    selectedStation = cat.station.uppercase().let {
                                        if (it in listOf("BAR", "KITCHEN", "BOTH")) it else "BAR"
                                    }
                                },
                                label = { Text(cat.name, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GhazalGold,
                                    selectedLabelColor = OnGhazalGold
                                ),
                                modifier = Modifier.testTag("add_menu_cat_${cat.id}")
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "KOT Station",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val stations = listOf(
                            "BAR" to "BAR",
                            "KITCHEN" to "KITCHEN",
                            "BOTH" to "BOTH (Combo)"
                        )
                        stations.forEach { (key, label) ->
                            val selected = selectedStation == key
                            val activeColor = when (key) {
                                "KITCHEN" -> KitchenOrange
                                "BOTH" -> GhazalGold
                                else -> SkyPaidBlue
                            }
                            Surface(
                                onClick = { selectedStation = key },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) activeColor else DeepTealObsidian,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(1.dp, if (selected) activeColor else SubtleBorderTeal, RoundedCornerShape(10.dp))
                                    .testTag("add_menu_station_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) DeepTealObsidian else IvoryCream,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorderTeal)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.85f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onSave(itemName, itemPrice, selectedCategoryId, selectedStation) },
                        enabled = canSave,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(48.dp)
                            .testTag("save_new_menu_item_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldActionGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Save Item", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImmediateItemCustomizationDialog(
    menuItem: MenuItem,
    station: String,
    editingDraft: DraftOrderItem?,
    savedOverrides: Map<String, List<CustomizationOption>>,
    customRules: Map<String, List<CustomizationOption>>,
    onSaveNewPermanentOption: (label: String, priceText: String, currentOptions: List<CustomizationOption>) -> Unit,
    onSaveCustomRules: (updatedOptions: List<CustomizationOption>, successMessage: String) -> Unit,
    onConfirm: (selectedOptions: List<CustomizationOption>, customNote: String, isNoneSelected: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val options = remember(menuItem.name, savedOverrides, customRules) {
        getCustomizationOptionsForItem(menuItem.name, savedOverrides, customRules)
    }

    var selectedOptions by remember(editingDraft?.draftId, menuItem.id) {
        mutableStateOf(editingDraft?.selectedOptions ?: emptyList())
    }
    var customNote by remember(editingDraft?.draftId, menuItem.id) {
        mutableStateOf(editingDraft?.customNote ?: "")
    }
    var isNoneSelected by remember(editingDraft?.draftId, menuItem.id) {
        mutableStateOf(editingDraft?.isNoneSelected ?: false)
    }

    var isEditOptionsMode by remember(menuItem.id) { mutableStateOf(false) }
    var editingOptIndex by remember(menuItem.id) { mutableStateOf<Int?>(null) }
    var editOptLabel by remember { mutableStateOf("") }
    var editOptPrice by remember { mutableStateOf("") }

    var showAddNewOpt by remember { mutableStateOf(false) }
    var newOptLabel by remember { mutableStateOf("") }
    var newOptPrice by remember { mutableStateOf("") }

    val canConfirm = isNoneSelected || selectedOptions.isNotEmpty() || customNote.trim().isNotEmpty()
    val addonTotal = if (isNoneSelected) 0L else selectedOptions.sumOf { it.price }
    val finalItemTotal = menuItem.price + addonTotal

    val stationColor = when (station.uppercase()) {
        "BOTH" -> GhazalGoldBright
        "KITCHEN" -> KitchenOrange
        else -> SkyPaidBlue
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 460.dp)
                .border(1.dp, GhazalGold.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (editingDraft != null) "EDIT CUSTOMIZATION" else "CUSTOMIZE ITEM",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GhazalGoldBright,
                                letterSpacing = 0.6.sp
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(stationColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(station, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = stationColor)
                            }
                        }
                        Text(
                            text = menuItem.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = IvoryCream
                        )
                        Text(
                            text = "Base ₹${menuItem.price}" + if (addonTotal > 0L) " + ₹$addonTotal = ₹$finalItemTotal" else "",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFont,
                            color = GhazalGoldBright
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_customize_modal_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Mandatory Prompt Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (canConfirm) EmeraldContainer else AmberRunningContainer)
                        .border(
                            1.dp,
                            if (canConfirm) EmeraldMint.copy(alpha = 0.45f) else AmberRunning.copy(alpha = 0.45f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (canConfirm) {
                            if (isNoneSelected) "✓ Regular (None) selected — ready to confirm"
                            else "✓ Customization selected — ready to confirm"
                        } else {
                            "Required: Pick modifier(s), type a note, or tap None (Regular)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (canConfirm) EmeraldMint else AmberRunning
                    )
                }

                // Item-Specific Modifier Chips + Edit Options Mode
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Options for ${menuItem.name}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            onClick = {
                                isEditOptionsMode = !isEditOptionsMode
                                editingOptIndex = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isEditOptionsMode) EmeraldContainer else ElevatedCardTeal,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(
                                    1.dp,
                                    if (isEditOptionsMode) EmeraldMint.copy(alpha = 0.6f) else GhazalGold.copy(alpha = 0.45f),
                                    RoundedCornerShape(10.dp)
                                )
                                .testTag("modal_edit_options_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isEditOptionsMode) Icons.Rounded.Check else Icons.Rounded.Edit,
                                    contentDescription = if (isEditOptionsMode) "Done editing options" else "Edit saved options",
                                    tint = if (isEditOptionsMode) EmeraldMint else GhazalGoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isEditOptionsMode) "Done" else "Edit Options",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEditOptionsMode) EmeraldMint else GhazalGoldBright
                                )
                            }
                        }
                    }

                    if (options.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DeepTealObsidian)
                                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "No saved options for this item. Add one below or tap None (Regular).",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (!isEditOptionsMode) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            options.forEach { opt ->
                                val selected = selectedOptions.any { it.label.equals(opt.label, ignoreCase = true) }
                                val labelText = if (opt.price > 0L) "${opt.label} +₹${opt.price}" else opt.label
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedOptions = if (selected) {
                                            selectedOptions.filterNot { it.label.equals(opt.label, ignoreCase = true) }
                                        } else {
                                            selectedOptions + opt
                                        }
                                        isNoneSelected = false
                                    },
                                    label = { Text(labelText, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GhazalGold,
                                        selectedLabelColor = OnGhazalGold
                                    ),
                                    modifier = Modifier.testTag("modal_mod_${opt.label}")
                                )
                            }
                        }
                    } else {
                        // Edit Options Mode: Inline label/price edit + Save ✓ + Delete permanently
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            options.forEachIndexed { idx, opt ->
                                val isEditingThis = editingOptIndex == idx
                                if (isEditingThis) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DeepTealObsidian)
                                            .border(1.dp, GhazalGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = editOptLabel,
                                            onValueChange = { editOptLabel = it.take(50) },
                                            label = { Text("Label", fontSize = 10.sp) },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1.45f)
                                                .testTag("edit_opt_label_input_$idx"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GhazalGold,
                                                unfocusedBorderColor = SubtleBorderTeal,
                                                focusedContainerColor = MidnightSlate,
                                                unfocusedContainerColor = MidnightSlate
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        OutlinedTextField(
                                            value = editOptPrice,
                                            onValueChange = { s -> editOptPrice = s.filter { it.isDigit() }.take(4) },
                                            label = { Text("+₹", fontSize = 10.sp) },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier
                                                .weight(0.75f)
                                                .testTag("edit_opt_price_input_$idx"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GhazalGold,
                                                unfocusedBorderColor = SubtleBorderTeal,
                                                focusedContainerColor = MidnightSlate,
                                                unfocusedContainerColor = MidnightSlate
                                            ),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        IconButton(
                                            onClick = {
                                                val cleanLabel = editOptLabel.trim()
                                                if (cleanLabel.isNotEmpty()) {
                                                    val parsedPrice = editOptPrice.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                                                    val updatedOpt = CustomizationOption(cleanLabel, parsedPrice)
                                                    val updatedList = options.toMutableList().apply { set(idx, updatedOpt) }
                                                    selectedOptions = selectedOptions.map { sel ->
                                                        if (sel.label.equals(opt.label, ignoreCase = true)) updatedOpt else sel
                                                    }
                                                    onSaveCustomRules(updatedList, "Option updated: $cleanLabel")
                                                    editingOptIndex = null
                                                }
                                            },
                                            modifier = Modifier.testTag("save_opt_edit_$idx")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Save option edit",
                                                tint = EmeraldMint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { editingOptIndex = null },
                                            modifier = Modifier.testTag("cancel_opt_edit_$idx")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Cancel option edit",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DeepTealObsidian)
                                            .border(1.dp, SubtleBorderTeal, RoundedCornerShape(12.dp))
                                            .padding(start = 12.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = opt.label,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = IvoryCream,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (opt.price > 0L) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(GhazalGoldContainer)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "+₹${opt.price}",
                                                        fontSize = 10.sp,
                                                        fontFamily = JetBrainsMonoFont,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GhazalGoldBright
                                                    )
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    editingOptIndex = idx
                                                    editOptLabel = opt.label
                                                    editOptPrice = if (opt.price > 0L) opt.price.toString() else ""
                                                },
                                                modifier = Modifier.testTag("start_edit_opt_$idx")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Edit ${opt.label}",
                                                    tint = GhazalGoldBright,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val updatedList = options.toMutableList().apply { removeAt(idx) }
                                                    selectedOptions = selectedOptions.filterNot {
                                                        it.label.equals(opt.label, ignoreCase = true)
                                                    }
                                                    onSaveCustomRules(updatedList, "Removed option: ${opt.label}")
                                                    if (editingOptIndex == idx) editingOptIndex = null
                                                },
                                                modifier = Modifier.testTag("delete_opt_$idx")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Delete ${opt.label}",
                                                    tint = RoseCrimson,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Explicit "None (Regular)" Button
                OutlinedButton(
                    onClick = {
                        selectedOptions = emptyList()
                        customNote = ""
                        isNoneSelected = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("modal_none_regular_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isNoneSelected) EmeraldMint else Color.Transparent,
                        contentColor = if (isNoneSelected) DeepTealObsidian else EmeraldMint
                    )
                ) {
                    if (isNoneSelected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text("None (Regular)", fontWeight = FontWeight.ExtraBold)
                }

                // Custom Note Input
                OutlinedTextField(
                    value = customNote,
                    onValueChange = {
                        customNote = it.take(120)
                        if (it.isNotBlank()) isNoneSelected = false
                    },
                    label = { Text("Custom Note (optional)") },
                    placeholder = { Text("e.g., extra hot, less sweet, cut in half...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("modal_custom_note_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GhazalGold,
                        unfocusedBorderColor = SubtleBorderTeal,
                        focusedContainerColor = DeepTealObsidian,
                        unfocusedContainerColor = DeepTealObsidian
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                // Permanent Custom Option Creator for this Item
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showAddNewOpt = !showAddNewOpt },
                        modifier = Modifier.testTag("modal_toggle_new_option")
                    ) {
                        Icon(
                            imageVector = if (showAddNewOpt) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = GhazalGoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showAddNewOpt) "Hide" else "Save New Permanent Option",
                            fontSize = 11.sp,
                            color = GhazalGoldBright
                        )
                    }
                }

                if (showAddNewOpt) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newOptLabel,
                            onValueChange = { newOptLabel = it.take(50) },
                            label = { Text("Option") },
                            placeholder = { Text("Hazelnut") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GhazalGold,
                                unfocusedBorderColor = SubtleBorderTeal,
                                focusedContainerColor = DeepTealObsidian,
                                unfocusedContainerColor = DeepTealObsidian
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                        OutlinedTextField(
                            value = newOptPrice,
                            onValueChange = { s -> newOptPrice = s.filter { it.isDigit() }.take(4) },
                            label = { Text("+₹") },
                            placeholder = { Text("30") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.7f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GhazalGold,
                                unfocusedBorderColor = SubtleBorderTeal,
                                focusedContainerColor = DeepTealObsidian,
                                unfocusedContainerColor = DeepTealObsidian
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Button(
                            onClick = {
                                if (newOptLabel.isNotBlank()) {
                                    onSaveNewPermanentOption(newOptLabel, newOptPrice, options)
                                    newOptLabel = ""
                                    newOptPrice = ""
                                    showAddNewOpt = false
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorderTeal)

                // Cancel vs Strictly Guarded Confirm & Add Item
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.85f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { onConfirm(selectedOptions, customNote, isNoneSelected) },
                        enabled = canConfirm,
                        modifier = Modifier
                            .weight(1.45f)
                            .height(50.dp)
                            .testTag("modal_confirm_add_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GhazalGold,
                            contentColor = OnGhazalGold
                        )
                    ) {
                        Text(
                            text = if (editingDraft != null) {
                                "Save Changes • ₹$finalItemTotal"
                            } else {
                                "Confirm & Add • ₹$finalItemTotal"
                            },
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Step2SelectTable(
    snapshot: CafePosSnapshot,
    selectedTableId: String?,
    onSelectTable: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val selectedTable = snapshot.tables.firstOrNull { it.id == selectedTableId }
    val selectedIsOccupied = selectedTable != null &&
        (selectedTable.status == "occupied" || snapshot.orderItems.any { it.tableId == selectedTable.id })

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Step 2: Select Table",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GhazalGoldBright
                )
                Text(
                    text = "Grey = Vacant • Amber = Pending/Unpaid • Green = Served/Paid",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selectedTable != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedIsOccupied) AmberRunningContainer else EmeraldContainer)
                        .border(
                            1.dp,
                            if (selectedIsOccupied) AmberRunning.copy(alpha = 0.5f) else EmeraldMint.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (selectedIsOccupied) {
                            "${selectedTable.name} is occupied — this order will be sent as an ADD-ON KOT."
                        } else {
                            "${selectedTable.name} is vacant — starting a NEW ORDER."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectedIsOccupied) AmberRunning else EmeraldMint
                    )
                }
            }

            ZONE_CONFIG.forEach { (zone, label) ->
                val zoneTables = snapshot.tables.filter { it.zone == zone }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "$label (${zoneTables.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    zoneTables.chunked(3).forEach { rowTables ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowTables.forEach { table ->
                                val tItems = snapshot.orderItems.filter { it.tableId == table.id }
                                val tKots = snapshot.kotLogs.filter { it.tableId == table.id }
                                val isOccupied = table.status == "occupied" || tItems.isNotEmpty()
                                val hasUnpaid = tItems.any { !it.paid }
                                val isFullyPaid = isOccupied && !hasUnpaid && tItems.isNotEmpty()
                                val allKotsServed = isOccupied && tKots.isNotEmpty() && tKots.all { it.served }
                                val isEmerald = isFullyPaid || allKotsServed
                                val isSelected = table.id == selectedTableId

                                val bg = when {
                                    isEmerald -> EmeraldContainer
                                    isOccupied -> AmberRunningContainer
                                    else -> MidnightSlate
                                }
                                val borderCol = when {
                                    isSelected -> GhazalGoldBright
                                    isEmerald -> EmeraldMint.copy(alpha = 0.65f)
                                    isOccupied -> AmberRunning.copy(alpha = 0.65f)
                                    else -> SubtleBorderTeal
                                }
                                val labelCol = when {
                                    isEmerald -> EmeraldMint
                                    isOccupied -> AmberRunning
                                    else -> IvoryCream
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bg)
                                        .border(if (isSelected) 2.2.dp else 1.dp, borderCol, RoundedCornerShape(14.dp))
                                        .clickable { onSelectTable(table.id) }
                                        .padding(vertical = 12.dp, horizontal = 8.dp)
                                        .testTag("step2_table_${table.name}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = table.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) GhazalGoldBright else labelCol
                                    )
                                    Text(
                                        text = when {
                                            allKotsServed && isFullyPaid -> "Served • Paid"
                                            allKotsServed -> "Served"
                                            isFullyPaid -> "Paid"
                                            isOccupied -> "Add-on"
                                            else -> "Vacant"
                                        },
                                        fontSize = 10.sp,
                                        color = labelCol.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            repeat(3 - rowTables.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = MidnightSlate,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, SubtleBorderTeal)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back")
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onNext,
                    enabled = selectedTable != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GhazalGold,
                        contentColor = OnGhazalGold
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("next_payment_step_button")
                ) {
                    Text("Next: Payment & KOT", fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun Step3PaymentAndKot(
    snapshot: CafePosSnapshot,
    draftItems: List<DraftOrderItem>,
    selectedTable: CafeTable?,
    onBack: () -> Unit,
    onSubmitPaymentChoice: (String) -> Unit
) {
    val existingItems = remember(snapshot.orderItems, selectedTable) {
        if (selectedTable != null) snapshot.orderItems.filter { it.tableId == selectedTable.id } else emptyList()
    }
    val isAddon = existingItems.isNotEmpty()
    val totalAmount = remember(draftItems) { draftItems.sumOf { it.totalPrice } }

    val hasBarKot = remember(draftItems) { draftItems.any { it.station == "BAR" || it.station == "BOTH" } }
    val hasKitchenKot = remember(draftItems) { draftItems.any { it.station == "KITCHEN" || it.station == "BOTH" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Step 3: Payment & Dual KOT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GhazalGoldBright
                )
                Text(
                    text = "Choose payment mode to automatically split & dispatch KOTs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Back")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MidnightSlate)
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Table: ${selectedTable?.name ?: "-"}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = GhazalGoldBright
                    )
                    if (isAddon) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(RoseCrimson)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text("ADD-ON", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
                Text(
                    text = "₹$totalAmount",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = GhazalGoldBright
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hasBarKot) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SkyPaidBlue.copy(alpha = 0.16f))
                            .border(1.dp, SkyPaidBlue.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("→ BARISTA KOT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SkyPaidBlue)
                    }
                }
                if (hasKitchenKot) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(KitchenOrange.copy(alpha = 0.16f))
                            .border(1.dp, KitchenOrange.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("→ KITCHEN KOT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = KitchenOrange)
                    }
                }
            }

            HorizontalDivider(color = SubtleBorderTeal)

            draftItems.forEachIndexed { idx, draft ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${idx + 1}. ${draft.menuItem.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = IvoryCream
                        )
                        val noteText = if (draft.isNoneSelected) {
                            "[None]"
                        } else {
                            "[${draft.modifiersList.joinToString(", ")}]"
                        }
                        Text(
                            text = noteText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (draft.isNoneSelected) MaterialTheme.colorScheme.onSurfaceVariant else GhazalGoldBright
                        )
                        if (draft.station == "BOTH") {
                            val (drink, food) = splitComboItemForKot(draft.menuItem.name)
                            Text(
                                text = "Splits → BAR: $drink | KITCHEN: $food",
                                fontSize = 10.sp,
                                color = SkyPaidBlue
                            )
                        }
                    }
                    Text(
                        text = "₹${draft.totalPrice}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        color = IvoryCream
                    )
                }
            }
        }

        Button(
            onClick = { onSubmitPaymentChoice("UPI") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("step3_upi_send_kot_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SkyPaidBlue,
                contentColor = DeepTealObsidian
            )
        ) {
            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("UPI Paid → Send KOT", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
        }

        Button(
            onClick = { onSubmitPaymentChoice("Cash") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("step3_cash_send_kot_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldMint,
                contentColor = DeepTealObsidian
            )
        ) {
            Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cash Paid → Send KOT", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
        }

        Button(
            onClick = { onSubmitPaymentChoice("PAY_LATER") },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("step3_pay_later_send_kot_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberRunning,
                contentColor = DeepTealObsidian
            )
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pay Later & Send KOT", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
