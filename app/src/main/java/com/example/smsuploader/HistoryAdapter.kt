package com.example.smsuploader

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val items: List<SmsLog>) : RecyclerView.Adapter<HistoryAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val senderTv: TextView = view.findViewById(R.id.senderTv)
        val contentTv: TextView = view.findViewById(R.id.contentTv)
        val statusTv: TextView = view.findViewById(R.id.statusTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        holder.senderTv.text = "De: ${item.sender} • ${fmt.format(Date(item.timestamp))}"
        holder.contentTv.text = item.content
        holder.statusTv.text = if (item.success) "✓ envoyé • ${item.response}" else "✗ échec • ${item.response}"
    }

    override fun getItemCount(): Int = items.size
}
