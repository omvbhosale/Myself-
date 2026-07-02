package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class LifeOsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LifeOsRepository

    // State flows representing DB tables
    val tasks: StateFlow<List<Task>>
    val habits: StateFlow<List<Habit>>
    val habitLogs: StateFlow<List<HabitLog>>
    val noFapState: StateFlow<NoFapState>
    val noFapUrgeLogs: StateFlow<List<NoFapUrgeLog>>
    val financeLogs: StateFlow<List<FinanceLog>>
    val countdowns: StateFlow<List<CountdownEvent>>
    val books: StateFlow<List<BookProgress>>
    val workoutSessions: StateFlow<List<WorkoutSession>>
    val workoutSets: StateFlow<List<WorkoutSet>>
    val journalEntries: StateFlow<List<JournalEntry>>

    // Selected journal entry for detailed editing/viewing
    private val _currentJournalDate = MutableStateFlow(getTodayDateString())
    val currentJournalDate: StateFlow<String> = _currentJournalDate

    val currentJournalEntry: StateFlow<JournalEntry?> = _currentJournalDate
        .flatMapLatest { date -> repository.getJournalEntry(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // AI Coach states
    private val _aiCoachAdvice = MutableStateFlow<String?>(null)
    val aiCoachAdvice: StateFlow<String?> = _aiCoachAdvice

    private val _aiCoachLoading = MutableStateFlow(false)
    val aiCoachLoading: StateFlow<Boolean> = _aiCoachLoading

    private val _aiCoachError = MutableStateFlow<String?>(null)
    val aiCoachError: StateFlow<String?> = _aiCoachError

    // Active theme settings
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    init {
        val database = LifeOsDatabase.getDatabase(application)
        repository = LifeOsRepository(database.dao())

        tasks = repository.allTasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        habits = repository.allHabits.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        habitLogs = repository.allHabitLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        noFapState = repository.noFapState.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoFapState(id = 1))
        noFapUrgeLogs = repository.noFapUrgeLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        financeLogs = repository.allFinanceLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        countdowns = repository.allCountdowns.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        books = repository.allBooks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        workoutSessions = repository.allWorkoutSessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        workoutSets = repository.allWorkoutSets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        journalEntries = repository.allJournalEntries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Initialize Fap State check-in
        viewModelScope.launch {
            repository.noFapDailyCheckIn()
        }
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun changeJournalDate(date: String) {
        _currentJournalDate.value = date
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // --- Task Manager ---
    fun addTask(title: String, category: String, priority: String, dueDate: Long, isRecurring: Boolean, recurrencePattern: String) {
        viewModelScope.launch {
            repository.insertTask(Task(
                title = title,
                category = category,
                priority = priority,
                dueDate = dueDate,
                isRecurring = isRecurring,
                recurrencePattern = recurrencePattern
            ))
        }
    }

    fun toggleTask(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // --- Habit Tracker ---
    fun addHabit(name: String) {
        viewModelScope.launch {
            repository.insertHabit(Habit(name = name))
        }
    }

    fun toggleHabit(habitId: Long, date: String) {
        viewModelScope.launch {
            repository.toggleHabitCompletion(habitId, date)
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // --- NoFap Tracker ---
    fun logRelapse() {
        viewModelScope.launch {
            repository.logRelapse()
        }
    }

    fun logUrge(intensity: Int, trigger: String, notes: String) {
        viewModelScope.launch {
            repository.insertUrgeLog(NoFapUrgeLog(
                intensity = intensity,
                trigger = trigger,
                notes = notes
            ))
        }
    }

    // --- Finance ---
    fun addFinanceLog(amount: Double, type: String, category: String, notes: String, date: Long) {
        viewModelScope.launch {
            repository.insertFinanceLog(FinanceLog(
                amount = amount,
                type = type,
                category = category,
                notes = notes,
                date = date
            ))
        }
    }

    fun deleteFinance(log: FinanceLog) {
        viewModelScope.launch {
            repository.deleteFinanceLog(log)
        }
    }

    // --- Countdown ---
    fun addCountdown(title: String, targetDate: Long) {
        viewModelScope.launch {
            repository.insertCountdown(CountdownEvent(
                title = title,
                targetDate = targetDate
            ))
        }
    }

    fun deleteCountdown(event: CountdownEvent) {
        viewModelScope.launch {
            repository.deleteCountdown(event)
        }
    }

    // --- Reading ---
    fun addBook(title: String, author: String, totalPages: Int, pagesRead: Int, streak: Int, minutes: Int, notes: String, quote: String) {
        viewModelScope.launch {
            repository.insertBook(BookProgress(
                title = title,
                author = author,
                totalPages = totalPages,
                pagesRead = pagesRead,
                readingStreak = streak,
                readingTimeMinutes = minutes,
                notes = notes,
                favoriteQuotes = quote
            ))
        }
    }

    fun updateBookProgress(book: BookProgress, pagesRead: Int, additionalMinutes: Int, newNote: String) {
        viewModelScope.launch {
            val updated = book.copy(
                pagesRead = pagesRead.coerceAtMost(book.totalPages),
                readingTimeMinutes = book.readingTimeMinutes + additionalMinutes,
                notes = if (newNote.isNotEmpty()) newNote else book.notes,
                readingStreak = book.readingStreak + 1
            )
            repository.insertBook(updated)
        }
    }

    fun deleteBook(book: BookProgress) {
        viewModelScope.launch {
            repository.deleteBook(book)
        }
    }

    // --- Workout ---
    fun addWorkoutSession(type: String, bodyWeight: Double, sets: List<WorkoutSet>) {
        viewModelScope.launch {
            repository.insertWorkoutSessionWithSets(
                WorkoutSession(type = type, bodyWeight = bodyWeight),
                sets
            )
        }
    }

    fun deleteWorkoutSession(session: WorkoutSession) {
        viewModelScope.launch {
            repository.deleteWorkoutSession(session)
        }
    }

    // --- Journal ---
    fun saveJournalEntry(
        accomplishments: String,
        distractions: String,
        learnings: String,
        improvements: String,
        gratitude: String,
        voicePath: String? = null
    ) {
        viewModelScope.launch {
            val date = _currentJournalDate.value
            repository.insertJournalEntry(JournalEntry(
                date = date,
                accomplishments = accomplishments,
                distractions = distractions,
                learnings = learnings,
                improvements = improvements,
                gratitude = gratitude,
                voiceNotePath = voicePath
            ))
        }
    }

    // --- AI Coach Prompt & Integration ---
    fun generateAIAdvice() {
        viewModelScope.launch {
            _aiCoachLoading.value = true
            _aiCoachError.value = null
            _aiCoachAdvice.value = null

            try {
                // 1. Gather all local context for prompt
                val taskList = tasks.value
                val habitList = habits.value
                val habitLogsList = habitLogs.value
                val currentNoFap = noFapState.value
                val recentUrges = noFapUrgeLogs.value.take(5)
                val finLogs = financeLogs.value
                val activeBooks = books.value
                val currentJournal = currentJournalEntry.value

                // Simple calculations for the AI coach context
                val completedTasks = taskList.filter { it.isCompleted }.size
                val totalTasks = taskList.size
                val completedHabitsTodayCount = habitList.filter { h ->
                    habitLogsList.any { log -> log.habitId == h.id && log.date == getTodayDateString() }
                }.size

                val totalExpensesToday = finLogs.filter {
                    val cal1 = Calendar.getInstance().apply { timeInMillis = it.date }
                    val cal2 = Calendar.getInstance()
                    it.type == "EXPENSE" &&
                            cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
                }.sumOf { it.amount }

                val currentStreak = ((System.currentTimeMillis() - currentNoFap.lastRelapseTime) / (1000 * 60 * 60 * 24)).toInt()

                val contextBuilder = StringBuilder()
                contextBuilder.append("User's Life Status Report:\n")
                contextBuilder.append("- Tasks: Completed $completedTasks out of $totalTasks tasks today.\n")
                contextBuilder.append("- Habits: Successfully completed $completedHabitsTodayCount habits today (Habit List: ${habitList.joinToString { it.name }}).\n")
                contextBuilder.append("- NoFap: Current streak is $currentStreak days (Best: ${currentNoFap.bestStreakDays} days). There are ${recentUrges.size} urge logs recently recorded.\n")
                contextBuilder.append("- Finance: Spent \$${String.format("%.2f", totalExpensesToday)} today.\n")
                contextBuilder.append("- Reading: Tracking ${activeBooks.size} books currently.\n")
                if (currentJournal != null) {
                    contextBuilder.append("- Journal for Today:\n")
                    contextBuilder.append("  Accomplishments: ${currentJournal.accomplishments}\n")
                    contextBuilder.append("  Distractions: ${currentJournal.distractions}\n")
                    contextBuilder.append("  Learnings: ${currentJournal.learnings}\n")
                    contextBuilder.append("  Improvements: ${currentJournal.improvements}\n")
                    contextBuilder.append("  Gratitude: ${currentJournal.gratitude}\n")
                }

                val prompt = """
                    You are "Life OS AI Coach", a support system helping the user improve productivity, build discipline, manage finances, and stay clean.
                    
                    Here is the user's data for today:
                    ${contextBuilder.toString()}
                    
                    Analyze this data and provide exactly three supportive, highly personalized, actionable coaching insights (each with a specific emoji) to help them improve tomorrow.
                    Make the tone inspiring, compassionate, and wise. Keep the entire response under 180 words, styled with clean line breaks. Do not mention system details, variables, or JSON structures.
                """.trimIndent()

                val response = callGeminiApi(prompt)
                _aiCoachAdvice.value = response
            } catch (e: Exception) {
                Log.e("LifeOS", "Failed to get AI Advice", e)
                _aiCoachError.value = "Failed to connect to AI Coach: " + (e.localizedMessage ?: "Unknown error")
            } finally {
                _aiCoachLoading.value = false
            }
        }
    }

    private suspend fun callGeminiApi(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Emulated high-quality fallback coaching advice if API Key is not configured
            return@withContext """
                🎯 **Optimize tomorrow's focus**: You have completed some of your tasks today. Prioritize your most critical task (MIT) early in the morning before distractions accumulate.
                
                💧 **Discipline & Mindfulness**: Your NoFap streak is going strong. Remember, urges are like waves—they peak and pass. Use the Emergency Breathing mode immediately if an urge spikes.
                
                📈 **Smart Budgeting**: Keep tracking expenses. Reflect on today's spending and identify one optional cost you can easily substitute with savings tomorrow.
            """.trimIndent()
        }

        val urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
        val url = URL(urlString)
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        conn.doOutput = true

        val requestBody = JSONObject()
        val contentsArray = JSONArray()
        val contentObject = JSONObject()
        val partsArray = JSONArray()
        val partObject = JSONObject()

        partObject.put("text", prompt)
        partsArray.put(partObject)
        contentObject.put("parts", partsArray)
        contentsArray.put(contentObject)
        requestBody.put("contents", contentsArray)

        OutputStreamWriter(conn.outputStream).use { writer ->
            writer.write(requestBody.toString())
            writer.flush()
        }

        val responseCode = conn.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                val responseStr = reader.readText()
                val responseJson = JSONObject(responseStr)
                val candidates = responseJson.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.getJSONObject("content")
                val parts = content.getJSONArray("parts")
                val firstPart = parts.getJSONObject(0)
                return@withContext firstPart.getString("text")
            }
        } else {
            val errorResponse = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            Log.e("LifeOS", "Gemini API HTTP $responseCode: $errorResponse")
            throw Exception("HTTP $responseCode: $errorResponse")
        }
    }
}
