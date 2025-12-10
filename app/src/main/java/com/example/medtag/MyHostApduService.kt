package com.example.medtag

import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.util.Log
import com.example.medtag.NfcConstants.GET_DATA_COMMAND
import com.example.medtag.NfcConstants.SW_DATA_NOT_FOUND
import com.example.medtag.NfcConstants.SW_SUCCESS
import com.example.medtag.NfcConstants.buildSelectApdu
import java.util.Arrays

class MyHostApduService : HostApduService() {

    private var isAppSelected = false

    override fun processCommandApdu(commandApdu: ByteArray, extras: Bundle?): ByteArray {
        Log.d("HCE", "Received APDU: " + commandApdu.joinToString("") { "%02X".format(it) })

        val selectApdu = buildSelectApdu(NfcConstants.AID)

        return when {
            Arrays.equals(selectApdu, commandApdu) -> {
                Log.d("HCE", "Application selected")
                isAppSelected = true
                SW_SUCCESS
            }
            isAppSelected && Arrays.equals(GET_DATA_COMMAND, commandApdu) -> {
                Log.d("HCE", "Data requested")
                val message = "{ \"drug_id\": \"98765\", \"status\": \"authentic\" }"
                isAppSelected = false // Reset after data is sent
                message.toByteArray()
            }
            else -> {
                Log.d("HCE", "Unknown command")
                SW_DATA_NOT_FOUND
            }
        }
    }

    override fun onDeactivated(reason: Int) {
        Log.d("HCE", "Connection Lost")
        isAppSelected = false
    }
}