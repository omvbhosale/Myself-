package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeOsDao {

    // --- Task Manager ---
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?


    // --- Habit Tracker ---
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId")
    fun getHabitLogs(habitId: Long): Flow<List<HabitLog>>

    @Query("SELECT * FROM habit_logs")
    fun getAllHabitLogs(): Flow<List<HabitLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLog)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND date = :date")
    suspend fun deleteHabitLog(habitId: Long, date: String)


    // --- NoFap Tracker ---
    @Query("SELECT * FROM nofap_state WHERE id = 1")
    fun getNoFapState(): Flow<NoFapState?>

    @Query("SELECT * FROM nofap_state WHERE id = 1")
    suspend fun getNoFapStateDirect(): NoFapState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNoFapState(state: NoFapState)

    @Query("SELECT * FROM nofap_urge_logs ORDER BY timestamp DESC")
    fun getNoFapUrgeLogs(): Flow<List<NoFapUrgeLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNoFapUrgeLog(log: NoFapUrgeLog)


    // --- Finance Tracker ---
    @Query("SELECT * FROM finance_logs ORDER BY date DESC")
    fun getAllFinanceLogs(): Flow<List<FinanceLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceLog(log: FinanceLog): Long

    @Delete
    suspend fun deleteFinanceLog(log: FinanceLog)


    // --- Countdown Tracker ---
    @Query("SELECT * FROM countdown_events ORDER BY targetDate ASC")
    fun getAllCountdowns(): Flow<List<CountdownEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountdown(event: CountdownEvent): Long

    @Delete
    suspend fun deleteCountdown(event: CountdownEvent)


    // --- Reading Tracker ---
    @Query("SELECT * FROM book_progress")
    fun getAllBooks(): Flow<List<BookProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookProgress): Long

    @Delete
    suspend fun deleteBook(book: BookProgress)


    // --- Workout Tracker ---
    @Query("SELECT * FROM workout_sessions ORDER BY timestamp DESC")
    fun getAllWorkoutSessions(): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId")
    fun getWorkoutSets(sessionId: Long): Flow<List<WorkoutSet>>

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId")
    suspend fun getWorkoutSetsDirect(sessionId: Long): List<WorkoutSet>

    @Query("SELECT * FROM workout_sets")
    fun getAllWorkoutSets(): Flow<List<WorkoutSet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(session: WorkoutSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSet(set: WorkoutSet)

    @Delete
    suspend fun deleteWorkoutSession(session: WorkoutSession)


    // --- Daily Journal ---
    @Query("SELECT * FROM journal_entries WHERE date = :date")
    fun getJournalEntry(date: String): Flow<JournalEntry?>

    @Query("SELECT * FROM journal_entries WHERE date = :date")
    suspend fun getJournalEntryDirect(date: String): JournalEntry?

    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllJournalEntries(): Flow<List<JournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntry)
}
