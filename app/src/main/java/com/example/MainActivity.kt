package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.screens.*
import com.example.ui.theme.LifeOSTheme
import com.example.viewmodel.LifeOsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: LifeOsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDark by viewModel.isDarkMode.collectAsState()
            LifeOSTheme(darkTheme = isDark) {
                var selectedTab by remember { mutableStateOf(0) }
                var initialMoreSubScreen by remember { mutableStateOf("") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 0) Icons.Default.Home else Icons.Outlined.Home,
                                        contentDescription = "Home",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text("Home") },
                                modifier = Modifier.testTag("nav_home_tab")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 1) Icons.Default.Task else Icons.Outlined.Task,
                                        contentDescription = "Tasks",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text("Tasks") },
                                modifier = Modifier.testTag("nav_tasks_tab")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 2) Icons.Default.OfflineBolt else Icons.Outlined.OfflineBolt,
                                        contentDescription = "Habits",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text("Habits") },
                                modifier = Modifier.testTag("nav_habits_tab")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 3) Icons.Default.Payments else Icons.Outlined.Payments,
                                        contentDescription = "Wealth",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text("Wealth") },
                                modifier = Modifier.testTag("nav_wealth_tab")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 4,
                                onClick = {
                                    initialMoreSubScreen = "HUB"
                                    selectedTab = 4
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 4) Icons.Default.MenuBook else Icons.Outlined.MenuBook,
                                        contentDescription = "More",
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text("More") },
                                modifier = Modifier.testTag("nav_more_tab")
                            )
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (selectedTab) {
                            0 -> DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToTab = { tabIndex ->
                                    selectedTab = tabIndex
                                },
                                onNavigateToMore = { subScreen ->
                                    initialMoreSubScreen = subScreen
                                    selectedTab = 4
                                }
                            )
                            1 -> TaskManagerScreen(viewModel = viewModel)
                            2 -> HabitsScreen(viewModel = viewModel)
                            3 -> FinanceScreen(viewModel = viewModel)
                            4 -> MoreTrackersScreen(
                                viewModel = viewModel,
                                initialSubScreen = initialMoreSubScreen
                            )
                        }
                    }
                }
            }
        }
    }
}
