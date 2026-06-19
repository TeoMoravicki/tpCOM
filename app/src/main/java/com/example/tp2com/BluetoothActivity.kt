package com.example.tp2com

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.BluetoothLeScanner
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class BluetoothActivity : AppCompatActivity() {

    private lateinit var txtResult: TextView
    private lateinit var btnScan: Button

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private var bleScanner: BluetoothLeScanner? = null

    private val handler = Handler(Looper.getMainLooper())

    private var scanning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_bluetooth)

        txtResult = findViewById(R.id.txtResult)
        btnScan = findViewById(R.id.btnScan)

        val bluetoothManager =
            getSystemService(BLUETOOTH_SERVICE) as BluetoothManager

        bluetoothAdapter = bluetoothManager.adapter

        bleScanner = bluetoothAdapter.bluetoothLeScanner

        requestBlePermissions()

        btnScan.setOnClickListener {
            startBleScan()
        }
    }

    private fun requestBlePermissions() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                ),
                100
            )
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    private fun startBleScan() {

        if (scanning) return

        txtResult.text = "Escaneando..."

        scanning = true

        bleScanner?.startScan(scanCallback)

        handler.postDelayed({

            scanning = false

            bleScanner?.stopScan(scanCallback)

        }, 10000)
    }

    private val scanCallback = object : ScanCallback() {

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onScanResult(
            callbackType: Int,
            result: ScanResult
        ) {

            val deviceName =
                result.device.name ?: "Desconocido"

            val rssi = result.rssi

            val distance = calculateDistance(rssi)

            txtResult.text =
                """
                Dispositivo: $deviceName
                
                RSSI: $rssi dBm
                
                Distancia estimada:
                ${"%.2f".format(distance)} m
                """.trimIndent()
        }
    }

    private fun calculateDistance(
        rssi: Int
    ): Double {

        val txPower = -59

        return Math.pow(
            10.0,
            (txPower - rssi) / 20.0
        )
    }
}