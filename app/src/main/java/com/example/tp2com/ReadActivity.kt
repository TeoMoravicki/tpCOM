package com.example.tp2com

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.MifareClassic
import android.nfc.tech.Ndef
import android.nfc.tech.NfcF
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ReadActivity : AppCompatActivity() {
    private lateinit var textView: TextView

    private val nfcAdapter: NfcAdapter? by lazy {
        NfcAdapter.getDefaultAdapter(this)
    }
    private var pendingIntent: PendingIntent? = null
    private var intentFiltersArray: Array<IntentFilter>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("NFC_TEST", "onCreate")
        setContentView(R.layout.activity_read)

        textView = findViewById(R.id.text_view)
        textView.text = "Esperando tarjeta NFC..."

        if (nfcAdapter == null) {
            Toast.makeText(this, "NFC not supported", Toast.LENGTH_SHORT).show()
            return
        }

        if (!nfcAdapter!!.isEnabled) {
            Toast.makeText(this, "Please turn on NFC", Toast.LENGTH_SHORT).show()
        }

        val intent = Intent(this, javaClass)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

        pendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_MUTABLE
            )
        } else {
            PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )
        }

        intentFiltersArray = arrayOf(
            IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)
        )

        handleIntent(getIntent())
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return

        val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)

        if (tag != null) {
            val mifare = MifareClassic.get(tag)

            mifare.connect()

            val info = """
UID: ${
                tag.id.joinToString(":") {
                    "%02X".format(it)
                }
            }

Sectores: ${mifare.sectorCount}

Bloques: ${mifare.blockCount}

Tamaño: ${mifare.size} bytes
""".trimIndent()

            textView.text = info

            for (sector in 0 until mifare.sectorCount) {

                val auth = mifare.authenticateSectorWithKeyA(
                    sector,
                    MifareClassic.KEY_DEFAULT
                )

                Log.d(
                    "MIFARE",
                    "Sector $sector -> $auth"
                )
            }

            mifare.close()
        }


    }

    override fun onResume() {
        super.onResume()
        Log.d("NFC_TEST", "onResume")
        // Enable NFC foreground dispatch to listen for tags
        nfcAdapter?.enableForegroundDispatch(
            this,
            pendingIntent,
            null,
            null
        )
    }

    override fun onPause() {
        // Disable NFC foreground dispatch
        if (this.isFinishing) {
            nfcAdapter?.disableForegroundDispatch(this)
        }
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d("NFC_TEST", "onNewIntent")

        Toast.makeText(this, "TAG DETECTADO", Toast.LENGTH_SHORT).show()

        handleIntent(intent)
    }

    fun toAuth(mifare: MifareClassic) {
        val ok = mifare.authenticateSectorWithKeyA(
            1,
            MifareClassic.KEY_DEFAULT
        )

        Toast.makeText(this, "Auth: $ok", Toast.LENGTH_LONG).show()
    }
}