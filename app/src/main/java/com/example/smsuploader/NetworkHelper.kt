package com.example.smsuploader

import android.content.Context
import okhttp3.*
import java.io.IOException

object NetworkHelper {
    private val client = OkHttpClient()

    fun sendSmsToServer(context: Context, serverUrl: String, sender: String, content: String, timestamp: Long, callback: (Boolean, String)->Unit) {
        val form = FormBody.Builder()
            .add("sender", sender)
            .add("content", content)
            .add("ts", timestamp.toString())
            .build()

        val req = Request.Builder()
            .url(serverUrl)
            .post(form)
            .build()

        client.newCall(req).enqueue(object: Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, e.message ?: "network error")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        callback(false, "HTTP ${it.code}")
                    } else {
                        val body = it.body?.string() ?: ""
                        callback(true, body)
                    }
                }
            }
        })
    }
}
