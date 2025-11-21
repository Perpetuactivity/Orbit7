package com.perpetuactivity.orbit7.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.perpetuactivity.orbit7.data.model.RoutineType
import com.perpetuactivity.orbit7.ui.AppViewModelProvider
import java.time.DayOfWeek
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
    onNavigateBack: () -> Unit
) {
    var wakeUpTimeStr by remember { mutableStateOf("07:00") }
    var bedTimeStr by remember { mutableStateOf("23:00") }

    var routineTitle by remember { mutableStateOf("") }
    var routineDay by remember { mutableStateOf(DayOfWeek.MONDAY) }
    var routineStart by remember { mutableStateOf("09:00") }
    var routineEnd by remember { mutableStateOf("10:00") }
    var routineType by remember { mutableStateOf(RoutineType.OTHER) }
    var expandedDay by remember { mutableStateOf(false) }
    var expandedType by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("User Settings", style = MaterialTheme.typography.headlineMedium)
            
            OutlinedTextField(
                value = wakeUpTimeStr,
                onValueChange = { wakeUpTimeStr = it },
                label = { Text("Wake Up Time (HH:mm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = bedTimeStr,
                onValueChange = { bedTimeStr = it },
                label = { Text("Bed Time (HH:mm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(onClick = {
                try {
                    viewModel.saveUserSettings(
                        LocalTime.parse(wakeUpTimeStr),
                        LocalTime.parse(bedTimeStr)
                    )
                } catch (e: Exception) {
                    // Handle error
                }
            }) {
                Text("Save Settings")
            }

            HorizontalDivider()

            Text("Add Routine", style = MaterialTheme.typography.headlineMedium)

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
                OutlinedTextField(
                    value = routineStart,
                    onValueChange = { routineStart = it },
                    label = { Text("Start (HH:mm)") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = routineEnd,
                    onValueChange = { routineEnd = it },
                    label = { Text("End (HH:mm)") },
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
                            text = { Text(type.name) },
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
                    try {
                        viewModel.addRoutine(
                            routineTitle,
                            routineDay,
                            LocalTime.parse(routineStart),
                            LocalTime.parse(routineEnd),
                            routineType
                        )
                        // Reset fields
                        routineTitle = ""
                    } catch (e: Exception) {
                        // Handle error
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Routine")
            }

            Button(onClick = onNavigateBack) {
                Text("Back to Home")
            }
        }
    }
}
