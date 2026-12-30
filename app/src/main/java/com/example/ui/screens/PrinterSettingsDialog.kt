package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.printing.AutoPrintSettings
import com.example.printing.DeviceStationRole
import com.example.printing.PrinterBridgeMode
import com.example.printing.SilentPrinterManager
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.KitchenOrange
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseCrimson
import com.example.ui.theme.SkyPaidBlue
import com.example.ui.theme.SubtleBorderTeal
import kotlinx.coroutines.launch

@Composable
fun PrinterSettingsDialog(
    settings: AutoPrintSettings,
    paperSize: String,
    printerManager: SilentPrinterManager,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var endpointDraft by remember(settings.networkEndpointUrl) { mutableStateOf(settings.networkEndpointUrl) }
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var testing by remember { mutableStateOf(false) }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Print, contentDescription = null, tint = GhazalGoldBright, modifier = Modifier.size(22.dp))
                        Column {
                            Text(
                                text = "Auto-Print & Station Role",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GhazalGoldBright
                            )
                            Text(
                                text = "100% silent ESC/POS printing • Roll: $paperSize",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close printer settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // 1. Device Station Role
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "This Device Station Role",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IvoryCream
                    )
                    DeviceStationRole.entries.forEach { role ->
                        val selected = settings.deviceStation == role
                        val accent = when (role) {
                            DeviceStationRole.COUNTER -> SkyPaidBlue
                            DeviceStationRole.KITCHEN -> KitchenOrange
                            DeviceStationRole.OFF -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) accent.copy(alpha = 0.14f) else DeepTealObsidian)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accent else SubtleBorderTeal,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { printerManager.updateStationRole(role) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("station_role_${role.key}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = role.shortLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) accent else IvoryCream
                                )
                                Text(
                                    text = role.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(accent)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("ACTIVE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = DeepTealObsidian)
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorderTeal)

                // 2. Printer Bridge Mode
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Silent Printer Bridge",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IvoryCream
                    )
                    PrinterBridgeMode.entries.forEach { mode ->
                        val selected = settings.bridgeMode == mode
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) ElevatedCardTeal else DeepTealObsidian)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) GhazalGold else SubtleBorderTeal,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { printerManager.updateBridgeMode(mode) }
                                .padding(12.dp)
                                .testTag("printer_bridge_${mode.key}")
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) GhazalGoldBright else IvoryCream
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (settings.bridgeMode == PrinterBridgeMode.NETWORK) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = endpointDraft,
                                onValueChange = { endpointDraft = it.take(200) },
                                label = { Text("ESC/POS Endpoint URL or host:port") },
                                placeholder = { Text("http://192.168.1.201:9100/print") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("printer_endpoint_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GhazalGold,
                                    unfocusedBorderColor = SubtleBorderTeal,
                                    focusedContainerColor = DeepTealObsidian,
                                    unfocusedContainerColor = DeepTealObsidian
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Button(
                                onClick = {
                                    printerManager.updateNetworkEndpoint(endpointDraft)
                                    statusMessage = true to "Saved endpoint: ${endpointDraft.trim()}"
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GhazalGold, contentColor = OnGhazalGold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("save_printer_endpoint_button")
                            ) {
                                Text("Save", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorderTeal)

                // 3. Test Auto-Print Buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Test Auto-Print Slips",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IvoryCream
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (settings.bridgeMode == PrinterBridgeMode.NETWORK) {
                                    printerManager.updateNetworkEndpoint(endpointDraft)
                                }
                                testing = true
                                statusMessage = null
                                scope.launch {
                                    val res = printerManager.printTestKot("BARISTA", paperSize)
                                    statusMessage = res.fold(
                                        onSuccess = { true to it },
                                        onFailure = { false to (it.localizedMessage ?: "Test Barista print failed") }
                                    )
                                    testing = false
                                }
                            },
                            enabled = !testing,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_barista_autoprint_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyPaidBlue, contentColor = DeepTealObsidian)
                        ) {
                            Icon(Icons.Rounded.Coffee, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Barista", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = {
                                if (settings.bridgeMode == PrinterBridgeMode.NETWORK) {
                                    printerManager.updateNetworkEndpoint(endpointDraft)
                                }
                                testing = true
                                statusMessage = null
                                scope.launch {
                                    val res = printerManager.printTestKot("KITCHEN", paperSize)
                                    statusMessage = res.fold(
                                        onSuccess = { true to it },
                                        onFailure = { false to (it.localizedMessage ?: "Test Kitchen print failed") }
                                    )
                                    testing = false
                                }
                            },
                            enabled = !testing,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("test_kitchen_autoprint_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KitchenOrange, contentColor = DeepTealObsidian)
                        ) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Kitchen", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    statusMessage?.let { (ok, msg) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (ok) EmeraldContainer else RoseContainer)
                                .border(
                                    1.dp,
                                    if (ok) EmeraldMint.copy(alpha = 0.45f) else RoseCrimson.copy(alpha = 0.45f),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) EmeraldMint else RoseCrimson
                            )
                        }
                    }
                }

                // 4. Duplicate-Print Guard Log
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Printed KOT Log",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = IvoryCream
                        )
                        Text(
                            text = "${settings.printedKotIds.size} KOTs marked printed on this device",
                            fontSize = 11.sp,
                            fontFamily = JetBrainsMonoFont,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = {
                            printerManager.clearPrintedHistory()
                            statusMessage = true to "Cleared printed KOT history on this device."
                        },
                        modifier = Modifier.testTag("reset_printed_kots_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = GhazalGoldBright, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset", color = GhazalGoldBright, fontSize = 11.sp)
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
