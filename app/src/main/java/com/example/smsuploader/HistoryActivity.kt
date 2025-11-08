package com.example.smsuploader

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val rv = findViewById<RecyclerView>(R.id.historyRv)
        rv.layoutManager = LinearLayoutManager(this)
        val dao = AppDb.get(this).smsLogDao()
        val items = dao.getAll()
        rv.adapter = HistoryAdapter(items)
    }
}
