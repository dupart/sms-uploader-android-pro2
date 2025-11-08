package com.example.smsuploader

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var statusTv: TextView
    private lateinit var serverUrlEt: EditText
    private lateinit var numbersEt: EditText
    private lateinit var saveSettingsBtn: Button
    private lateinit var notifSwitch: Switch
    private lateinit var testBtn: Button
    private lateinit var historyBtn: Button

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val smsGranted = (perms[Manifest.permission.RECEIVE_SMS] == true) &&
                         (perms[Manifest.permission.READ_SMS] == true)
        val notifGranted = if (Build.VERSION.SDK_INT >= 33)
            perms[Manifest.permission.POST_NOTIFICATIONS] == true else true

        statusTv.text = if (smsGranted && notifGranted) "Permissions accordées" else "Permissions partielles"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        NotificationHelper.createChannel(this)

        statusTv = findViewById(R.id.statusTv)
        serverUrlEt = findViewById(R.id.serverUrlEt)
        numbersEt = findViewById(R.id.numbersEt)
        saveSettingsBtn = findViewById(R.id.saveSettingsBtn)
        notifSwitch = findViewById(R.id.notifSwitch)
        testBtn = findViewById(R.id.testButton)
        historyBtn = findViewById(R.id.historyBtn)

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        serverUrlEt.setText(prefs.getString("server_url", ""))
        numbersEt.setText(prefs.getString("allowed_senders", ""))
        notifSwitch.isChecked = prefs.getBoolean("notif_enabled", true)

        saveSettingsBtn.setOnClickListener {
            prefs.edit()
                .putString("server_url", serverUrlEt.text.toString().trim())
                .putString("allowed_senders", numbersEt.text.toString().trim())
                .apply()
            statusTv.text = "Réglages enregistrés"
        }

        notifSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notif_enabled", isChecked).apply()
            statusTv.text = if (isChecked) "Notifications activées" else "Notifications désactivées"
            if (isChecked && Build.VERSION.SDK_INT >= 33) {
                requestPermissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        }

        testBtn.setOnClickListener {
            val serverUrl = serverUrlEt.text.toString().trim()
            if (serverUrl.isEmpty()) {
                statusTv.text = "Renseigne l'URL du serveur"
                return@setOnClickListener
            }
            val sampleSender = "TEST"
            val content = "Test message at " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            NetworkHelper.sendSmsToServer(this, serverUrl, sampleSender, content, System.currentTimeMillis()) { success, response ->
                runOnUiThread {
                    statusTv.text = if (success) "Test envoyé : $response" else "Erreur envoi : $response"
                    if (prefs.getBoolean("notif_enabled", true)) {
                        NotificationHelper.show(this, "Test d'envoi",
                            if (success) "OK : $response" else "Erreur : $response")
                    }
                    // Save to history
                    AppDb.get(this).smsLogDao().insert(
                        SmsLog(
                            id = 0,
                            sender = sampleSender,
                            content = content,
                            timestamp = System.currentTimeMillis(),
                            success = success,
                            response = response
                        )
                    )
                }
            }
        }

        historyBtn.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.RECEIVE_SMS)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.READ_SMS)
        }
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (needed.isNotEmpty()) {
            requestPermissionLauncher.launch(needed.toTypedArray())
        } else {
            statusTv.text = "Permissions accordées"
        }
    }
}
