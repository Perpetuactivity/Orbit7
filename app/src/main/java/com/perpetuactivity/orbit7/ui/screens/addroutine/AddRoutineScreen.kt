package com.perpetuactivity.orbit7.ui.screens.addroutine

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.perpetuactivity.orbit7.data.model.RoutineType
import com.perpetuactivity.orbit7.ui.AppViewModelProvider
import com.perpetuactivity.orbit7.ui.screens.home.HomeViewModel
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.LaunchedEffect
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoutineScreen(
    viewModel: AddRoutineViewModel = viewModel(factory = AppViewModelProvider.Factory),
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory), // To get is24HourFormat
    routineId: Int? = null,
    onNavigateBack: () -> Unit
) {
    val currentSettings by homeViewModel.userSettings.collectAsState()
    val is24HourFormat = currentSettings?.is24HourFormat ?: true

    var routineTitle by remember { mutableStateOf("") }
    var routineDay by remember { mutableStateOf(DayOfWeek.MONDAY) }
    var routineStart by remember { mutableStateOf(LocalTime.of(9, 0)) }
    var routineEnd by remember { mutableStateOf(LocalTime.of(10, 0)) }
    var routineType by remember { mutableStateOf(RoutineType.OTHER) }
    var expandedDay by remember { mutableStateOf(false) }
    var expandedType by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    
    // Load routine if editing
    if (routineId != null && routineId != -1) {
        val routineFlow = remember(routineId) { viewModel.getRoutine(routineId) }
        val routine by routineFlow.collectAsState(initial = null)
        
        LaunchedEffect(routine) {
            routine?.let {
                routineTitle = it.title
                routineDay = it.dayOfWeek
                routineStart = it.startTime
                routineEnd = it.endTime
                routineType = it.type
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showRoutineStartPicker by remember { mutableStateOf(false) }
    var showRoutineEndPicker by remember { mutableStateOf(false) }

    if (showRoutineStartPicker) {
        TimePickerDialog(
            onDismissRequest = { showRoutineStartPicker = false },
            initialTime = routineStart,
            is24Hour = is24HourFormat,
            onConfirm = {
                routineStart = it
                showRoutineStartPicker = false
            }
        )
    }
    if (showRoutineEndPicker) {
        TimePickerDialog(
            onDismissRequest = { showRoutineEndPicker = false },
            initialTime = routineEnd,
            is24Hour = is24HourFormat,
            onConfirm = {
                routineEnd = it
                showRoutineEndPicker = false
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (routineId != null && routineId != -1) "Edit Routine" else "Add Routine",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = routineTitle,
                onValueChange = { routineTitle = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            // Day of Week Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedDay,
                onExpandedChange = { expandedDay = !expandedDay }
            ) {
                TextField(
                    value = routineDay.name,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDay) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedDay,
                    onDismissRequest = { expandedDay = false }
                ) {
                    DayOfWeek.values().forEach { day ->
                        DropdownMenuItem(
                            text = { Text(day.name) },
                            onClick = {
                                routineDay = day
                                expandedDay = false
                            }
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                TimeInputDisplay(
                    label = "Start",
                    time = routineStart,
                    is24Hour = is24HourFormat,
                    onClick = { showRoutineStartPicker = true },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TimeInputDisplay(
                    label = "End",
                    time = routineEnd,
                    is24Hour = is24HourFormat,
                    onClick = { showRoutineEndPicker = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Type Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedType,
                onExpandedChange = { expandedType = !expandedType }
            ) {
                TextField(
                    value = routineType.name,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedType,
                    onDismissRequest = { expandedType = false }
                ) {
                    RoutineType.values().forEach { type ->
                        DropdownMenuItem(
                            text = { 
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = getIconForRoutineType(type),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(type.name) 
                                }
                            },
                            onClick = {
                                routineType = type
                                expandedType = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        try {
                            if (routineId != null && routineId != -1) {
                                viewModel.updateRoutine(
                                    id = routineId,
                                    title = routineTitle,
                                    dayOfWeek = routineDay,
                                    startTime = routineStart,
                                    endTime = routineEnd,
                                    type = routineType
                                )
                                snackbarHostState.showSnackbar("Routine updated")
                            } else {
                                viewModel.addRoutine(
                                    title = routineTitle,
                                    dayOfWeek = routineDay,
                                    startTime = routineStart,
                                    endTime = routineEnd,
                                    type = routineType
                                )
                                snackbarHostState.showSnackbar("Routine added")
                            }
                            onNavigateBack() 
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("Error saving routine")
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (routineId != null && routineId != -1) "Update Routine" else "Add Routine")
                }
            }

            Button(onClick = onNavigateBack) {
                Text("Back")
            }
        }
    }
}

fun getIconForRoutineType(type: RoutineType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        RoutineType.HOUSEWORK -> Icons.Default.Home
        RoutineType.SCHOOL -> Icons.Default.Info
        RoutineType.WORK -> Icons.Default.Person
        RoutineType.OTHER -> Icons.Default.Star
    }
}

@Composable
fun TimeInputDisplay(
    label: String,
    time: LocalTime,
    is24Hour: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pattern = if (is24Hour) "HH:mm" else "hh:mm a"
    val formatter = DateTimeFormatter.ofPattern(pattern)
    OutlinedTextField(
        value = time.format(formatter),
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        enabled = false,
        colors = OutlinedTextFieldDefaults.colors(
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledBorderColor = MaterialTheme.colorScheme.outline,
            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier
            .clickable { onClick() }
            .fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    initialTime: LocalTime,
    is24Hour: Boolean,
    onConfirm: (LocalTime) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = is24Hour
    )

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = {
                onConfirm(LocalTime.of(timePickerState.hour, timePickerState.minute))
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        },
        text = {
            TimePicker(state = timePickerState)
        }
    )
}
