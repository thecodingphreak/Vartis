package com.vartis.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WatchEntity::class, WatchEventEntity::class, AnnouncementAlertEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class VartisDatabase : RoomDatabase() {
    abstract fun watchDao(): WatchDao

    companion object {
        fun create(context: Context): VartisDatabase =
            Room.databaseBuilder(context, VartisDatabase::class.java, "vartis.db").build()
    }
}
