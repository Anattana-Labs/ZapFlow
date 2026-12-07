package com.shizenworks.zapflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ShortcutEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ZapFlowDatabase : RoomDatabase() {
    abstract fun shortcutDao(): ShortcutDao

    companion object {
        fun create(context: Context): ZapFlowDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ZapFlowDatabase::class.java,
                "zapflow.db",
            ).build()
    }
}
