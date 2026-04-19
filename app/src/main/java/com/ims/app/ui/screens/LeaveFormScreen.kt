package com.ims.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.app.viewmodel.LeaveViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveFormScreen(
    employeeId: Int,
    leaveViewModel: LeaveViewModel,
    onBack: () -> Unit
) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf<String?>(null) }
    val submitSuccess by leaveViewModel.submitSuccess.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            leaveViewModel.resetSubmitSuccess()
            onBack()
        }
    }

    // Helper to open DatePickerDialog
    fun openDatePicker(onDateSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val formattedDay = day.toString().padStart(2, '0')
                val formattedMonth = (month + 1).toString().padStart(2, '0')
                onDateSelected("$formattedDay/$formattedMonth/$year")
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apply for Leave") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Leave Request Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = startDate,
                        onValueChange = {}, // ReadOnly
                        label = { Text("Start Date (DD/MM/YYYY)") },
                        readOnly = true,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openDatePicker { startDate = it } },
                        shape = MaterialTheme.shapes.medium,
                        isError = (showError && startDate.isBlank()) || dateError != null,
                        trailingIcon = {
                            IconButton(onClick = { openDatePicker { startDate = it } }) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pick start date")
                            }
                        }
                    )

                    OutlinedTextField(
                        value = endDate,
                        onValueChange = {}, // ReadOnly
                        label = { Text("End Date (DD/MM/YYYY)") },
                        readOnly = true,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openDatePicker { endDate = it } },
                        shape = MaterialTheme.shapes.medium,
                        isError = (showError && endDate.isBlank()) || dateError != null,
                        trailingIcon = {
                            IconButton(onClick = { openDatePicker { endDate = it } }) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pick end date")
                            }
                        }
                    )

                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason for Leave") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        isError = showError && reason.isBlank()
                    )

                    if (showError) {
                        Text(
                            text = "All fields are required",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (dateError != null) {
                        Text(
                            text = dateError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (startDate.isBlank() || endDate.isBlank() || reason.isBlank()) {
                        showError = true
                        dateError = null
                    } else {
                        showError = false
                        // Range Validation Logic
                        try {
                            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            val start = format.parse(startDate)
                            val end = format.parse(endDate)
                            if (start != null && end != null && start.after(end)) {
                                dateError = "Start date cannot be after End date."
                            } else {
                                dateError = null
                                leaveViewModel.submitLeave(employeeId, startDate, endDate, reason)
                            }
                        } catch (e: Exception) {
                            dateError = "Invalid date format."
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Submit Leave Request", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
