package com.ims.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.*
import com.ims.app.viewmodel.FormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormBuilderScreen(
    formViewModel: FormViewModel,
    onBack: () -> Unit
) {
    val fields by formViewModel.fields.collectAsState()
    val currentFormType by formViewModel.currentFormType.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingField by remember { mutableStateOf<FormFieldEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Form Builder") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Field") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Tab row: Admission | Payroll ──
            TabRow(
                selectedTabIndex = if (currentFormType == FormType.ADMISSION) 0 else 1
            ) {
                Tab(
                    selected = currentFormType == FormType.ADMISSION,
                    onClick = { formViewModel.setFormType(FormType.ADMISSION) },
                    text = { Text("Admission") }
                )
                Tab(
                    selected = currentFormType == FormType.PAYROLL,
                    onClick = { formViewModel.setFormType(FormType.PAYROLL) },
                    text = { Text("Payroll") }
                )
            }

            if (fields.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No fields defined yet.\nTap + to add the first field.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(fields, key = { it.fieldId }) { field ->
                        FieldCard(
                            field = field,
                            onEdit = { editingField = field },
                            onDelete = { formViewModel.deleteField(field.fieldId) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // ── Add field dialog ──
    if (showAddDialog) {
        FieldEditorDialog(
            title = "Add Field",
            initial = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { label, inputType, isRequired, options ->
                formViewModel.addField(currentFormType, label, inputType, isRequired, options)
                showAddDialog = false
            }
        )
    }

    // ── Edit field dialog ──
    editingField?.let { field ->
        FieldEditorDialog(
            title = "Edit Field",
            initial = field,
            onDismiss = { editingField = null },
            onConfirm = { label, inputType, isRequired, options ->
                formViewModel.updateField(
                    field.copy(
                        label = label,
                        inputType = inputType,
                        isRequired = isRequired,
                        dropdownOptions = options
                    )
                )
                editingField = null
            }
        )
    }
}

/* ─── Field card ────────────────────────────────────────── */

@Composable
private fun FieldCard(
    field: FormFieldEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = field.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(field.inputType.name, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(24.dp)
                    )
                    if (field.isRequired) {
                        AssistChip(
                            onClick = {},
                            label = { Text("Required", style = MaterialTheme.typography.labelSmall) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
                if (field.inputType == InputType.DROPDOWN && field.dropdownOptions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Options: ${field.dropdownOptions}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Field") },
            text = { Text("Remove \"${field.label}\" from this form template?") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

/* ─── Add / Edit field dialog ───────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FieldEditorDialog(
    title: String,
    initial: FormFieldEntity?,
    onDismiss: () -> Unit,
    onConfirm: (label: String, inputType: InputType, isRequired: Boolean, dropdownOptions: String) -> Unit
) {
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var selectedType by remember { mutableStateOf(initial?.inputType ?: InputType.TEXT) }
    var isRequired by remember { mutableStateOf(initial?.isRequired ?: false) }
    var dropdownOptions by remember { mutableStateOf(initial?.dropdownOptions ?: "") }
    var typeExpanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it; showError = false },
                    label = { Text("Field Label") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && label.isBlank(),
                    shape = MaterialTheme.shapes.medium
                )

                // Input type selector
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedType.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Input Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = MaterialTheme.shapes.medium
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        InputType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedType = type
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                if (selectedType == InputType.DROPDOWN) {
                    OutlinedTextField(
                        value = dropdownOptions,
                        onValueChange = { dropdownOptions = it },
                        label = { Text("Options (comma-separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        placeholder = { Text("Option1, Option2, Option3") }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = isRequired, onCheckedChange = { isRequired = it })
                    Text("Required field")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (label.isBlank()) {
                    showError = true
                } else {
                    onConfirm(label.trim(), selectedType, isRequired, dropdownOptions.trim())
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
