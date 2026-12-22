package com.example.core.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgendaDao {
    @Query("SELECT * FROM agenda_items ORDER BY isDone ASC, dateMillis ASC, timeLabel ASC")
    fun observeAll(): Flow<List<AgendaItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AgendaItem): Long

    @Update
    suspend fun update(item: AgendaItem)

    @Delete
    suspend fun delete(item: AgendaItem)

    @Query("DELETE FROM agenda_items")
    suspend fun clearAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM task_items ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAll(): Flow<List<TaskItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TaskItem): Long

    @Update
    suspend fun update(item: TaskItem)

    @Delete
    suspend fun delete(item: TaskItem)

    @Query("DELETE FROM task_items")
    suspend fun clearAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM note_items ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<NoteItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: NoteItem): Long

    @Update
    suspend fun update(item: NoteItem)

    @Delete
    suspend fun delete(item: NoteItem)

    @Query("DELETE FROM note_items")
    suspend fun clearAll()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<JournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: JournalEntry): Long

    @Update
    suspend fun update(item: JournalEntry)

    @Delete
    suspend fun delete(item: JournalEntry)

    @Query("DELETE FROM journal_entries")
    suspend fun clearAll()
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_goals ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavingsGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SavingsGoal): Long

    @Update
    suspend fun update(item: SavingsGoal)

    @Delete
    suspend fun delete(item: SavingsGoal)

    @Query("DELETE FROM savings_goals")
    suspend fun clearAll()
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_records ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<FinanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FinanceRecord): Long

    @Update
    suspend fun update(item: FinanceRecord)

    @Delete
    suspend fun delete(item: FinanceRecord)

    @Query("DELETE FROM finance_records")
    suspend fun clearAll()
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<QuranBookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: QuranBookmark)

    @Delete
    suspend fun delete(item: QuranBookmark)

    @Query("DELETE FROM quran_bookmarks")
    suspend fun clearAll()
}

@Dao
interface CalcHistoryDao {
    @Query("SELECT * FROM calc_history ORDER BY createdAt DESC LIMIT 50")
    fun observeAll(): Flow<List<CalcHistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CalcHistoryItem)

    @Query("DELETE FROM calc_history")
    suspend fun clearAll()
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_records ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<ActivityRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ActivityRecord): Long

    @Delete
    suspend fun delete(item: ActivityRecord)

    @Query("DELETE FROM activity_records")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habit_items ORDER BY createdAt ASC")
    fun observeAllHabits(): Flow<List<HabitItem>>

    @Query("SELECT * FROM habit_completions ORDER BY dateKey DESC")
    fun observeAllCompletions(): Flow<List<HabitCompletion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(item: HabitItem): Long

    @Update
    suspend fun updateHabit(item: HabitItem)

    @Delete
    suspend fun deleteHabit(item: HabitItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(item: HabitCompletion)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND dateKey = :dateKey")
    suspend fun deleteCompletion(habitId: Int, dateKey: String)

    @Query("DELETE FROM habit_completions")
    suspend fun clearAllCompletions()

    @Query("DELETE FROM habit_items")
    suspend fun clearAllHabits()
}

