package com.smsforward.tg

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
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
        val sim1Check = findViewById<CheckBox>(R.id.sim1Check)
        val sim2Check = findViewById<CheckBox>(R.id.sim2Check)
        val sim1NumberEdit = findViewById<EditText>(R.id.sim1NumberEdit)
        val sim2NumberEdit = findViewById<EditText>(R.id.sim2NumberEdit)
        val saveButton = findViewById<Button>(R.id.saveButton)
        statusText = findViewById(R.id.statusText)

        tokenEdit.setText(Settings.getToken(this))
        chatIdEdit.setText(Settings.getChatId(this))
        sim1Check.isChecked = Settings.isSim1Enabled(this)
        sim2Check.isChecked = Settings.isSim2Enabled(this)
        sim1NumberEdit.setText(Settings.getSim1Number(this))
        sim2NumberEdit.setText(Settings.getSim2Number(this))

        val neededPermissions = arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_PHONE_STATE)
            .filter { ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (neededPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, neededPermissions.toTypedArray(), 1)
        }

        saveButton.setOnClickListener {
            Settings.save(
                this,
                tokenEdit.text.toString(),
                chatIdEdit.text.toString(),
                sim1Check.isChecked,
                sim2Check.isChecked,
                sim1NumberEdit.text.toString(),
                sim2NumberEdit.text.toString()
            )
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
