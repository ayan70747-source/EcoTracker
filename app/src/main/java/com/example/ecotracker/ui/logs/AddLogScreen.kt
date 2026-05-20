package com.example.ecotracker.ui.logs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ecotracker.data.ActivityCategory
import com.example.ecotracker.data.CarbonCalculator
import com.example.ecotracker.ui.EcoViewModelProvider
import com.example.ecotracker.util.DateUtils
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLogScreen(
    onDone: () -> Unit,
    editLogId: Long? = null,
    viewModel: LogsViewModel = viewModel(factory = EcoViewModelProvider.Factory),
) {
    val isEditing = editLogId != null
    var category by remember { mutableStateOf(ActivityCategory.TRANSPORT) }
    var selectedOption by remember { mutableStateOf(CarbonCalculator.optionsFor(category).first().label) }
    var amountText by remember { mutableStateOf("") }
    var timestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    var typeExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Pre-fill the form when editing an existing log.
    LaunchedEffect(editLogId) {
        if (editLogId != null) {
            viewModel.getById(editLogId)?.let { log ->
                category = log.categoryEnum
                selectedOption = log.activityType
                amountText = if (log.amount % 1.0 == 0.0) log.amount.toInt().toString() else log.amount.toString()
                timestamp = log.timestamp
            }
        }
    }

    val options = CarbonCalculator.optionsFor(category)
    val currentOption = CarbonCalculator.optionFor(category, selectedOption)
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val previewCo2 = CarbonCalculator.calculate(category, selectedOption, amount)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            if (isEditing) "Edit Activity" else "Log an Activity",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        Text("Category", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ActivityCategory.entries.forEach { option ->
                FilterChip(
                    selected = category == option,
                    onClick = {
                        category = option
                        selectedOption = CarbonCalculator.optionsFor(option).first().label
                    },
                    label = { Text(option.displayName) },
                )
            }
        }

        ExposedDropdownMenuBox(
            expanded = typeExpanded,
            onExpandedChange = { typeExpanded = !typeExpanded },
        ) {
            OutlinedTextField(
                value = selectedOption,
                onValueChange = {},
                readOnly = true,
                label = { Text("Activity type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                modifier = Modifier
                    .menuAnchor(androidx.compose.material3.ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(
                expanded = typeExpanded,
                onDismissRequest = { typeExpanded = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        onClick = {
                            selectedOption = option.label
                            typeExpanded = false
                        },
                    )
                }
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { input -> amountText = input.filter { it.isDigit() || it == '.' } },
            label = { Text("Amount (${currentOption?.unit ?: ""})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null)
            Text("  Date: ${DateUtils.formatDateTime(timestamp).substringBefore(',')}")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Estimated emissions", style = MaterialTheme.typography.labelMedium)
                Text(
                    String.format(Locale.getDefault(), "%.2f kg CO2", previewCo2),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Button(
            onClick = {
                if (isEditing) {
                    viewModel.updateActivity(editLogId!!, category, selectedOption, amount, timestamp)
                } else {
                    viewModel.addActivity(category, selectedOption, amount, timestamp)
                }
                onDone()
            },
            enabled = amount > 0.0,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (isEditing) "Update Activity" else "Save Activity")
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = timestamp)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { timestamp = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
