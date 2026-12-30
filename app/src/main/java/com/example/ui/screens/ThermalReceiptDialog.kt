package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.CafeTable
import com.example.data.OrderLineItem
import com.example.data.RekhtaSher
import com.example.ui.theme.DeepTealObsidian
import com.example.ui.theme.ElevatedCardTeal
import com.example.ui.theme.GhazalGold
import com.example.ui.theme.GhazalGoldBright
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.OnGhazalGold
import com.example.ui.theme.ReceiptInkBlack
import com.example.ui.theme.ReceiptInkMuted
import com.example.ui.theme.ReceiptPaperWhite
import com.example.ui.theme.SubtleBorderTeal
import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ThermalReceiptDialog(
    table: CafeTable,
    orderItems: List<OrderLineItem>,
    paperSize: String,
    currentSher: RekhtaSher,
    onNextSher: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val displayItems = remember(orderItems) {
        if (orderItems.isNotEmpty()) {
            orderItems
        } else {
            listOf(
                OrderLineItem(id = "demo-1", name = "Rooh Afza Sharbat", price = 150L, qty = 1L),
                OrderLineItem(id = "demo-2", name = "Tea (Adrak / Elaichi)", price = 60L, qty = 1L),
                OrderLineItem(id = "demo-3", name = "Vegetable & Mushroom Toast", price = 240L, qty = 3L)
            )
        }
    }
    val totalAmount = displayItems.sumOf { it.price * it.qty }
    val totalQty = displayItems.sumOf { it.qty }
    val formattedTotal = remember(totalAmount) {
        NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).format(totalAmount)
    }
    val dateStr = remember { SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date()) }
    val timeStr = remember { SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date()) }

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
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Thermal Receipt ($paperSize) • Rekhta",
                        style = MaterialTheme.typography.titleSmall,
                        color = GhazalGoldBright
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onNextSher,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("next_sher_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = GhazalGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agla Sher", style = MaterialTheme.typography.labelMedium, color = GhazalGoldBright)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close receipt",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Authentic Thermal Paper Receipt Preview
                val paperMaxWidth = if (paperSize == "58mm") 270.dp else 340.dp
                Column(
                    modifier = Modifier
                        .widthIn(max = paperMaxWidth)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ReceiptPaperWhite)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Cafe Gazal Logo (w-28 h-28 object-contain mx-auto)
                    Image(
                        painter = painterResource(id = R.drawable.cafe_ghazal_receipt_logo),
                        contentDescription = "Cafe Gazal",
                        modifier = Modifier.size(112.dp),
                        contentScale = ContentScale.Fit
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CAFE GHAZAL",
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 2.5.sp,
                            color = ReceiptInkBlack,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Rhaen Basera • ${table.name}",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 11.sp,
                            color = ReceiptInkBlack,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(dateStr, fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = ReceiptInkBlack)
                        Text(timeStr, fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = ReceiptInkBlack)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = ReceiptInkBlack, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ITEM", modifier = Modifier.weight(1.8f), fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ReceiptInkBlack)
                        Text("QTY", modifier = Modifier.weight(0.5f), textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ReceiptInkBlack)
                        Text("AMT", modifier = Modifier.weight(0.9f), textAlign = TextAlign.End, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ReceiptInkBlack)
                    }
                    HorizontalDivider(color = ReceiptInkBlack, thickness = 1.dp)

                    displayItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1.8f).padding(end = 4.dp)) {
                                Text(item.name, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = ReceiptInkBlack)
                                if (item.qty > 1L) {
                                    Text("@₹${item.price}", fontFamily = JetBrainsMonoFont, fontSize = 9.sp, color = ReceiptInkMuted)
                                }
                                if (item.modifiers.isNotEmpty()) {
                                    Text("[${item.modifiers.joinToString(", ")}]", fontFamily = JetBrainsMonoFont, fontSize = 9.sp, color = ReceiptInkMuted)
                                }
                            }
                            Text("${item.qty}", modifier = Modifier.weight(0.5f), textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFont, fontSize = 11.sp, color = ReceiptInkBlack)
                            Text("₹${item.price * item.qty}", modifier = Modifier.weight(0.9f), textAlign = TextAlign.End, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ReceiptInkBlack)
                        }
                        HorizontalDivider(color = Color(0x33000000), thickness = 0.6.dp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = ReceiptInkBlack, thickness = 1.6.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("TOTAL", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ReceiptInkBlack)
                        Text("₹$formattedTotal", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ReceiptInkBlack)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Items: ${displayItems.size}", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = ReceiptInkMuted)
                        Text("Qty: $totalQty", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = ReceiptInkMuted)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    DashedReceiptRule()

                    // Pura Rekhta Sher (Bina Sandarbh Line Ke)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "“${currentSher.text}”",
                            fontSize = 12.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReceiptInkBlack,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "— ${currentSher.poet}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReceiptInkBlack,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        )
                    }

                    DashedReceiptRule()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "शुक्रिया, फिर मिलेंगे",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = ReceiptInkBlack,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Thank you, see you again",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.5.sp,
                        color = ReceiptInkBlack,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        text = "========================",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        color = ReceiptInkBlack,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            printThermalReceipt(
                                context = context,
                                tableName = table.name,
                                paperSize = paperSize,
                                items = displayItems,
                                totalFormatted = formattedTotal,
                                totalQty = totalQty,
                                dateStr = dateStr,
                                timeStr = timeStr,
                                sher = currentSher
                            )
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("print_bill_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GhazalGold,
                            contentColor = OnGhazalGold
                        )
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Print Bill", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("close_bill_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashedReceiptRule() {
    Text(
        text = "- - - - - - - - - - - - - - - - - - - - - -",
        fontFamily = JetBrainsMonoFont,
        fontSize = 9.sp,
        color = ReceiptInkMuted,
        maxLines = 1
    )
}

@Composable
fun AddSherDialog(
    onSave: (text: String, poet: String) -> Unit,
    onDismiss: () -> Unit
) {
    var sherText by remember { mutableStateOf("") }
    var poetName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SubtleBorderTeal, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = MidnightSlate
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Sher from Rekhta",
                        style = MaterialTheme.typography.titleLarge,
                        color = GhazalGoldBright
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = "Rekhta.org se apna pasandida sher copy karke yahan paste karein (2 lines):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = sherText,
                    onValueChange = { sherText = it.take(600) },
                    label = { Text("Sher (2 Lines)") },
                    placeholder = { Text("पहली लाइन यहाँ लिखें...\nदूसरी लाइन यहाँ लिखें...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp)
                        .testTag("new_sher_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GhazalGold,
                        unfocusedBorderColor = SubtleBorderTeal,
                        focusedContainerColor = DeepTealObsidian,
                        unfocusedContainerColor = DeepTealObsidian
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = poetName,
                    onValueChange = { poetName = it.take(100) },
                    label = { Text("शायर का नाम (Poet)") },
                    placeholder = { Text("जैसे: मिर्ज़ा ग़ालिब / जॉन एलिया") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_sher_poet_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GhazalGold,
                        unfocusedBorderColor = SubtleBorderTeal,
                        focusedContainerColor = DeepTealObsidian,
                        unfocusedContainerColor = DeepTealObsidian
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = { onSave(sherText, poetName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_sher_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GhazalGold,
                        contentColor = OnGhazalGold
                    )
                ) {
                    Text("Save Sher to Receipt Pool", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun printThermalReceipt(
    context: Context,
    tableName: String,
    paperSize: String,
    items: List<OrderLineItem>,
    totalFormatted: String,
    totalQty: Long,
    dateStr: String,
    timeStr: String,
    sher: RekhtaSher
) {
    val widthPx = if (paperSize == "58mm") "260px" else "320px"
    val rowsHtml = items.joinToString("") { item ->
        val mods = if (item.modifiers.isNotEmpty()) "<div style='font-size:10px;color:#444;'>[${escapeHtml(item.modifiers.joinToString(", "))}]</div>" else ""
        val rate = if (item.qty > 1L) "<div style='font-size:10px;color:#444;'>@₹${item.price}</div>" else ""
        """
        <tr style="border-bottom:1px dashed #aaa;">
          <td style="padding:4px 2px;"><b>${escapeHtml(item.name)}</b>$rate$mods</td>
          <td style="text-align:center;">${item.qty}</td>
          <td style="text-align:right;font-weight:bold;">₹${item.price * item.qty}</td>
        </tr>
        """.trimIndent()
    }

    val logoHtml = runCatching {
        val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.cafe_ghazal_receipt_logo)
        if (bmp != null) {
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.PNG, 90, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            """
            <img src="data:image/png;base64,$b64" alt="Cafe Gazal" style="width:112px;height:112px;object-fit:contain;display:block;margin:0 auto 6px;" />
            """.trimIndent()
        } else ""
    }.getOrDefault("")

    val html = """
        <html>
        <head><meta charset="utf-8" /></head>
        <body style="font-family:monospace;width:$widthPx;margin:0 auto;padding:12px;color:#000;background:#fff;">
          <div style="text-align:center;">
            $logoHtml
            <div style="text-align:center;margin-top:8px;margin-bottom:16px;">
              <div style="font-weight:bold;font-size:15px;letter-spacing:2.5px;">CAFE GHAZAL</div>
              <div style="font-size:11px;margin-top:4px;">Rhaen Basera • ${escapeHtml(tableName)}</div>
            </div>
          </div>
          <div style="display:flex;justify-content:space-between;font-size:11px;margin:6px 0;">
            <span>$dateStr</span><span>$timeStr</span>
          </div>
          <table style="width:100%;border-collapse:collapse;font-size:12px;">
            <thead>
              <tr style="border-top:1px solid #000;border-bottom:1px solid #000;">
                <th style="text-align:left;padding:4px 2px;">ITEM</th>
                <th style="text-align:center;">QTY</th>
                <th style="text-align:right;">AMT</th>
              </tr>
            </thead>
            <tbody>$rowsHtml</tbody>
          </table>
          <div style="display:flex;justify-content:space-between;font-weight:bold;font-size:15px;border-top:2px solid #000;padding-top:6px;margin-top:6px;">
            <span>TOTAL</span><span>₹$totalFormatted</span>
          </div>
          <div style="display:flex;justify-content:space-between;font-size:11px;margin:4px 0 8px;">
            <span>Items: ${items.size}</span><span>Qty: $totalQty</span>
          </div>
          <hr style="border-top:1px dashed #000;" />
          <div style="text-align:center;font-family:sans-serif;margin:12px 0;padding:0 4px;">
            <div style="font-size:12px;font-weight:700;line-height:1.6;white-space:pre-line;color:#000;">“${escapeHtml(sher.text)}”</div>
            <div style="font-size:11px;font-weight:700;text-align:center;margin-top:6px;color:#000;">— ${escapeHtml(sher.poet)}</div>
          </div>
          <hr style="border-top:1px dashed #000;" />
          <div style="text-align:center;font-size:11px;padding-top:12px;color:#000;">
            <div style="font-family:sans-serif;font-weight:bold;font-size:12px;">शुक्रिया, फिर मिलेंगे</div>
            <div style="font-size:10.5px;margin-top:2px;">Thank you, see you again</div>
            <div style="margin-top:8px;letter-spacing:2px;">========================</div>
          </div>
        </body>
        </html>
    """.trimIndent()

    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val adapter = view.createPrintDocumentAdapter("CafeGhazal_Bill_$tableName")
            printManager.print(
                "Cafe Ghazal Bill - $tableName",
                adapter,
                PrintAttributes.Builder().build()
            )
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}

private fun escapeHtml(input: String): String =
    input.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
