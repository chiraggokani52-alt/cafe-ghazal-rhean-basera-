package com.example.ui.screens

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.KotLog
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldActionGreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.KitchenOrange
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.ReceiptInkBlack
import com.example.ui.theme.ReceiptInkMuted
import com.example.ui.theme.ReceiptPaperWhite
import com.example.ui.theme.RoseActionRed
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SubtleBorderTeal

private enum class KotStatusFilter {
    PENDING,
    SERVED
}

@Composable
fun KotDisplayScreen(
    kotLogs: List<KotLog>,
    paperSize: String,
    onToggleKotServed: (KotLog, Boolean) -> Unit,
    onDeleteKot: (KotLog) -> Unit
) {
    var printPreviewKot by remember { mutableStateOf<KotLog?>(null) }
    var kotToDelete by remember { mutableStateOf<KotLog?>(null) }
    var activeFilter by remember { mutableStateOf(KotStatusFilter.PENDING) }

    val pendingCount = remember(kotLogs) { kotLogs.count { !it.served } }
    val servedCount = remember(kotLogs) { kotLogs.count { it.served } }
    val filteredKots = remember(kotLogs, activeFilter) {
        when (activeFilter) {
            KotStatusFilter.PENDING -> kotLogs.filter { !it.served }
            KotStatusFilter.SERVED -> kotLogs.filter { it.served }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (activeFilter == KotStatusFilter.PENDING) {
                                "Pending KOT Orders ($pendingCount)"
                            } else {
                                "Served KOT Orders ($servedCount)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (activeFilter == KotStatusFilter.PENDING) GhazalGoldBright else EmeraldMint,
                            modifier = Modifier.testTag("kot_header_title")
                        )
                        Text(
                            text = if (activeFilter == KotStatusFilter.PENDING) {
                                "Tap ✓ Mark Served once order leaves the station"
                            } else {
                                "Completed orders • Tap Undo if marked by mistake"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (filteredKots.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DeepTealObsidian.copy(alpha = 0.6f))
                            .border(1.dp, SubtleBorderTeal.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (activeFilter == KotStatusFilter.PENDING) {
                                "Abhi koi pending KOT nahi hai."
                            } else {
                                "Abhi koi served KOT nahi hai."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("kot_empty_state")
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            items = filteredKots,
                            key = { it.id.ifBlank { it.kotNumber } }
                        ) { kot ->
                            KotOrderCard(
                                kot = kot,
                                onPrintClick = { printPreviewKot = kot },
                                onToggleServed = { onToggleKotServed(kot, !kot.served) },
                                onDeleteClick = { kotToDelete = kot }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Side-by-Side Status Filter Buttons (Red Pending | Green Served)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("kot_bottom_filter_bar"),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isPendingActive = activeFilter == KotStatusFilter.PENDING
            val isServedActive = activeFilter == KotStatusFilter.SERVED

            Surface(
                onClick = { activeFilter = KotStatusFilter.PENDING },
                shape = RoundedCornerShape(14.dp),
                color = if (isPendingActive) RoseActionRed else RoseContainer.copy(alpha = 0.75f),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .border(
                        width = if (isPendingActive) 2.dp else 1.dp,
                        color = if (isPendingActive) RoseCrimson else RoseActionRed.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .testTag("kot_filter_pending_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    Text(
                        text = "Pending Orders ($pendingCount)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPendingActive) Color.White else RoseCrimson,
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = { activeFilter = KotStatusFilter.SERVED },
                shape = RoundedCornerShape(14.dp),
                color = if (isServedActive) EmeraldActionGreen else EmeraldContainer.copy(alpha = 0.8f),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .border(
                        width = if (isServedActive) 2.dp else 1.dp,
                        color = if (isServedActive) EmeraldMint else EmeraldActionGreen.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .testTag("kot_filter_served_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                    Text(
                        text = "Served Orders ($servedCount)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isServedActive) Color.White else EmeraldMint,
                        maxLines = 1
                    )
                }
            }
        }
    }

    printPreviewKot?.let { target ->
        KotPrintPreviewDialog(
            kot = target,
            paperSize = paperSize,
            onDismiss = { printPreviewKot = null }
        )
    }

    kotToDelete?.let { target ->
        val isPaid = target.paymentMode.contains("UPI", ignoreCase = true) ||
            target.paymentMode.contains("CASH", ignoreCase = true)
        val estTotal = target.items.sumOf { it.price * it.qty }
        AlertDialog(
            onDismissRequest = { kotToDelete = null },
            containerColor = MidnightSlate,
            title = {
                Text(
                    text = "Delete this KOT?",
                    fontWeight = FontWeight.Bold,
                    color = IvoryCream
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${target.kotNumber} • ${target.station} • Table ${target.tableName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = GhazalGoldBright
                    )
                    Text(
                        text = target.items.joinToString("\n") { "• ${it.qty}× ${it.name}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryCream
                    )
                    Text(
                        text = if (isPaid && estTotal > 0L) {
                            "Matching table items will be removed and up to ₹$estTotal will be deducted from today's ${target.paymentMode} shift counter. Empty tables become Vacant."
                        } else {
                            "Matching table items will be removed. If no items remain on ${target.tableName}, the table will become Vacant."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPaid) RoseCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKot(target)
                        kotToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoseActionRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_kot_button")
                ) {
                    Text("Delete KOT", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { kotToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun KotOrderCard(
    kot: KotLog,
    onPrintClick: () -> Unit,
    onToggleServed: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isBarista = kot.station.equals("BARISTA", ignoreCase = true)
    val accentColor = if (isBarista) SkyPaidBlue else KitchenOrange
    val cardBg = if (kot.served) EmeraldContainer.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.10f)
    val cardBorder = if (kot.served) EmeraldMint.copy(alpha = 0.55f) else accentColor.copy(alpha = 0.42f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
            .testTag("kot_card_${kot.kotNumber}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // KOT HEADER: NUMBER + STATION + ADD-ON / SERVED + TABLE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = kot.kotNumber,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = IvoryCream
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(accentColor)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isBarista) "BARISTA" else "KITCHEN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepTealObsidian,
                        letterSpacing = 0.4.sp
                    )
                }
                if (kot.isAddon) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(RoseActionRed)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ADD-ON",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.3.sp
                        )
                    }
                }
                if (kot.served) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(EmeraldActionGreen)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("served_badge_${kot.kotNumber}")
                    ) {
                        Text(
                            text = "Served ✓",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
            Text(
                text = kot.tableName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (kot.served) EmeraldMint else GhazalGoldBright
            )
        }

        HorizontalDivider(color = SubtleBorderTeal.copy(alpha = 0.8f), thickness = 1.dp)

        // ITEMS LIST
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            kot.items.forEach { it ->
                Text(
                    text = buildAnnotatedString {
                        append("• ")
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = IvoryCream
                            )
                        ) {
                            append("${it.qty}× ")
                        }
                        withStyle(SpanStyle(color = IvoryCream)) {
                            append(it.name)
                        }
                        if (it.note.isNotBlank()) {
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = GhazalGoldBright,
                                    fontWeight = FontWeight.SemiBold
                                )
                            ) {
                                append("[${it.note}]")
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp)
                )
            }
        }

        // TIME + PAYMENT TAG
        Text(
            text = "${kot.time} • ${kot.paymentMode}",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // FOOTER ACTIONS: MARK SERVED / UNDO + PRINT
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!kot.served) {
                Button(
                    onClick = onToggleServed,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldActionGreen,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mark_served_kot_${kot.kotNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Mark ${kot.kotNumber} served",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Mark Served",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onToggleServed,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("undo_served_kot_${kot.kotNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Undo,
                        contentDescription = "Move ${kot.kotNumber} back to pending",
                        tint = RoseCrimson,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Undo to Pending",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoseCrimson,
                        maxLines = 1
                    )
                }
            }

            Surface(
                onClick = onPrintClick,
                shape = RoundedCornerShape(10.dp),
                color = ElevatedCardTeal,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .border(1.dp, SubtleBorderTeal, RoundedCornerShape(10.dp))
                    .testTag("print_kot_${kot.kotNumber}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = "Reprint ${kot.kotNumber}",
                        tint = IvoryCream,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Print",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = IvoryCream
                    )
                }
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(RoseContainer)
                    .border(1.dp, RoseActionRed.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .testTag("delete_kot_${kot.kotNumber}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete ${kot.kotNumber}",
                    tint = RoseCrimson,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun KotPrintPreviewDialog(
    kot: KotLog,
    paperSize: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val paperMaxWidth = if (paperSize == "58mm") 260.dp else 320.dp

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 420.dp)
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KOT Print Preview ($paperSize)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = GhazalGoldBright
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close KOT preview",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Authentic Thermal KOT Slip
                Column(
                    modifier = Modifier
                        .widthIn(max = paperMaxWidth)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ReceiptPaperWhite)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${kot.station} ${kot.kotNumber}",
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ReceiptInkBlack,
                        textAlign = TextAlign.Center
                    )
                    if (kot.isAddon) {
                        Text(
                            text = "*** ADD-ON ORDER ***",
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = ReceiptInkBlack,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                    Text(
                        text = "Table: ${kot.tableName} • ${kot.time}",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.sp,
                        color = ReceiptInkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ReceiptInkBlack, thickness = 1.2.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        kot.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "[ ]",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ReceiptInkBlack
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.qty}x ${item.name}",
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ReceiptInkBlack
                                    )
                                    if (item.note.isNotBlank()) {
                                        Text(
                                            text = "[${item.note}]",
                                            fontFamily = JetBrainsMonoFont,
                                            fontSize = 10.sp,
                                            color = ReceiptInkMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = ReceiptInkBlack, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Status: ${kot.paymentMode}",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        color = ReceiptInkMuted
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { printKotSlip(context = context, kot = kot, paperSize = paperSize) },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("confirm_print_kot_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GhazalGold,
                            contentColor = OnGhazalGold
                        )
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Print KOT", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

private fun printKotSlip(
    context: Context,
    kot: KotLog,
    paperSize: String
) {
    val widthPx = if (paperSize == "58mm") "260px" else "320px"
    val addonHtml = if (kot.isAddon) {
        "<div style='font-size:11px;font-weight:bold;margin-top:3px;'>*** ADD-ON ORDER ***</div>"
    } else ""
    val linesHtml = kot.items.joinToString("") { item ->
        val noteHtml = if (item.note.isNotBlank()) {
            "<div style='font-size:10px;color:#444;margin-left:2px;'>[${escapeKotHtml(item.note)}]</div>"
        } else ""
        """
        <div style="display:flex;gap:8px;margin:7px 0;align-items:flex-start;">
          <span style="font-weight:bold;">[ ]</span>
          <div>
            <div style="font-weight:bold;font-size:13px;">${item.qty}x ${escapeKotHtml(item.name)}</div>
            $noteHtml
          </div>
        </div>
        """.trimIndent()
    }

    val html = """
        <html>
        <head><meta charset="utf-8" /></head>
        <body style="font-family:monospace;width:$widthPx;margin:0 auto;padding:12px;color:#000;background:#fff;">
          <div style="text-align:center;">
            <div style="font-size:16px;font-weight:bold;">${escapeKotHtml(kot.station)} ${escapeKotHtml(kot.kotNumber)}</div>
            $addonHtml
            <div style="font-size:11px;color:#444;margin-top:4px;">Table: ${escapeKotHtml(kot.tableName)} • ${escapeKotHtml(kot.time)}</div>
          </div>
          <hr style="border-top:1.5px solid #000;margin:10px 0;" />
          $linesHtml
          <hr style="border-top:1px solid #000;margin:10px 0;" />
          <div style="text-align:center;font-size:10px;color:#444;">Status: ${escapeKotHtml(kot.paymentMode)}</div>
        </body>
        </html>
    """.trimIndent()

    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val adapter = view.createPrintDocumentAdapter("CafeGhazal_${kot.kotNumber}")
            printManager.print(
                "Cafe Ghazal ${kot.station} ${kot.kotNumber}",
                adapter,
                PrintAttributes.Builder().build()
            )
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}

private fun escapeKotHtml(input: String): String =
    input.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
