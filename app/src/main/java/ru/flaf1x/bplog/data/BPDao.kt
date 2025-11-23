package ru.flaf1x.bplog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BPDao {
    @Query("SELECT * FROM bp_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<BPEntry>>

    @Insert
    suspend fun insertEntry(entry: BPEntry)

    @androidx.room.Update
    suspend fun updateEntry(entry: BPEntry)

    @Delete
    suspend fun deleteEntry(entry: BPEntry)
}
