package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ListingEntity::class,
        BookingEntity::class,
        MessageThreadEntity::class,
        ChatMessageEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HomadeDatabase : RoomDatabase() {
    abstract fun homadeDao(): HomadeDao

    companion object {
        @Volatile
        private var INSTANCE: HomadeDatabase? = null

        fun getInstance(context: Context): HomadeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomadeDatabase::class.java,
                    "homade.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
