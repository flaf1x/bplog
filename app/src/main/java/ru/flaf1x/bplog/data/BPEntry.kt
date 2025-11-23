package ru.flaf1x.bplog.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "bp_entries")
data class BPEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val timestamp: String = LocalDateTime.now().toString(),
    val note: String = "",
    val period: String = "Утро" // Утро, День, Вечер
)
