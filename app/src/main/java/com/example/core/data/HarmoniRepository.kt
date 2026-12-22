package com.example.core.data

import kotlinx.coroutines.flow.Flow

class HarmoniRepository(private val db: AppDatabase) {
    val agenda: Flow<List<AgendaItem>> = db.agendaDao().observeAll()
    val tasks: Flow<List<TaskItem>> = db.taskDao().observeAll()
    val notes: Flow<List<NoteItem>> = db.noteDao().observeAll()
    val journals: Flow<List<JournalEntry>> = db.journalDao().observeAll()
    val savings: Flow<List<SavingsGoal>> = db.savingsDao().observeAll()
    val finances: Flow<List<FinanceRecord>> = db.financeDao().observeAll()
    val bookmarks: Flow<List<QuranBookmark>> = db.bookmarkDao().observeAll()
    val calcHistory: Flow<List<CalcHistoryItem>> = db.calcHistoryDao().observeAll()
    val activities: Flow<List<ActivityRecord>> = db.activityDao().observeAll()
    val habits: Flow<List<HabitItem>> = db.habitDao().observeAllHabits()
    val habitCompletions: Flow<List<HabitCompletion>> = db.habitDao().observeAllCompletions()

    suspend fun saveAgenda(item: AgendaItem): Long = db.agendaDao().insert(item)
    suspend fun updateAgenda(item: AgendaItem) = db.agendaDao().update(item)
    suspend fun deleteAgenda(item: AgendaItem) = db.agendaDao().delete(item)

    suspend fun saveTask(item: TaskItem): Long = db.taskDao().insert(item)
    suspend fun updateTask(item: TaskItem) = db.taskDao().update(item)
    suspend fun deleteTask(item: TaskItem) = db.taskDao().delete(item)

    suspend fun saveNote(item: NoteItem): Long = db.noteDao().insert(item)
    suspend fun updateNote(item: NoteItem) = db.noteDao().update(item)
    suspend fun deleteNote(item: NoteItem) = db.noteDao().delete(item)

    suspend fun saveJournal(item: JournalEntry): Long = db.journalDao().insert(item)
    suspend fun deleteJournal(item: JournalEntry) = db.journalDao().delete(item)

    suspend fun saveSavings(item: SavingsGoal): Long = db.savingsDao().insert(item)
    suspend fun updateSavings(item: SavingsGoal) = db.savingsDao().update(item)
    suspend fun deleteSavings(item: SavingsGoal) = db.savingsDao().delete(item)

    suspend fun saveFinance(item: FinanceRecord): Long = db.financeDao().insert(item)
    suspend fun deleteFinance(item: FinanceRecord) = db.financeDao().delete(item)

    suspend fun toggleBookmark(surahNumber: Int, surahName: String, ayahNumber: Int, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            db.bookmarkDao().delete(QuranBookmark(surahNumber, surahName, ayahNumber))
        } else {
            db.bookmarkDao().insert(QuranBookmark(surahNumber, surahName, ayahNumber))
        }
    }

    suspend fun addCalcHistory(expression: String, result: String) {
        db.calcHistoryDao().insert(CalcHistoryItem(expression = expression, result = result))
    }

    suspend fun clearCalcHistory() = db.calcHistoryDao().clearAll()

    suspend fun saveActivity(item: ActivityRecord): Long = db.activityDao().insert(item)
    suspend fun deleteActivity(item: ActivityRecord) = db.activityDao().delete(item)

    suspend fun saveHabit(item: HabitItem): Long = db.habitDao().insertHabit(item)
    suspend fun updateHabit(item: HabitItem) = db.habitDao().updateHabit(item)
    suspend fun deleteHabit(item: HabitItem) = db.habitDao().deleteHabit(item)
    suspend fun setHabitCompleted(habitId: Int, dateKey: String, completed: Boolean) {
        if (completed) {
            db.habitDao().insertCompletion(HabitCompletion(habitId = habitId, dateKey = dateKey))
        } else {
            db.habitDao().deleteCompletion(habitId = habitId, dateKey = dateKey)
        }
    }

    suspend fun clearAllUserData() {
        db.agendaDao().clearAll()
        db.taskDao().clearAll()
        db.noteDao().clearAll()
        db.journalDao().clearAll()
        db.savingsDao().clearAll()
        db.financeDao().clearAll()
        db.bookmarkDao().clearAll()
        db.calcHistoryDao().clearAll()
        db.activityDao().clearAll()
        db.habitDao().clearAllCompletions()
        db.habitDao().clearAllHabits()
    }
}
