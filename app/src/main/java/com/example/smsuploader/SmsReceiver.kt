package com.example.smsuploader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import android.util.Log
import androidx.preference.PreferenceManager

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null || context == null) return
        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") return

        val bundle: Bundle? = intent.extras
        try {
            val pdus = bundle?.get("pdus") as? Array<*>
            val format = bundle?.getString("format")
            if (pdus == null) return

            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val allowedCsv = prefs.getString("allowed_senders", "") ?: ""
            val allowedList = allowedCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            val notifEnabled = prefs.getBoolean("notif_enabled", true)
            val serverUrl = prefs.getString("server_url", "") ?: ""

            for (pdu in pdus) {
                val sms = SmsMessage.createFromPdu(pdu as ByteArray, format)
                val sender = sms.originatingAddress ?: ""
                val messageBody = sms.messageBody ?: ""
                val timestamp = sms.timestampMillis

                if (allowedList.isNotEmpty() && allowedList.none { sender.contains(it) }) {
                    continue
                }

                if (serverUrl.isBlank()) {
                    // log locally that server URL is missing
                    AppDb.get(context).smsLogDao().insert(
                        SmsLog(0, sender, messageBody, timestamp, false, "SERVER_URL_EMPTY")
                    )
                    continue
                }

                NetworkHelper.sendSmsToServer(context, serverUrl, sender, messageBody, timestamp) { success, resp ->
                    Log.i("SmsReceiver", "Upload status: $success / $resp")
                    if (notifEnabled) {
                        val title = if (success) "SMS envoyé au serveur" else "Échec d'envoi"
                        val msg = if (success) "De $sender : ${messageBody.take(40)}" else "Erreur : $resp"
                        NotificationHelper.show(context, title, msg)
                    }
                    // Save to history
                    AppDb.get(context).smsLogDao().insert(
                        SmsLog(0, sender, messageBody, timestamp, success, resp)
                    )
                }
            }
        } catch (e: Exception) {
            AppDb.get(context!!).smsLogDao().insert(
                SmsLog(0, "SYSTEM", "Receiver error: ${e.message}", System.currentTimeMillis(), false, "EXC")
            )
        }
    }
}
