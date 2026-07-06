package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "BUILD" (Kazanma) or "BREAK" (Bırakma)
    val frequency: String = "EVERYDAY", // "EVERYDAY"
    val streak: Int = 0, // For BUILD: streak count. For BREAK: helper for offline days if desired, but calculated dynamically
    val lastCompletedDate: String = "", // "yyyy-MM-dd"
    val startDate: Long = System.currentTimeMillis() // For BREAK: when the break target started
)
