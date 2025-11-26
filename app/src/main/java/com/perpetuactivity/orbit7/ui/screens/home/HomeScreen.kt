package com.perpetuactivity.orbit7.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.perpetuactivity.orbit7.data.model.ClockPosition
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.model.UserSettings
import com.perpetuactivity.orbit7.ui.AppViewModelProvider
import com.perpetuactivity.orbit7.ui.components.DailyCircleChart
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import com.perpetuactivity.orbit7.data.model.RoutineType
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onNavigateToSettings: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToAddRoutine: () -> Unit,
    onNavigateToEditRoutine: (Int) -> Unit
) {
    val todayRoutines by viewModel.todayRoutines.collectAsState()
    val userSettings by viewModel.userSettings.collectAsState()
    
    val now = LocalTime.now()
    val status = remember(now, userSettings, todayRoutines) {
        calculateStatus(now, userSettings, todayRoutines)
    }
    
    val nextEvent = remember(now, userSettings, todayRoutines) {
        getNextEvent(now, userSettings, todayRoutines)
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
                    .height(100.dp),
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
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Next Task Card
            if (nextEvent != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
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
                                text = "Next",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = nextEvent.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = nextEvent.startTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Clock Above Chart
            if (userSettings?.clockPosition == ClockPosition.ABOVE_CHART) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    DigitalClock(now)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Daily Circle Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                DailyCircleChart(
                    routines = todayRoutines,
                    userSettings = userSettings,
                    modifier = Modifier.size(250.dp)
                )
                
                // Digital Clock Overlay
                if (userSettings?.clockPosition == ClockPosition.OVERLAY_CENTER || userSettings?.clockPosition == null) {
                    DigitalClock(now)
                }
            }

            // Clock Below Chart
            if (userSettings?.clockPosition == ClockPosition.BELOW_CHART) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    DigitalClock(now)
                }
            }
            
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                LegendItem(color = Color(0xFF1A237E), label = "Sleep")
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(color = Color(0xFF4CAF50), label = "Routine")
                Spacer(modifier = Modifier.width(16.dp))
                LegendItem(color = Color(0xFFEEEEEE), label = "Free")
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                Button(onClick = onNavigateToAddRoutine) {
                    Text("Add Routine")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                        RoutineItem(
                            routine = routine, 
                            now = now,
                            is24Hour = userSettings?.is24HourFormat ?: true,
                            onClick = { onNavigateToEditRoutine(routine.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun RoutineItem(routine: Routine, now: LocalTime, is24Hour: Boolean, onClick: () -> Unit) {
    val isPast = now.isAfter(routine.endTime)
    val isCurrent = now.isAfter(routine.startTime) && now.isBefore(routine.endTime)
    
    val cardColor = if (isCurrent) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else if (isPast) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    val pattern = if (is24Hour) "HH:mm" else "hh:mm a"
    val formatter = DateTimeFormatter.ofPattern(pattern)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon based on type
                Icon(
                    imageVector = getIconForRoutineType(routine.type),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${routine.startTime.format(formatter)} - ${routine.endTime.format(formatter)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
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

fun getIconForRoutineType(type: RoutineType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        RoutineType.HOUSEWORK -> Icons.Default.Home
        RoutineType.SCHOOL -> Icons.Default.Info // Using Info as placeholder for School if School icon not available
        RoutineType.WORK -> Icons.Default.Person // Using Person as placeholder for Work
        RoutineType.OTHER -> Icons.Default.Star
    }
}

@Composable
fun DigitalClock(time: LocalTime, modifier: Modifier = Modifier) {
    Text(
        text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
        style = MaterialTheme.typography.displayMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

fun calculateStatus(now: LocalTime, settings: UserSettings?, routines: List<Routine>): String {
    if (settings == null) return "Loading..."
    
    val isSleeping = if (settings.bedTime.isAfter(settings.wakeUpTime)) {
        now.isAfter(settings.bedTime) && now.isBefore(settings.wakeUpTime)
    } else {
        now.isAfter(settings.bedTime) || now.isBefore(settings.wakeUpTime)
    }
    
    if (isSleeping) return "Sleeping"
    
    val currentRoutine = routines.find { 
        now.isAfter(it.startTime) && now.isBefore(it.endTime) 
    }
    
    if (currentRoutine != null) {
        return currentRoutine.title
    }
    
    return "Free Time"
}

data class EventInfo(val title: String, val startTime: LocalTime)

fun getNextEvent(now: LocalTime, settings: UserSettings?, routines: List<Routine>): EventInfo? {
    if (settings == null) return null
    
    val candidates = mutableListOf<EventInfo>()
    routines.forEach { candidates.add(EventInfo(it.title, it.startTime)) }
    candidates.add(EventInfo("Sleep", settings.bedTime))
    
    // Filter for events after now
    val futureEvents = candidates.filter { it.startTime.isAfter(now) }
    
    return if (futureEvents.isNotEmpty()) {
        futureEvents.minByOrNull { it.startTime }
    } else {
        // If no events left today, return the earliest event of the day (tomorrow)
        candidates.minByOrNull { it.startTime }
    }
}
