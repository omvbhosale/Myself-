package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // e.g., "Work", "Personal", "Health", "Finance", "Urgent"
    val priority: String, // "LOW", "MEDIUM", "HIGH"
    val dueDate: Long, // timestamp
    val isCompleted: Boolean = false,
    val isRecurring: Boolean = false,
    val recurrencePattern: String = "NONE", // "DAILY", "WEEKLY"
    val reminderTime: Long? = null
)

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dailyStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "date"]
)
data class HabitLog(
    val habitId: Long,
    val date: String // "yyyy-MM-dd"
)

@Entity(tableName = "nofap_state")
data class NoFapState(
    @PrimaryKey val id: Long = 1,
    val lastRelapseTime: Long = System.currentTimeMillis(),
    val bestStreakDays: Int = 0,
    val relapseCount: Int = 0,
    val dailyCheckInCount: Int = 0,
    val lastCheckInDate: String = "" // "yyyy-MM-dd"
)

@Entity(tableName = "nofap_urge_logs")
data class NoFapUrgeLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val intensity: Int, // 1 to 5
    val trigger: String,
    val notes: String
)

@Entity(tableName = "finance_logs")
data class FinanceLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String, // Food, Travel, Shopping, Education, Health, Bills, Entertainment, Other
    val date: Long, // timestamp
    val notes: String = ""
)

@Entity(tableName = "countdown_events")
data class CountdownEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetDate: Long // timestamp
)

@Entity(tableName = "book_progress")
data class BookProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String = "",
    val totalPages: Int,
    val pagesRead: Int = 0,
    val readingTimeMinutes: Int = 0,
    val readingStreak: Int = 0,
    val notes: String = "",
    val favoriteQuotes: String = "" // semicolon separated
)

@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "PUSH", "PULL", "LEGS", "CARDIO"
    val timestamp: Long = System.currentTimeMillis(),
    val bodyWeight: Double = 0.0
)

@Entity(tableName = "workout_sets")
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val weight: Double
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey val date: String, // "yyyy-MM-dd"
    val accomplishments: String = "",
    val distractions: String = "",
    val learnings: String = "",
    val improvements: String = "",
    val gratitude: String = "",
    val voiceNotePath: String? = null
)
