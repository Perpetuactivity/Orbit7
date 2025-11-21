package com.perpetuactivity.orbit7.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.model.UserSettings
import com.perpetuactivity.orbit7.ui.AppViewModelProvider
import java.time.LocalTime

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onNavigateToSettings: () -> Unit,
    onNavigateToSchedule: () -> Unit
) {
    val todayRoutines by viewModel.todayRoutines.collectAsState()
    val userSettings by viewModel.userSettings.collectAsState()
    
    val now = LocalTime.now()
    val status = remember(now, userSettings, todayRoutines) {
        calculateStatus(now, userSettings, todayRoutines)
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Current Status",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = status,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = onNavigateToSettings) {
                    Text("Settings")
                }
                Button(onClick = onNavigateToSchedule) {
                    Text("Schedule")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Today's Routines",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (todayRoutines.isEmpty()) {
                    item {
                        Text("No routines for today.")
                    }
                } else {
                    items(todayRoutines.sortedBy { it.startTime }) { routine ->
                        RoutineItem(routine = routine, now = now)
                    }
                }
            }
        }
    }
}

@Composable
fun RoutineItem(routine: Routine, now: LocalTime) {
    val isPast = now.isAfter(routine.endTime)
    val isCurrent = now.isAfter(routine.startTime) && now.isBefore(routine.endTime)
    
    val cardColor = if (isCurrent) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else if (isPast) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = routine.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${routine.startTime} - ${routine.endTime}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (isCurrent) {
                Text(
                    text = "NOW",
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun calculateStatus(now: LocalTime, settings: UserSettings?, routines: List<Routine>): String {
    if (settings == null) return "Loading..."
    
    // Check sleep time
    // Handle midnight crossing logic if needed, but for simplicity:
    // If bedTime < wakeUpTime (e.g. 23:00 to 07:00), then sleeping if now >= 23:00 OR now < 07:00
    // If bedTime > wakeUpTime (unlikely for sleep), then sleeping if now >= bedTime AND now < wakeUpTime
    
    val isSleeping = if (settings.bedTime.isAfter(settings.wakeUpTime)) {
        // e.g. Sleep 13:00, Wake 15:00 (Siesta?)
        now.isAfter(settings.bedTime) && now.isBefore(settings.wakeUpTime)
    } else {
        // Normal case: Sleep 23:00, Wake 07:00
        now.isAfter(settings.bedTime) || now.isBefore(settings.wakeUpTime)
    }
    
    if (isSleeping) return "Sleeping"
    
    // Check routines
    val currentRoutine = routines.find { 
        now.isAfter(it.startTime) && now.isBefore(it.endTime) 
    }
    
    if (currentRoutine != null) {
        return currentRoutine.title
    }
    
    return "Free Time"
}
