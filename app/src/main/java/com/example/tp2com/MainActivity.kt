package com.example.tp2com

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val write: Button = findViewById(R.id.write)
        val read: Button = findViewById(R.id.read)
        val bluetooth: Button = findViewById(R.id.bluetooth)

        // Navigating to write activity
        write.setOnClickListener {
            val intent = Intent(this, WriteActivity::class.java)
            startActivity(intent)
        }

        // Navigating to read activity
        read.setOnClickListener {
            val intent = Intent(this, ReadActivity::class.java)
            startActivity(intent)
        }

        bluetooth.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    BluetoothActivity::class.java
                )
            )
        }
    }
}
