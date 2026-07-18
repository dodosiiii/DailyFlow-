package com.dailyflow.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val dueDateString: String, // format: YYYY-MM-DD
    val priority: String, // High, Medium, Low
    val isCompleted: Boolean = false,
    val completedAt: Long = 0L
)
