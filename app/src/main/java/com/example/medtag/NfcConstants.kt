package com.example.medtag

object NfcConstants {

    val AID = "F0010203040506"
    val SELECT_APDU_HEADER = "00A40400"
    val SELECT_APDU = buildSelectApdu(AID)

    // Command to request data from the HCE service
    val GET_DATA_COMMAND = "00B0000000".toByteArray()

    val SW_SUCCESS = byteArrayOf(0x90.toByte(), 0x00.toByte())
    val SW_DATA_NOT_FOUND = byteArrayOf(0x6A.toByte(), 0x82.toByte())

    fun buildSelectApdu(aid: String): ByteArray {
        // Format: [CLASS | INSTRUCTION | PARAMETER 1 | PARAMETER 2 | LENGTH | DATA]
        val len = aid.length / 2
        val command = SELECT_APDU_HEADER + String.format("%02X", len) + aid + "00"
        return command.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}