package com.example.smsuploader

import android.content.Context

class HistoryRepository private constructor(context: Context) {
    private val dao = AppDatabase.get(context).smsLogDao()

    fun insertLog(log: SmsLog) = dao.insert(log)
    fun getAll(): List<SmsLog> = dao.getAll()

    companion object {
        @Volatile private var INSTANCE: HistoryRepository? = null
        fun get(context: Context): HistoryRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: HistoryRepository(context.applicationContext).also { INSTANCE = it }
            }
    }
}
