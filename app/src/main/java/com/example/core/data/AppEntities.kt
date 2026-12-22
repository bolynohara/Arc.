package com.example.core.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agenda_items")
data class AgendaItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val dateMillis: Long,
    val timeLabel: String = "09:00",
    val category: String = "Umum",
    val reminderEnabled: Boolean = false,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "task_items")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val priority: String = "Sedang", // Tinggi, Sedang, Rendah
    val dueDateLabel: String = "Hari ini",
    val reminderEnabled: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "note_items")
data class NoteItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val colorTag: Int = 0,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val gratitude: String = "",
    val mood: String = "Tenang", // Senang, Tenang, Bersyukur, Lelah, Sedih
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetAmount: Long,
    val currentAmount: Long = 0L,
    val targetDateLabel: String = "",
    val accentIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "finance_records")
data class FinanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Long,
    val isIncome: Boolean,
    val category: String = "Lainnya",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmark(
    @PrimaryKey val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int = 1,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calc_history")
data class CalcHistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val expression: String,
    val result: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_records")
data class ActivityRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val sportType: String = "Lari", // Lari, Jalan, Sepeda, Hiking, Workout
    val startedAtMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0L,
    val distanceMeters: Double = 0.0,
    val avgPaceSecPerKm: Double = 0.0,
    val avgSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val caloriesBurned: Int = 0,
    val routePointsJson: String = "[]",
    val splitsJson: String = "[]",
    val note: String = ""
)

@Entity(tableName = "habit_items")
data class HabitItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String = "Kesehatan",
    val colorIndex: Int = 0,
    val targetDaysPerWeek: Int = 7,
    val timeLabel: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habitId", "dateKey"],
    foreignKeys = [
        androidx.room.ForeignKey(
            entity = HabitItem::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = androidx.room.ForeignKey.CASCADE
        )
    ],
    indices = [androidx.room.Index(value = ["habitId"]), androidx.room.Index(value = ["dateKey"])]
)
data class HabitCompletion(
    val habitId: Int,
    val dateKey: String, // yyyy-MM-dd local date
    val completedAt: Long = System.currentTimeMillis()
)

