package com.smsforward.tg

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tokenEdit = findViewById<EditText>(R.id.tokenEdit)
        val chatIdEdit = findViewById<EditText>(R.id.chatIdEdit)
        val saveButton = findViewById<Button>(R.id.saveButton)
        statusText = findViewById(R.id.statusText)

        tokenEdit.setText(Settings.getToken(this))
        chatIdEdit.setText(Settings.getChatId(this))

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECEIVE_SMS), 1)
        }

        saveButton.setOnClickListener {
            Settings.save(this, tokenEdit.text.toString(), chatIdEdit.text.toString())
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            updateStatus()
        }

        updateStatus()
    }

    private fun updateStatus() {
        val permissionOk = ActivityCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED
        val configured = Settings.isConfigured(this)
        statusText.text = when {
            !permissionOk -> "Нет разрешения на приём SMS"
            !configured -> "Настройки не заполнены"
            else -> "Готово: входящие SMS пересылаются в канал"
        }
    }
}
