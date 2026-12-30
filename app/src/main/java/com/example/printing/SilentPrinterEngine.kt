package com.example.printing

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.example.data.KotLineItem
import com.example.data.KotLog
import com.example.data.OrderLineItem
import com.example.data.RekhtaSher
import com.example.data.formatKotTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.nio.charset.Charset
import java.text.NumberFormat
import java.util.Locale

enum class DeviceStationRole(val key: String, val shortLabel: String, val description: String) {
    COUNTER("COUNTER", "COUNTER", "Auto-prints Barista KOTs + Customer Final Bills"),
    KITCHEN("KITCHEN", "KITCHEN", "Auto-prints Kitchen KOTs only"),
    OFF("OFF", "OFF", "Screen display only (no auto-print)")
}

enum class PrinterBridgeMode(val key: String, val label: String, val subtitle: String) {
    RAWBT("RAWBT", "Android RawBT Intent", "Silent rawbt:base64,... for Bluetooth / USB printers"),
    NETWORK("NETWORK", "Local Wi-Fi / LAN ESC-POS", "Direct HTTP POST or TCP :9100 endpoint")
}

data class AutoPrintSettings(
    val deviceStation: DeviceStationRole = DeviceStationRole.COUNTER,
    val bridgeMode: PrinterBridgeMode = PrinterBridgeMode.RAWBT,
    val networkEndpointUrl: String = "http://192.168.1.201:9100/print",
    val printedKotIds: Set<String> = emptySet()
)

class SilentPrinterManager(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AutoPrintSettings> = _settings.asStateFlow()

    private fun loadSettings(): AutoPrintSettings {
        val roleKey = prefs.getString(KEY_DEVICE_STATION, DeviceStationRole.COUNTER.key)
        val role = DeviceStationRole.entries.firstOrNull { it.key == roleKey } ?: DeviceStationRole.COUNTER

        val modeKey = prefs.getString(KEY_BRIDGE_MODE, PrinterBridgeMode.RAWBT.key)
        val mode = PrinterBridgeMode.entries.firstOrNull { it.key == modeKey } ?: PrinterBridgeMode.RAWBT

        val endpoint = prefs.getString(KEY_NETWORK_URL, DEFAULT_ENDPOINT) ?: DEFAULT_ENDPOINT
        val printed = prefs.getStringSet(KEY_PRINTED_KOT_IDS, emptySet())?.toSet() ?: emptySet()

        return AutoPrintSettings(
            deviceStation = role,
            bridgeMode = mode,
            networkEndpointUrl = endpoint,
            printedKotIds = printed
        )
    }

    fun updateStationRole(role: DeviceStationRole) {
        prefs.edit().putString(KEY_DEVICE_STATION, role.key).apply()
        _settings.value = _settings.value.copy(deviceStation = role)
    }

    fun updateBridgeMode(mode: PrinterBridgeMode) {
        prefs.edit().putString(KEY_BRIDGE_MODE, mode.key).apply()
        _settings.value = _settings.value.copy(bridgeMode = mode)
    }

    fun updateNetworkEndpoint(url: String) {
        val trimmed = url.trim().take(200)
        prefs.edit().putString(KEY_NETWORK_URL, trimmed).apply()
        _settings.value = _settings.value.copy(networkEndpointUrl = trimmed)
    }

    fun markKotAsPrinted(kotId: String) {
        if (kotId.isBlank()) return
        val updated = (_settings.value.printedKotIds + kotId).toList().takeLast(500).toSet()
        prefs.edit().putStringSet(KEY_PRINTED_KOT_IDS, updated).apply()
        _settings.value = _settings.value.copy(printedKotIds = updated)
    }

    fun clearPrintedHistory() {
        prefs.edit().remove(KEY_PRINTED_KOT_IDS).apply()
        _settings.value = _settings.value.copy(printedKotIds = emptySet())
    }

    fun shouldAutoPrint(kot: KotLog): Boolean {
        val s = _settings.value
        if (kot.id.isBlank() || kot.id in s.printedKotIds) return false
        return when (s.deviceStation) {
            DeviceStationRole.COUNTER -> kot.station.equals("BARISTA", ignoreCase = true)
            DeviceStationRole.KITCHEN -> kot.station.equals("KITCHEN", ignoreCase = true)
            DeviceStationRole.OFF -> false
        }
    }

    suspend fun printKotSilently(kot: KotLog, paperSize: String): Result<String> {
        val bytes = EscPosFormatter.buildKotBytes(kot = kot, paperSize = paperSize)
        return dispatchEscPos(bytes = bytes, jobName = "${kot.station} ${kot.kotNumber}")
    }

    suspend fun printTestKot(station: String, paperSize: String): Result<String> {
        val cleanStation = if (station.equals("KITCHEN", ignoreCase = true)) "KITCHEN" else "BARISTA"
        val sampleItems = if (cleanStation == "BARISTA") {
            listOf(
                KotLineItem(qty = 1L, name = "Cappuccino", note = "Extra Shot, Oat Milk"),
                KotLineItem(qty = 1L, name = "Lemon / Orange Iced Tea", note = "Orange Flavour, Less Ice")
            )
        } else {
            listOf(
                KotLineItem(qty = 1L, name = "Butter Croissant [Combo]", note = "Warm / Heated"),
                KotLineItem(qty = 1L, name = "Spaghetti Aglio Olio", note = "Extra Cheese, Extra Spicy")
            )
        }
        val testKot = KotLog(
            id = "test-${System.currentTimeMillis()}",
            kotNumber = "TEST-01",
            station = cleanStation,
            tableId = "test",
            tableName = "I-02",
            items = sampleItems,
            time = formatKotTime(),
            paymentMode = "UPI PAID",
            isAddon = true,
            createdAtMillis = System.currentTimeMillis()
        )
        return printKotSilently(kot = testKot, paperSize = paperSize)
    }

    suspend fun printFinalBillSilently(
        tableName: String,
        items: List<OrderLineItem>,
        paperSize: String,
        sher: RekhtaSher,
        dateStr: String,
        timeStr: String
    ): Result<String> {
        val bytes = EscPosFormatter.buildFinalBillBytes(
            tableName = tableName,
            items = items,
            paperSize = paperSize,
            sher = sher,
            dateStr = dateStr,
            timeStr = timeStr
        )
        return dispatchEscPos(bytes = bytes, jobName = "Bill $tableName")
    }

    private suspend fun dispatchEscPos(bytes: ByteArray, jobName: String): Result<String> {
        val current = _settings.value
        return when (current.bridgeMode) {
            PrinterBridgeMode.RAWBT -> sendViaRawBt(bytes = bytes, jobName = jobName)
            PrinterBridgeMode.NETWORK -> sendViaNetwork(
                endpoint = current.networkEndpointUrl,
                bytes = bytes,
                jobName = jobName
            )
        }
    }

    private suspend fun sendViaRawBt(bytes: ByteArray, jobName: String): Result<String> =
        withContext(Dispatchers.Main) {
            runCatching {
                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val uri = Uri.parse("rawbt:base64,$base64")
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(intent)
                "Silent print sent to RawBT ($jobName)"
            }.recoverCatching { err ->
                if (err is ActivityNotFoundException) {
                    throw IllegalStateException("RawBT app not installed on this device. Install RawBT or switch to Wi-Fi/LAN endpoint.")
                }
                throw err
            }
        }

    private suspend fun sendViaNetwork(
        endpoint: String,
        bytes: ByteArray,
        jobName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = endpoint.trim()
            require(clean.isNotEmpty()) { "Printer endpoint URL is empty." }

            if (clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true)) {
                val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 4000
                    readTimeout = 4000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/octet-stream")
                    setRequestProperty("Content-Length", bytes.size.toString())
                }
                try {
                    conn.outputStream.use { out ->
                        out.write(bytes)
                        out.flush()
                    }
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        throw IllegalStateException("Printer HTTP error $code from $clean")
                    }
                } finally {
                    conn.disconnect()
                }
            } else {
                // Direct raw TCP socket (e.g. 192.168.1.201:9100)
                val hostPort = clean.substringBefore("/")
                val parts = hostPort.split(":")
                val host = parts[0].trim()
                val port = parts.getOrNull(1)?.toIntOrNull() ?: 9100
                require(host.isNotEmpty()) { "Invalid printer host: $clean" }
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 4000)
                    socket.soTimeout = 4000
                    socket.getOutputStream().use { out ->
                        out.write(bytes)
                        out.flush()
                    }
                }
            }
            "Printed silently via LAN ($jobName)"
        }
    }

    companion object {
        private const val PREFS_NAME = "cafe_ghazal_printer_prefs"
        private const val KEY_DEVICE_STATION = "device_station"
        private const val KEY_BRIDGE_MODE = "bridge_mode"
        private const val KEY_NETWORK_URL = "network_endpoint_url"
        private const val KEY_PRINTED_KOT_IDS = "printed_kot_ids"
        private const val DEFAULT_ENDPOINT = "http://192.168.1.201:9100/print"

        @Volatile
        private var INSTANCE: SilentPrinterManager? = null

        fun getInstance(context: Context): SilentPrinterManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SilentPrinterManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

object EscPosFormatter {
    private val UTF8: Charset = Charsets.UTF_8

    // Standard ESC/POS command sequences
    private val INIT = byteArrayOf(0x1B, 0x40)
    private val ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)
    private val SIZE_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)
    private val SIZE_DOUBLE_H = byteArrayOf(0x1D, 0x21, 0x01)
    private val SIZE_LARGE = byteArrayOf(0x1D, 0x21, 0x11)
    // Paper feed & cut command (\x1D\x56\x41\x03)
    private val FEED_AND_CUT = byteArrayOf(0x1D, 0x56, 0x41, 0x03)

    private fun lineWidth(paperSize: String): Int = if (paperSize == "58mm") 32 else 48

    private fun ByteArrayOutputStream.writeLine(text: String) {
        write(text.toByteArray(UTF8))
        write('\n'.code)
    }

    fun buildKotBytes(kot: KotLog, paperSize: String): ByteArray {
        val width = lineWidth(paperSize)
        val divider = "-".repeat(width)
        val out = ByteArrayOutputStream()

        out.write(INIT)
        out.write(ALIGN_CENTER)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_H)
        val header = if (kot.station.equals("KITCHEN", ignoreCase = true)) {
            "*** KITCHEN KOT ***"
        } else {
            "*** BARISTA KOT ***"
        }
        out.writeLine(header)

        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        val addonPart = if (kot.isAddon) " | ADD-ON" else ""
        out.writeLine("${kot.kotNumber} | Table: ${kot.tableName}$addonPart | ${kot.time}")
        out.writeLine(divider)

        out.write(ALIGN_LEFT)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_H)
        kot.items.forEach { item ->
            val notePart = if (item.note.isNotBlank()) " [${item.note}]" else ""
            out.writeLine("${item.qty}x ${item.name}$notePart")
        }

        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        out.writeLine(divider)
        out.write(ALIGN_CENTER)
        out.writeLine("Payment: ${kot.paymentMode}")
        out.writeLine("")
        out.writeLine("")
        out.writeLine("")
        out.write(FEED_AND_CUT)

        return out.toByteArray()
    }

    fun buildFinalBillBytes(
        tableName: String,
        items: List<OrderLineItem>,
        paperSize: String,
        sher: RekhtaSher,
        dateStr: String,
        timeStr: String
    ): ByteArray {
        val width = lineWidth(paperSize)
        val divider = "-".repeat(width)
        val doubleDivider = "=".repeat(width)
        val total = items.sumOf { it.price * it.qty }
        val totalQty = items.sumOf { it.qty }
        val formattedTotal = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).format(total)

        val out = ByteArrayOutputStream()
        out.write(INIT)

        out.write(ALIGN_CENTER)
        out.write(BOLD_ON)
        out.write(SIZE_LARGE)
        out.writeLine("CAFE GHAZAL")
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        out.writeLine("Rhaen Basera - Table: $tableName")
        out.writeLine("$dateStr  |  $timeStr")
        out.writeLine(divider)

        out.write(ALIGN_LEFT)
        out.write(BOLD_ON)
        out.writeLine(twoCol("ITEM", "AMT", width))
        out.write(BOLD_OFF)
        out.writeLine(divider)

        items.forEach { item ->
            val amtText = "Rs.${item.price * item.qty}"
            val itemLabel = "${item.qty}x ${item.name}"
            out.writeLine(twoCol(itemLabel.take(width - amtText.length - 1), amtText, width))
            if (item.modifiers.isNotEmpty()) {
                out.writeLine("  [${item.modifiers.joinToString(", ")}]")
            }
        }

        out.writeLine(doubleDivider)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_H)
        out.writeLine(twoCol("TOTAL", "Rs.$formattedTotal", width))
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        out.writeLine(twoCol("Items: ${items.size}", "Qty: $totalQty", width))
        out.writeLine(divider)

        out.write(ALIGN_CENTER)
        out.writeLine(sher.text)
        out.writeLine("-- ${sher.poet}")
        out.writeLine(divider)
        out.writeLine("Shukriya, phir milenge")
        out.writeLine("Thank you, see you again")
        out.writeLine("")
        out.writeLine("")
        out.writeLine("")
        out.write(FEED_AND_CUT)

        return out.toByteArray()
    }

    private fun twoCol(left: String, right: String, width: Int): String {
        val spaceCount = (width - left.length - right.length).coerceAtLeast(1)
        return left + " ".repeat(spaceCount) + right
    }
}
