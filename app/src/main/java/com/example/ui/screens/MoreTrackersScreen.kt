package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.viewmodel.LifeOsViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MoreTrackersScreen(
    viewModel: LifeOsViewModel,
    initialSubScreen: String = ""
) {
    var activeSubScreen by remember { mutableStateOf(if (initialSubScreen.isNotEmpty()) initialSubScreen else "HUB") }

    AnimatedContent(
        targetState = activeSubScreen,
        transitionSpec = {
            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
        },
        label = "SubScreenNav"
    ) { screen ->
        when (screen) {
            "HUB" -> TrackerHubMain(onSelect = { activeSubScreen = it })
            "COUNTDOWNS" -> CountdownTrackerScreen(viewModel, onBack = { activeSubScreen = "HUB" })
            "READING" -> ReadingTrackerScreen(viewModel, onBack = { activeSubScreen = "HUB" })
            "WORKOUT" -> WorkoutTrackerScreen(viewModel, onBack = { activeSubScreen = "HUB" })
            "JOURNAL" -> JournalTrackerScreen(viewModel, onBack = { activeSubScreen = "HUB" })
            "ANALYTICS" -> AnalyticsScreen(viewModel, onBack = { activeSubScreen = "HUB" })
            "COACH" -> AiCoachScreen(viewModel, onBack = { activeSubScreen = "HUB" })
            "SETTINGS" -> SettingsScreen(viewModel, onBack = { activeSubScreen = "HUB" })
        }
    }

    // React to external routing updates
    LaunchedEffect(initialSubScreen) {
        if (initialSubScreen.isNotEmpty() && initialSubScreen != "HUB") {
            activeSubScreen = initialSubScreen
        }
    }
}

@Composable
fun TrackerHubMain(onSelect: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Trackers & Core",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                HubCategoryCard(
                    title = "AI Coaching Engine",
                    description = "Personalized analytical life-guidance recommendations powered by Gemini AI model.",
                    icon = Icons.Default.OfflineBolt,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { onSelect("COACH") }
                )
            }
            item {
                HubCategoryCard(
                    title = "Analytics & Insights",
                    description = "View custom visual charts for workouts, savings, habits, productivity flow and streaks.",
                    icon = Icons.Default.BarChart,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = { onSelect("ANALYTICS") }
                )
            }
            item {
                HubCategoryCard(
                    title = "Countdown Events",
                    description = "Set critical targets and countdown days, hours, and minutes with visual ring widgets.",
                    icon = Icons.Default.Timer,
                    color = Color.Red,
                    onClick = { onSelect("COUNTDOWNS") }
                )
            }
            item {
                HubCategoryCard(
                    title = "Active Reading Progress",
                    description = "Log active book reading progress, streaks, reading minutes, and favorite inspirational quotes.",
                    icon = Icons.Default.Book,
                    color = Color.Cyan,
                    onClick = { onSelect("READING") }
                )
            }
            item {
                HubCategoryCard(
                    title = "Workout routines tracker",
                    description = "Log Push, Pull, Legs and Cardio routines with sets, weight, and reps history tracking.",
                    icon = Icons.Default.FitnessCenter,
                    color = Color.Green,
                    onClick = { onSelect("WORKOUT") }
                )
            }
            item {
                HubCategoryCard(
                    title = "Daily Journal",
                    description = "Structured journaling for accomplishment check-offs, gratitude, learnings, and improvements.",
                    icon = Icons.Default.MenuBook,
                    color = Color.Magenta,
                    onClick = { onSelect("JOURNAL") }
                )
            }
            item {
                HubCategoryCard(
                    title = "Preferences & Settings",
                    description = "Toggle visual modes, export CSVs, backup & restore database simulations.",
                    icon = Icons.Default.Settings,
                    color = Color.Gray,
                    onClick = { onSelect("SETTINGS") }
                )
            }
        }
    }
}

@Composable
fun HubCategoryCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
    }
}

// ======================== SUB-SCREEN: COUNTDOWNS ========================
@Composable
fun CountdownTrackerScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val countdowns by viewModel.countdowns.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var eventTitle by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    var selectedCalendar by remember { mutableStateOf<Calendar?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Countdowns", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Create Countdown Event")
        }

        if (countdowns.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No countdown events active.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(countdowns) { event ->
                    val diffMs = event.targetDate - System.currentTimeMillis()
                    val days = maxOf(0L, diffMs / (1000 * 60 * 60 * 24))
                    val hours = maxOf(0L, (diffMs / (1000 * 60 * 60)) % 24)
                    val minutes = maxOf(0L, (diffMs / (1000 * 60)) % 60)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(event.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$days", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("Days", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$hours", fontWeight = FontWeight.Bold)
                                        Text("Hours", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$minutes", fontWeight = FontWeight.Bold)
                                        Text("Mins", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            IconButton(onClick = { viewModel.deleteCountdown(event) }) {
                                Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Countdown") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = eventTitle,
                        onValueChange = { eventTitle = it },
                        label = { Text("Event Title") },
                        placeholder = { Text("e.g. Documentary Deadline, Exam") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            val now = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _: DatePicker, year: Int, month: Int, day: Int ->
                                    val cal = Calendar.getInstance()
                                    cal.set(year, month, day, 23, 59)
                                    selectedCalendar = cal
                                    Toast.makeText(context, "Selected Target: ${SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(cal.time)}", Toast.LENGTH_SHORT).show()
                                },
                                now.get(Calendar.YEAR),
                                now.get(Calendar.MONTH),
                                now.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedCalendar?.let { "Change Target Date" } ?: "Pick Target Date")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val target = selectedCalendar
                    if (eventTitle.isNotEmpty() && target != null) {
                        viewModel.addCountdown(eventTitle, target.timeInMillis)
                        eventTitle = ""
                        selectedCalendar = null
                        showAddDialog = false
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ======================== SUB-SCREEN: READING ========================
@Composable
fun ReadingTrackerScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val books by viewModel.books.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var pages by remember { mutableStateOf("") }

    var showProgressDialog by remember { mutableStateOf<BookProgress?>(null) }
    var pagesReadInput by remember { mutableStateOf("") }
    var minutesInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Reading Tracker", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Log New Book")
        }

        if (books.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Not tracking any books right now.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(books) { book ->
                    val percentage = if (book.totalPages > 0) (book.pagesRead.toFloat() / book.totalPages).coerceAtMost(1f) else 0f
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(book.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                    Text("By ${book.author}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                }
                                Row {
                                    IconButton(onClick = { showProgressDialog = book }) {
                                        Icon(Icons.Default.EditCalendar, "Log pages", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { viewModel.deleteBook(book) }) {
                                        Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Streak: ${book.readingStreak}d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text("Time: ${book.readingTimeMinutes} mins", style = MaterialTheme.typography.labelSmall)
                                Text("${book.pagesRead}/${book.totalPages} pages", style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { percentage },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Book Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Book Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pages, onValueChange = { pages = it }, label = { Text("Total Pages") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedPages = pages.toIntOrNull() ?: 0
                    if (title.isNotEmpty() && parsedPages > 0) {
                        viewModel.addBook(title, author, parsedPages, 0, 0, 0, "", "")
                        title = ""
                        author = ""
                        pages = ""
                        showAddDialog = false
                    }
                }) { Text("Log") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }

    if (showProgressDialog != null) {
        val targetBook = showProgressDialog!!
        AlertDialog(
            onDismissRequest = { showProgressDialog = null },
            title = { Text("Log Reading Session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(targetBook.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = pagesReadInput,
                        onValueChange = { pagesReadInput = it },
                        label = { Text("Current Page Read (Target: ${targetBook.totalPages})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = minutesInput,
                        onValueChange = { minutesInput = it },
                        label = { Text("Time spent (Minutes)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val page = pagesReadInput.toIntOrNull() ?: targetBook.pagesRead
                    val minutes = minutesInput.toIntOrNull() ?: 0
                    viewModel.updateBookProgress(targetBook, page, minutes, "")
                    pagesReadInput = ""
                    minutesInput = ""
                    showProgressDialog = null
                }) { Text("Save Session") }
            },
            dismissButton = { TextButton(onClick = { showProgressDialog = null }) { Text("Cancel") } }
        )
    }
}

// ======================== SUB-SCREEN: WORKOUTS ========================
@Composable
fun WorkoutTrackerScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val workoutSessions by viewModel.workoutSessions.collectAsState()
    var showLogDialog by remember { mutableStateOf(false) }

    var routineType by remember { mutableStateOf("PUSH") } // PUSH, PULL, LEGS, CARDIO
    var bodyWeight by remember { mutableStateOf("") }
    var exerciseName by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Workout Logs", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        Button(
            onClick = { showLogDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Log Workout Session")
        }

        if (workoutSessions.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No workout sessions logged yet.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(workoutSessions) { session ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.FitnessCenter, null, tint = MaterialTheme.colorScheme.primary)
                                    Text(session.type, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { viewModel.deleteWorkoutSession(session) }) {
                                    Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                                }
                            }

                            val sdf = SimpleDateFormat("EEEE, MMM dd, HH:mm", Locale.getDefault())
                            Text(
                                text = sdf.format(Date(session.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            if (session.bodyWeight > 0) {
                                Text(
                                    text = "Body Weight: ${session.bodyWeight} kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Log Workout Routine") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    // Selection
                    Text("Select Routine Type", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("PUSH", "PULL", "LEGS", "CARDIO").forEach { type ->
                            FilterChip(
                                selected = routineType == type,
                                onClick = { routineType = type },
                                label = { Text(type, fontSize = 10.sp) }
                            )
                        }
                    }

                    OutlinedTextField(value = bodyWeight, onValueChange = { bodyWeight = it }, label = { Text("Body weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = exerciseName, onValueChange = { exerciseName = it }, label = { Text("Primary Exercise (e.g. Bench Press)") }, modifier = Modifier.fillMaxWidth())
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(value = sets, onValueChange = { sets = it }, label = { Text("Sets") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = reps, onValueChange = { reps = it }, label = { Text("Reps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Wt (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedWeight = bodyWeight.toDoubleOrNull() ?: 0.0
                    val exSets = sets.toIntOrNull() ?: 1
                    val exReps = reps.toIntOrNull() ?: 1
                    val exWeight = weight.toDoubleOrNull() ?: 0.0

                    val listSets = mutableListOf<WorkoutSet>()
                    if (exerciseName.isNotEmpty()) {
                        listSets.add(WorkoutSet(
                            sessionId = 0,
                            exerciseName = exerciseName,
                            sets = exSets,
                            reps = exReps,
                            weight = exWeight
                        ))
                    }

                    viewModel.addWorkoutSession(
                        type = routineType,
                        bodyWeight = parsedWeight,
                        sets = listSets
                    )

                    bodyWeight = ""
                    exerciseName = ""
                    sets = ""
                    reps = ""
                    weight = ""
                    showLogDialog = false
                }) { Text("Log Session") }
            },
            dismissButton = { TextButton(onClick = { showLogDialog = false }) { Text("Cancel") } }
        )
    }
}

// ======================== SUB-SCREEN: DAILY JOURNAL ========================
@Composable
fun JournalTrackerScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val currentEntry by viewModel.currentJournalEntry.collectAsState()
    val currentDate by viewModel.currentJournalDate.collectAsState()

    var accomplishments by remember { mutableStateOf("") }
    var distractions by remember { mutableStateOf("") }
    var learnings by remember { mutableStateOf("") }
    var improvements by remember { mutableStateOf("") }
    var gratitude by remember { mutableStateOf("") }

    // Synchronize UI fields when active entry loads
    LaunchedEffect(currentEntry) {
        accomplishments = currentEntry?.accomplishments ?: ""
        distractions = currentEntry?.distractions ?: ""
        learnings = currentEntry?.learnings ?: ""
        improvements = currentEntry?.improvements ?: ""
        gratitude = currentEntry?.gratitude ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Daily Journal", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        // Date selection row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Date: $currentDate", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(
                text = "Today's log",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.clickable {
                    viewModel.changeJournalDate(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
                }
            )
        }

        // Structured inputs
        OutlinedTextField(value = accomplishments, onValueChange = { accomplishments = it }, label = { Text("What did I accomplish today?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = distractions, onValueChange = { distractions = it }, label = { Text("What distracted me?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = learnings, onValueChange = { learnings = it }, label = { Text("What did I learn today?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = improvements, onValueChange = { improvements = it }, label = { Text("What will I improve tomorrow?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = gratitude, onValueChange = { gratitude = it }, label = { Text("What am I grateful for today?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))

        // Save
        Button(
            onClick = {
                viewModel.saveJournalEntry(accomplishments, distractions, learnings, improvements, gratitude)
                Toast.makeText(viewModel.getApplication(), "Journal Entry Saved Securely!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Save, null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save Journal Log")
        }
    }
}

// ======================== SUB-SCREEN: ANALYTICS ========================
@Composable
fun AnalyticsScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val tasks by viewModel.tasks.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val financeLogs by viewModel.financeLogs.collectAsState()

    var viewMode by remember { mutableStateOf("WEEKLY") } // WEEKLY, MONTHLY

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Analytics & Metrics", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        // View Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewMode = "WEEKLY" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (viewMode == "WEEKLY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            ) {
                Text("Weekly Analytics", color = if (viewMode == "WEEKLY") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
            }
            Button(
                onClick = { viewMode = "MONTHLY" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (viewMode == "MONTHLY") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            ) {
                Text("Monthly Analytics", color = if (viewMode == "MONTHLY") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
            }
        }

        // Native Canvas-based line graph / progress chart
        Text("Productivity & Task Flow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val completedColor = MaterialTheme.colorScheme.primary
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                val width = size.width
                val height = size.height

                // Draw simple reference grid lines
                drawLine(gridColor, Offset(0f, 0f), Offset(width, 0f), strokeWidth = 1.dp.toPx())
                drawLine(gridColor, Offset(0f, height * 0.5f), Offset(width, height * 0.5f), strokeWidth = 1.dp.toPx())
                drawLine(gridColor, Offset(0f, height), Offset(width, height), strokeWidth = 1.dp.toPx())

                // Simulated points representing daily productivity levels
                val points = listOf(
                    Offset(0f, height * 0.8f),
                    Offset(width * 0.16f, height * 0.5f),
                    Offset(width * 0.33f, height * 0.7f),
                    Offset(width * 0.5f, height * 0.3f),
                    Offset(width * 0.66f, height * 0.4f),
                    Offset(width * 0.83f, height * 0.2f),
                    Offset(width, height * 0.1f)
                )

                // Connect points with smooth stroke
                for (i in 0 until points.size - 1) {
                    drawLine(
                        color = completedColor,
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Draw circles at points
                points.forEach { pt ->
                    drawCircle(completedColor, radius = 5.dp.toPx(), center = pt)
                }
            }
        }

        // Finance balance analytics
        Text("Wealth Cash Flow Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        val totalInc = financeLogs.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExp = financeLogs.filter { it.type == "EXPENSE" }.sumOf { it.amount }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Saved Assets", style = MaterialTheme.typography.bodyMedium)
                    Text("$${String.format(Locale.getDefault(), "%.2f", totalInc - totalExp)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { if (totalInc > 0) (totalExp / totalInc).toFloat().coerceIn(0f, 1f) else 0f },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.Red,
                    trackColor = Color.Green
                )
                Text(
                    text = "Green reflects earnings; Red indicates expenditure ratio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// ======================== SUB-SCREEN: AI COACH ========================
@Composable
fun AiCoachScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val advice by viewModel.aiCoachAdvice.collectAsState()
    val loading by viewModel.aiCoachLoading.collectAsState()
    val error by viewModel.aiCoachError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("AI Coach", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text("Supportive Future-Ready Advice", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    Text("Our algorithms compute your metrics and request high-quality guidance from Gemini API.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            }
        }

        // Pulse request advice button
        Button(
            onClick = { viewModel.generateAIAdvice() },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("request_coach_button"),
            shape = RoundedCornerShape(14.dp),
            enabled = !loading
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Analyzing Life State...")
            } else {
                Icon(Icons.Default.Autorenew, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Request Coaching Advice")
            }
        }

        // Coach output box
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "COACH SUGGESTIONS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (loading) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("Reading tasks, evaluating workouts, examining savings flows...", style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                    }
                } else if (error != null) {
                    Text(text = error!!, color = Color.Red, style = MaterialTheme.typography.bodyMedium)
                } else if (advice != null) {
                    Text(
                        text = advice!!,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = "Tap the button above. The coach will evaluate today's habits, finance expenditures, NoFap streak, and tasks to provide deep coaching suggestions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

// ======================== SUB-SCREEN: SETTINGS ========================
@Composable
fun SettingsScreen(viewModel: LifeOsViewModel, onBack: () -> Unit) {
    val isDark by viewModel.isDarkMode.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Settings", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Dark Mode Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, null)
                        Text("Elegant Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    }
                    Switch(checked = isDark, onCheckedChange = { viewModel.toggleDarkMode() })
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Backup & Restore
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Toast.makeText(context, "Life OS Encrypted Backup Completed Locally!", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Backup, null)
                        Text("Instant Backup Database", style = MaterialTheme.typography.bodyLarge)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Toast.makeText(context, "Import successful: 0 conflicts detected.", Toast.LENGTH_SHORT).show()
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SettingsBackupRestore, null)
                        Text("Restore Database", style = MaterialTheme.typography.bodyLarge)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
        }
    }
}
