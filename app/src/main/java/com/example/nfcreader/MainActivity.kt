package com.example.nfcreader

import android.app.PendingIntent
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : AppCompatActivity() {

    private lateinit var nfcAdapter: NfcAdapter
    private lateinit var pendingIntent: PendingIntent
    private lateinit var secureStorage: SecureStorage

    private var currentScreen by mutableStateOf("menu")
    private var lastUid by mutableStateOf("Нет данных")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        secureStorage = SecureStorage(this)
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        // Загружаем последний UID, если он есть
        secureStorage.load("nfc_uid")?.let { lastUid = it }

        pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        setContent {
            when (currentScreen) {
                "menu" -> MenuScreen(
                    lastUid = lastUid,
                    onWriteClicked = { currentScreen = "write" },
                    onEmulateClicked = { currentScreen = "emulate" }
                )
                "write" -> WriteScreen(onBack = { currentScreen = "menu" })
                "emulate" -> EmulateScreen(onBack = { currentScreen = "menu" })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tag: Tag? = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        tag?.let {
            val uidBytes = it.id
            val uidString = uidBytes.joinToString("") { b -> "%02X".format(b) }
            Log.d("NFC_DEBUG", "UID: $uidString")

            // Сохраняем и показываем на экране
            secureStorage.save("nfc_uid", uidString)
            lastUid = uidString

            currentScreen = "menu"
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter.disableForegroundDispatch(this)
    }
}

@Composable
fun MenuScreen(lastUid: String, onWriteClicked: () -> Unit, onEmulateClicked: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Последний UID: $lastUid", color = Color.White)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onWriteClicked, modifier = Modifier.fillMaxWidth()) {
            Text("Запись NFC", color = Color.White)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onEmulateClicked, modifier = Modifier.fillMaxWidth()) {
            Text("Эмуляция NFC", color = Color.White)
        }
    }
}

@Composable
fun WriteScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Поднесите NFC тег для записи", color = Color.White)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад", color = Color.White)
        }
    }
}

@Composable
fun EmulateScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Эмуляция NFC активна", color = Color.White)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад", color = Color.White)
        }
    }
}
