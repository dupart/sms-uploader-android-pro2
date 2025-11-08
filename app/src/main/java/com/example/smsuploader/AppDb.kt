package com.example.smsuploader

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SmsLog::class], version = 1)
abstract class AppDb : RoomDatabase() {
    abstract fun smsLogDao(): SmsLogDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null
        fun get(context: Context): AppDb {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDb::class.java, "sms_uploader.db")
                    .allowMainThreadQueries() // simple demo
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
