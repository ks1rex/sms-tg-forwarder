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

        sim1Check = findViewById(R.id.sim1Check)
        sim2Check = findViewById(R.id.sim2Check)
        sim1NumberEdit = findViewById(R.id.sim1NumberEdit)
        sim2NumberEdit = findViewById(R.id.sim2NumberEdit)
        sim1ChatIdEdit = findViewById(R.id.sim1ChatIdEdit)
        sim2ChatIdEdit = findViewById(R.id.sim2ChatIdEdit)
        saveButton = findViewById(R.id.saveButton)
        val testButton = findViewById<Button>(R.id.testButton)
        statusText = findViewById(R.id.statusText)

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
                    sim1Check.isChecked,
                    sim2Check.isChecked,
                    sim1NumberEdit.text.toString(),
                    sim2NumberEdit.text.toString(),
                    sim1ChatIdEdit.text.toString(),
                    sim2ChatIdEdit.text.toString()
                )
                Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
                setEditing(false)
            } else {
                setEditing(true)
            }
            updateStatus()
        }

        testButton.setOnClickListener { runCheck() }

        setEditing(!Settings.hasSavedOnce(this))
        updateStatus()
    }

    private fun setEditing(editing: Boolean) {
        isEditing = editing
        for (field in listOf(sim1NumberEdit, sim2NumberEdit, sim1ChatIdEdit, sim2ChatIdEdit)) {
            field.isEnabled = editing
        }
        sim1Check.isEnabled = editing
        sim2Check.isEnabled = editing
        saveButton.text = if (editing) "Сохранить" else "Редактировать"
    }

    private fun runCheck() {
        Toast.makeText(this, "Проверка...", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            val (ok, reason) = withContext(Dispatchers.IO) {
                TelegramClient.sendMessageVerbose(Settings.TOKEN, Settings.DEFAULT_CHAT_ID, "✅ Проверка связи", Settings.RELAY_URL)
            }
            statusText.text = if (ok) "Проверка: OK" else "Проверка: ошибка — $reason"
            Toast.makeText(this@MainActivity, if (ok) "OK" else "Ошибка: $reason", Toast.LENGTH_LONG).show()
        }
    }

    private fun updateStatus() {
        val permissionOk = ActivityCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED
        statusText.text = if (permissionOk) "Активно" else "Нет разрешения"
    }
}
