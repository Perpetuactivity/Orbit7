package com.perpetuactivity.orbit7.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
//import androidx.compose.material3.ExposedDropdownMenuBoxScope.menuAnchor
import androidx.compose.material3.ExposedDropdownMenuDefaults
//import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.perpetuactivity.orbit7.data.model.ClockPosition
import com.perpetuactivity.orbit7.ui.AppViewModelProvider
import com.perpetuactivity.orbit7.ui.screens.home.HomeViewModel
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory), // To get current settings
    onNavigateBack: () -> Unit
) {
    // Load current settings to initialize state
    val currentSettings by homeViewModel.userSettings.collectAsState()
    
    var wakeUpTime by remember { mutableStateOf(LocalTime.of(7, 0)) }
    var bedTime by remember { mutableStateOf(LocalTime.of(23, 0)) }
    var is24HourFormat by remember { mutableStateOf(true) }
    var clockPosition by remember { mutableStateOf(ClockPosition.OVERLAY_CENTER) }

    // Initialize state when settings are loaded
    LaunchedEffect(currentSettings) {
        currentSettings?.let {
            wakeUpTime = it.wakeUpTime
            bedTime = it.bedTime
            is24HourFormat = it.is24HourFormat
            clockPosition = it.clockPosition
        }
    }

    var expandedClockPos by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showWakeUpPicker by remember { mutableStateOf(false) }
    var showBedTimePicker by remember { mutableStateOf(false) }

    if (showWakeUpPicker) {
        TimePickerDialog(
            onDismissRequest = { showWakeUpPicker = false },
            initialTime = wakeUpTime,
            is24Hour = is24HourFormat,
            onConfirm = {
                wakeUpTime = it
                showWakeUpPicker = false
            }
        )
    }
    if (showBedTimePicker) {
        TimePickerDialog(
            onDismissRequest = { showBedTimePicker = false },
            initialTime = bedTime,
            is24Hour = is24HourFormat,
            onConfirm = {
                bedTime = it
                showBedTimePicker = false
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
            Text("User Settings", style = MaterialTheme.typography.headlineMedium)
            
            // 24h Format Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Use 24-hour format")
                Switch(
                    checked = is24HourFormat,
                    onCheckedChange = { is24HourFormat = it }
                )
            }

            // Clock Position Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedClockPos,
                onExpandedChange = { expandedClockPos = !expandedClockPos }
            ) {
                TextField(
                    value = when(clockPosition) {
                        ClockPosition.OVERLAY_CENTER -> "Center (Overlay)"
                        ClockPosition.ABOVE_CHART -> "Above Chart"
                        ClockPosition.BELOW_CHART -> "Below Chart"
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Digital Clock Position") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedClockPos) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedClockPos,
                    onDismissRequest = { expandedClockPos = false }
                ) {
                    ClockPosition.entries.forEach { pos ->
                        DropdownMenuItem(
                            text = { 
                                Text(when(pos) {
                                    ClockPosition.OVERLAY_CENTER -> "Center (Overlay)"
                                    ClockPosition.ABOVE_CHART -> "Above Chart"
                                    ClockPosition.BELOW_CHART -> "Below Chart"
                                }) 
                            },
                            onClick = {
                                clockPosition = pos
                                expandedClockPos = false
                            }
                        )
                    }
                }
            }

            TimeInputDisplay(
                label = "Wake Up Time",
                time = wakeUpTime,
                is24Hour = is24HourFormat,
                onClick = { showWakeUpPicker = true }
            )
            
            TimeInputDisplay(
                label = "Bed Time",
                time = bedTime,
                is24Hour = is24HourFormat,
                onClick = { showBedTimePicker = true }
            )

            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        try {
                            viewModel.saveUserSettings(wakeUpTime, bedTime, is24HourFormat, clockPosition)
                            snackbarHostState.showSnackbar("Settings saved")
                            onNavigateBack()
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("Error saving settings")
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
                    Text("Save Settings")
                }
            }



            Button(onClick = onNavigateBack) {
                Text("Back to Home")
            }
        }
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
        enabled = false, // Disable text input, but handle click via modifier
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
