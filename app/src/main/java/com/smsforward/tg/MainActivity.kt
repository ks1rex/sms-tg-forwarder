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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var chatIdEdit: EditText
    private lateinit var sim1ChatIdEdit: EditText
    private lateinit var sim2ChatIdEdit: EditText
    private lateinit var tokenEdit: EditText
    private lateinit var relayUrlEdit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tokenEdit = findViewById(R.id.tokenEdit)
        chatIdEdit = findViewById(R.id.chatIdEdit)
        val sim1Check = findViewById<CheckBox>(R.id.sim1Check)
        val sim2Check = findViewById<CheckBox>(R.id.sim2Check)
        val sim1NumberEdit = findViewById<EditText>(R.id.sim1NumberEdit)
        val sim2NumberEdit = findViewById<EditText>(R.id.sim2NumberEdit)
        sim1ChatIdEdit = findViewById(R.id.sim1ChatIdEdit)
        sim2ChatIdEdit = findViewById(R.id.sim2ChatIdEdit)
        relayUrlEdit = findViewById(R.id.relayUrlEdit)
        val saveButton = findViewById<Button>(R.id.saveButton)
        val testButton = findViewById<Button>(R.id.testButton)
        statusText = findViewById(R.id.statusText)

        tokenEdit.setText(Settings.getToken(this))
        chatIdEdit.setText(Settings.getChatId(this))
        sim1Check.isChecked = Settings.isSim1Enabled(this)
        sim2Check.isChecked = Settings.isSim2Enabled(this)
        sim1NumberEdit.setText(Settings.getSim1Number(this))
        sim2NumberEdit.setText(Settings.getSim2Number(this))
        sim1ChatIdEdit.setText(Settings.getSim1ChatId(this))
        sim2ChatIdEdit.setText(Settings.getSim2ChatId(this))
        relayUrlEdit.setText(Settings.getRelayUrl(this))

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
                sim2NumberEdit.text.toString(),
                sim1ChatIdEdit.text.toString(),
                sim2ChatIdEdit.text.toString(),
                relayUrlEdit.text.toString()
            )
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            updateStatus()
        }

        testButton.setOnClickListener { sendTestMessage() }

        updateStatus()
    }

    private fun sendTestMessage() {
        val token = tokenEdit.text.toString().trim()
        val chatId = chatIdEdit.text.toString().trim()
        if (token.isEmpty() || chatId.isEmpty()) {
            Toast.makeText(this, "Заполни токен и канал по умолчанию", Toast.LENGTH_SHORT).show()
            return
        }
        val relayUrl = relayUrlEdit.text.toString().trim()
        Toast.makeText(this, "Отправляю...", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val (ok, reason) = withContext(Dispatchers.IO) {
                TelegramClient.sendMessageVerbose(token, chatId, "✅ Тест связи с этого устройства прошёл", relayUrl)
            }
            statusText.text = if (ok) "Тест: отправлено, проверь Telegram" else "Тест: ошибка — $reason"
            Toast.makeText(
                this@MainActivity,
                if (ok) "Отправлено, проверь Telegram" else "Ошибка: $reason",
                Toast.LENGTH_LONG
            ).show()
        }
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
