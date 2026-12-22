package com.example.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AgendaItem::class,
        TaskItem::class,
        NoteItem::class,
        JournalEntry::class,
        SavingsGoal::class,
        FinanceRecord::class,
        QuranBookmark::class,
        CalcHistoryItem::class,
        ActivityRecord::class,
        HabitItem::class,
        HabitCompletion::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun agendaDao(): AgendaDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun journalDao(): JournalDao
    abstract fun savingsDao(): SavingsDao
    abstract fun financeDao(): FinanceDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun calcHistoryDao(): CalcHistoryDao
    abstract fun activityDao(): ActivityDao
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `activity_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `sportType` TEXT NOT NULL,
                        `startedAtMillis` INTEGER NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        `distanceMeters` REAL NOT NULL,
                        `avgPaceSecPerKm` REAL NOT NULL,
                        `avgSpeedKmh` REAL NOT NULL,
                        `maxSpeedKmh` REAL NOT NULL,
                        `elevationGainMeters` REAL NOT NULL,
                        `caloriesBurned` INTEGER NOT NULL,
                        `routePointsJson` TEXT NOT NULL,
                        `splitsJson` TEXT NOT NULL,
                        `note` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `colorIndex` INTEGER NOT NULL,
                        `targetDaysPerWeek` INTEGER NOT NULL,
                        `timeLabel` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_completions` (
                        `habitId` INTEGER NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`habitId`, `dateKey`),
                        FOREIGN KEY(`habitId`) REFERENCES `habit_items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_habit_completions_habitId` ON `habit_completions` (`habitId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_habit_completions_dateKey` ON `habit_completions` (`dateKey`)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "harmoni_offline.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
