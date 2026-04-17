package com.ims.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.FormType
import com.ims.app.ui.components.FormRenderer
import com.ims.app.viewmodel.FormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSubmissionScreen(
    employeeId: Int,
    formType: FormType,
    formViewModel: FormViewModel,
    onBack: () -> Unit
) {
    val fields by formViewModel.fields.collectAsState()
    val submittedData by formViewModel.submittedData.collectAsState()
    val submitSuccess by formViewModel.submitSuccess.collectAsState()

    var formValues by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var showErrors by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    // Load the correct form type and any existing data
    LaunchedEffect(formType) {
        formViewModel.setFormType(formType)
        formViewModel.loadSubmittedData(employeeId, formType)
    }

    // Pre-fill once submitted data arrives
    LaunchedEffect(submittedData) {
        if (!initialized && submittedData.isNotEmpty()) {
            formValues = submittedData
            initialized = true
        }
    }

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            formViewModel.resetSubmitSuccess()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${if (formType == FormType.ADMISSION) "Admission" else "Payroll"} Form",
                        fontWeight = FontWeight.SemiBold
                    )
                },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (fields.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No form fields configured.\nAsk your admin to set up this form.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                FormRenderer(
                    fields = fields,
                    values = formValues,
                    onValueChange = { key, value ->
                        formValues = formValues.toMutableMap().also { it[key] = value }
                        showErrors = false
                    },
                    readOnly = false,
                    showErrors = showErrors
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // Validate required fields
                        val missing = fields.any { f ->
                            f.isRequired && (formValues[f.fieldId.toString()] ?: "").isBlank()
                        }
                        if (missing) {
                            showErrors = true
                        } else {
                            formViewModel.submitFormData(employeeId, formType, formValues)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit", style = MaterialTheme.typography.titleSmall)
                }

                if (showErrors) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Please fill all required fields",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
