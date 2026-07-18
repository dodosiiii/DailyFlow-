package com.dailyflow.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey val dateString: String, // YYYY-MM-DD (one entry per day maximum)
    val mood: String, // Excellent, Good, Okay, Bad, Awful
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)
