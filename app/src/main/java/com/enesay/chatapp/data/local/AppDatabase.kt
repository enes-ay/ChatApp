package com.enesay.chatapp.data.local


import androidx.room.Database
import androidx.room.RoomDatabase
import com.enesay.chatapp.domain.model.Message

@Database(entities = [Message::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
}