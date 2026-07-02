package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LifeOsRepository(private val dao: LifeOsDao) {

    // --- Task Operations ---
    val allTasks: Flow<List<Task>> = dao.getAllTasks()

    suspend fun insertTask(task: Task) = dao.insertTask(task)

    suspend fun deleteTask(task: Task) = dao.deleteTask(task)

    suspend fun toggleTaskCompletion(task: Task) {
        val updated = task.copy(isCompleted = !task.isCompleted)
        dao.insertTask(updated)
    }


    // --- Habit Operations ---
    val allHabits: Flow<List<Habit>> = dao.getAllHabits()
    val allHabitLogs: Flow<List<HabitLog>> = dao.getAllHabitLogs()

    suspend fun insertHabit(habit: Habit) = dao.insertHabit(habit)

    suspend fun deleteHabit(habit: Habit) = dao.deleteHabit(habit)

    suspend fun toggleHabitCompletion(habitId: Long, date: String) {
        // Check if log already exists
        val currentLogs = dao.getAllHabitLogs().firstOrNull() ?: emptyList()
        val exists = currentLogs.any { it.habitId == habitId && it.date == date }
        if (exists) {
            dao.deleteHabitLog(habitId, date)
        } else {
            dao.insertHabitLog(HabitLog(habitId, date))
        }
        recalculateHabitStreak(habitId)
    }

    private suspend fun recalculateHabitStreak(habitId: Long) {
        val habitsList = dao.getAllHabits().firstOrNull() ?: return
        val habit = habitsList.find { it.id == habitId } ?: return
        val logs = dao.getHabitLogs(habitId).firstOrNull()?.map { it.date }?.toSet() ?: emptySet()

        if (logs.isEmpty()) {
            dao.insertHabit(habit.copy(dailyStreak = 0, totalCompletions = 0))
            return
        }

        // Calculate current streak walking back from today or yesterday
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        val todayStr = sdf.format(cal.time)
        
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = sdf.format(cal.time)

        var streak = 0
        val checkCal = Calendar.getInstance()
        
        // If completed today or yesterday, streak is active
        val hasCompletedRecently = logs.contains(todayStr) || logs.contains(yesterdayStr)
        if (hasCompletedRecently) {
            if (logs.contains(todayStr)) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                // completed yesterday but not today yet
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            }
            
            while (true) {
                val dateStr = sdf.format(checkCal.time)
                if (logs.contains(dateStr)) {
                    streak++
                    checkCal.add(Calendar.DAY_OF_YEAR, -1)
                } else {
                    break
                }
            }
        }

        val totalCompletions = logs.size
        val bestStreak = maxOf(habit.bestStreak, streak)

        dao.insertHabit(habit.copy(
            dailyStreak = streak,
            bestStreak = bestStreak,
            totalCompletions = totalCompletions
        ))
    }


    // --- NoFap Operations ---
    val noFapState: Flow<NoFapState> = dao.getNoFapState().map { state ->
        state ?: NoFapState(id = 1).also { dao.insertNoFapState(it) }
    }

    val noFapUrgeLogs: Flow<List<NoFapUrgeLog>> = dao.getNoFapUrgeLogs()

    suspend fun getNoFapStateDirect(): NoFapState {
        return dao.getNoFapStateDirect() ?: NoFapState(id = 1).also { dao.insertNoFapState(it) }
    }

    suspend fun logRelapse() {
        val currentState = getNoFapStateDirect()
        val now = System.currentTimeMillis()
        
        // Calculate streak before resetting
        val diffMs = now - currentState.lastRelapseTime
        val streakDays = (diffMs / (1000 * 60 * 60 * 24)).toInt()
        val newBest = maxOf(currentState.bestStreakDays, streakDays)

        val updated = currentState.copy(
            lastRelapseTime = now,
            relapseCount = currentState.relapseCount + 1,
            bestStreakDays = newBest
        )
        dao.insertNoFapState(updated)
    }

    suspend fun noFapDailyCheckIn() {
        val currentState = getNoFapStateDirect()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())

        if (currentState.lastCheckInDate != todayStr) {
            val updated = currentState.copy(
                dailyCheckInCount = currentState.dailyCheckInCount + 1,
                lastCheckInDate = todayStr
            )
            dao.insertNoFapState(updated)
        }
    }

    suspend fun insertUrgeLog(log: NoFapUrgeLog) = dao.insertNoFapUrgeLog(log)


    // --- Finance Operations ---
    val allFinanceLogs: Flow<List<FinanceLog>> = dao.getAllFinanceLogs()

    suspend fun insertFinanceLog(log: FinanceLog) = dao.insertFinanceLog(log)

    suspend fun deleteFinanceLog(log: FinanceLog) = dao.deleteFinanceLog(log)


    // --- Countdown Operations ---
    val allCountdowns: Flow<List<CountdownEvent>> = dao.getAllCountdowns()

    suspend fun insertCountdown(event: CountdownEvent) = dao.insertCountdown(event)

    suspend fun deleteCountdown(event: CountdownEvent) = dao.deleteCountdown(event)


    // --- Reading Operations ---
    val allBooks: Flow<List<BookProgress>> = dao.getAllBooks()

    suspend fun insertBook(book: BookProgress) = dao.insertBook(book)

    suspend fun deleteBook(book: BookProgress) = dao.deleteBook(book)


    // --- Workout Operations ---
    val allWorkoutSessions: Flow<List<WorkoutSession>> = dao.getAllWorkoutSessions()
    val allWorkoutSets: Flow<List<WorkoutSet>> = dao.getAllWorkoutSets()

    suspend fun insertWorkoutSessionWithSets(session: WorkoutSession, sets: List<WorkoutSet>) {
        val sessionId = dao.insertWorkoutSession(session)
        sets.forEach { set ->
            dao.insertWorkoutSet(set.copy(sessionId = sessionId))
        }
    }

    suspend fun deleteWorkoutSession(session: WorkoutSession) = dao.deleteWorkoutSession(session)


    // --- Journal Operations ---
    val allJournalEntries: Flow<List<JournalEntry>> = dao.getAllJournalEntries()

    fun getJournalEntry(date: String): Flow<JournalEntry?> = dao.getJournalEntry(date)

    suspend fun getJournalEntryDirect(date: String): JournalEntry? = dao.getJournalEntryDirect(date)

    suspend fun insertJournalEntry(entry: JournalEntry) = dao.insertJournalEntry(entry)
}
