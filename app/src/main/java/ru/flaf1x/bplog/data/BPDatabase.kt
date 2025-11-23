package ru.flaf1x.bplog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BPEntry::class], version = 2, exportSchema = false)
abstract class BPDatabase : RoomDatabase() {
    abstract fun bpDao(): BPDao

    companion object {
        @Volatile
        private var Instance: BPDatabase? = null

        fun getDatabase(context: Context): BPDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, BPDatabase::class.java, "bp_database")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
