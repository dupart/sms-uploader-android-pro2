package com.example.smsuploader

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SmsLogDao {
    @Insert
    fun insert(log: SmsLog)

    @Query("SELECT * FROM sms_log ORDER BY id DESC")
    fun getAll(): List<SmsLog>

    @Query("DELETE FROM sms_log")
    fun clear()
}
