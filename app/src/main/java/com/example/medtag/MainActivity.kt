package com.example.medtag

import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.medtag.NfcConstants.GET_DATA_COMMAND
import com.example.medtag.NfcConstants.SW_SUCCESS
import com.example.medtag.NfcConstants.SELECT_APDU
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Arrays
import java.util.Date
import java.util.Locale

enum class Mode {
    IDLE, PHARMACIST, CONSUMER
}

class MainActivity : AppCompatActivity(), NfcAdapter.ReaderCallback {

    private var nfcAdapter: NfcAdapter? = null
    private lateinit var statusText: TextView
    private lateinit var debugConsole: TextView
    private var mode: Mode = Mode.IDLE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.txt_status)
        debugConsole = findViewById(R.id.debug_console)
        debugConsole.movementMethod = ScrollingMovementMethod()
        val btnConsumer = findViewById<Button>(R.id.btn_consumer)
        val btnPharmacist = findViewById<Button>(R.id.btn_pharmacist)
        val btnReset = findViewById<Button>(R.id.btn_reset)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        appendToDebugConsole("App started. NFC adapter available: ${nfcAdapter != null}")

        btnPharmacist.setOnClickListener { setMode(Mode.PHARMACIST) }
        btnConsumer.setOnClickListener { setMode(Mode.CONSUMER) }
        btnReset.setOnClickListener { setMode(Mode.IDLE) }

        setMode(Mode.IDLE)
    }

    private fun setMode(newMode: Mode) {
        mode = newMode
        when (mode) {
            Mode.IDLE -> {
                statusText.text = "Ready..."
                statusText.setBackgroundColor(ContextCompat.getColor(this, R.color.grey))
                appendToDebugConsole("Mode set to IDLE.")
                disableReaderMode()
            }
            Mode.PHARMACIST -> {
                statusText.text = getString(R.string.pharmacist_mode_on)
                statusText.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_blue_light))
                appendToDebugConsole("Mode set to PHARMACIST.")
                disableReaderMode()
            }
            Mode.CONSUMER -> {
                statusText.text = getString(R.string.scanning)
                statusText.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_orange_light))
                appendToDebugConsole("Mode set to CONSUMER.")
                enableReaderMode()
            }
        }
    }

    private fun enableReaderMode() {
        appendToDebugConsole("Enabling reader mode.")
        nfcAdapter?.enableReaderMode(
            this, this,
            NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
            null
        )
    }

    private fun disableReaderMode() {
        appendToDebugConsole("Disabling reader mode.")
        nfcAdapter?.disableReaderMode(this)
    }

    private fun appendToDebugConsole(message: String) {
        runOnUiThread {
            val timestamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
            debugConsole.append("\n$timestamp: $message")
        }
    }

    override fun onTagDiscovered(tag: Tag?) {
        if (mode != Mode.CONSUMER) {
            appendToDebugConsole("Tag discovered, but not in consumer mode. Ignoring.")
            return
        }

        appendToDebugConsole("NFC Tag Discovered!")
        val isoDep = IsoDep.get(tag)
        if (isoDep == null) {
            appendToDebugConsole("Tag is not IsoDep compatible.")
            return
        }

        try {
            isoDep.connect()
            appendToDebugConsole("IsoDep connected.")

            // 1. Select the application.
            appendToDebugConsole("Sending SELECT APDU...")
            val selectResult = isoDep.transceive(SELECT_APDU)
            if (!Arrays.equals(SW_SUCCESS, selectResult)) {
                appendToDebugConsole("SELECT APDU failed. Response: " + selectResult.joinToString("") { "%02X".format(it) })
                return
            }
            appendToDebugConsole("SELECT APDU successful.")

            // 2. Request the data.
            appendToDebugConsole("Sending GET_DATA command...")
            val dataResult = isoDep.transceive(GET_DATA_COMMAND)
            val drugData = String(dataResult, StandardCharsets.UTF_8)
            appendToDebugConsole("Response received: $drugData")

            runOnUiThread {
                statusText.text = getString(R.string.success_data, drugData)
                statusText.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_green_light))
            }
            isoDep.close()
            appendToDebugConsole("IsoDep closed.")
        } catch (e: Exception) {
            appendToDebugConsole("Error onTagDiscovered: ${e.message}")
            runOnUiThread { statusText.text = getString(R.string.error_hold_phones_closer) }
        }
    }

    override fun onPause() {
        super.onPause()
        disableReaderMode()
        appendToDebugConsole("App paused.")
    }

    override fun onResume() {
        super.onResume()
        if (mode == Mode.CONSUMER) {
            enableReaderMode()
        }
        appendToDebugConsole("App resumed.")
    }
}
