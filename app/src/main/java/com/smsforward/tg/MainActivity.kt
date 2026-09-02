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
    private lateinit var sim1Check: CheckBox
    private lateinit var sim2Check: CheckBox
    private lateinit var sim1NumberEdit: EditText
    private lateinit var sim2NumberEdit: EditText
    private lateinit var sim1ChatIdEdit: EditText
    private lateinit var sim2ChatIdEdit: EditText
    private lateinit var saveButton: Button
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        chatIdEdit = findViewById(R.id.chatIdEdit)
        sim1Check = findViewById(R.id.sim1Check)
        sim2Check = findViewById(R.id.sim2Check)
        sim1NumberEdit = findViewById(R.id.sim1NumberEdit)
        sim2NumberEdit = findViewById(R.id.sim2NumberEdit)
        sim1ChatIdEdit = findViewById(R.id.sim1ChatIdEdit)
        sim2ChatIdEdit = findViewById(R.id.sim2ChatIdEdit)
        saveButton = findViewById(R.id.saveButton)
        val testButton = findViewById<Button>(R.id.testButton)
        statusText = findViewById(R.id.statusText)

        chatIdEdit.setText(Settings.getChatId(this))
        sim1Check.isChecked = Settings.isSim1Enabled(this)
        sim2Check.isChecked = Settings.isSim2Enabled(this)
        sim1NumberEdit.setText(Settings.getSim1Number(this))
        sim2NumberEdit.setText(Settings.getSim2Number(this))
        sim1ChatIdEdit.setText(Settings.getSim1ChatId(this))
        sim2ChatIdEdit.setText(Settings.getSim2ChatId(this))

        val neededPermissions = arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_PHONE_STATE)
            .filter { ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (neededPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, neededPermissions.toTypedArray(), 1)
        }

        saveButton.setOnClickListener {
            if (isEditing) {
                Settings.save(
                    this,
                    chatIdEdit.text.toString(),
                    sim1Check.isChecked,
                    sim2Check.isChecked,
                    sim1NumberEdit.text.toString(),
                    sim2NumberEdit.text.toString(),
                    sim1ChatIdEdit.text.toString(),
                    sim2ChatIdEdit.text.toString()
                )
                Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
                setEditing(false)
            } else {
                setEditing(true)
            }
            updateStatus()
        }

        testButton.setOnClickListener { sendTestMessage() }

        setEditing(!Settings.hasSavedOnce(this))
        updateStatus()
    }

    private fun setEditing(editing: Boolean) {
        isEditing = editing
        for (field in listOf(chatIdEdit, sim1NumberEdit, sim2NumberEdit, sim1ChatIdEdit, sim2ChatIdEdit)) {
            field.isEnabled = editing
        }
        sim1Check.isEnabled = editing
        sim2Check.isEnabled = editing
        saveButton.text = if (editing) "Сохранить" else "Редактировать"
    }

    private fun sendTestMessage() {
        val chatId = chatIdEdit.text.toString().trim()
        if (chatId.isEmpty()) {
            Toast.makeText(this, "Заполни канал по умолчанию", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "Отправляю...", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val (ok, reason) = withContext(Dispatchers.IO) {
                TelegramClient.sendMessageVerbose(
                    Settings.TOKEN,
                    chatId,
                    "✅ Тест связи с этого устройства прошёл",
                    Settings.RELAY_URL
                )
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
