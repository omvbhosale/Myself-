package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Task::class,
        Habit::class,
        HabitLog::class,
        NoFapState::class,
        NoFapUrgeLog::class,
        FinanceLog::class,
        CountdownEvent::class,
        BookProgress::class,
        WorkoutSession::class,
        WorkoutSet::class,
        JournalEntry::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LifeOsDatabase : RoomDatabase() {
    abstract fun dao(): LifeOsDao

    companion object {
        @Volatile
        private var INSTANCE: LifeOsDatabase? = null

        fun getDatabase(context: Context): LifeOsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LifeOsDatabase::class.java,
                    "life_os_database"
                )
                .fallbackToDestructiveMigration() // safe for local dev prototypes
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
