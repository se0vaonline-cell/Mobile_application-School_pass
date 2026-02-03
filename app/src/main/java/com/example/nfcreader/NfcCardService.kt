package com.example.nfcreader

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.cardemulation.HostApduService
import android.os.Bundle
import android.util.Log
import java.nio.charset.Charset

class NfcCardService : HostApduService() {

    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        Log.d("NFC_HCE", "APDU received")

        val uid = SecureStorage(applicationContext).load("nfc_uid")
            ?: "NO_UID"

        val textBytes = uid.toByteArray(Charset.forName("UTF-8"))

        val ndefRecord = NdefRecord.createTextRecord("en", uid)
        val ndefMessage = NdefMessage(arrayOf(ndefRecord))

        val response = ndefMessage.toByteArray() + byteArrayOf(0x90.toByte(), 0x00)

        return response
    }

    override fun onDeactivated(reason: Int) {
        Log.d("NFC_HCE", "Deactivated: $reason")
    }
}
