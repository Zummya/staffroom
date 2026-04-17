package com.ims.app.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.FormFieldEntity
import com.ims.app.data.model.InputType
import java.util.*

/**
 * Dynamically renders a list of [FormFieldEntity] as Compose form fields.
 *
 * @param fields     The schema definition (which fields to render).
 * @param values     Current field values keyed by fieldId.toString().
 * @param onValueChange  Called when any field value changes.
 * @param readOnly   If true, all fields are non-editable (profile view).
 * @param showErrors If true, highlights required empty fields.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormRenderer(
    fields: List<FormFieldEntity>,
    values: Map<String, String>,
    onValueChange: (fieldId: String, value: String) -> Unit,
    readOnly: Boolean = false,
    showErrors: Boolean = false
) {
    fields.forEach { field ->
        val key = field.fieldId.toString()
        val value = values[key] ?: ""
        val isError = showErrors && field.isRequired && value.isBlank()

        when (field.inputType) {
            InputType.TEXT -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = { onValueChange(key, it) },
                    label = { Text(field.label + if (field.isRequired) " *" else "") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = readOnly,
                    isError = isError,
                    shape = MaterialTheme.shapes.medium,
                    singleLine = false,
                    maxLines = 3
                )
            }

            InputType.NUMBER -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = { newVal ->
                        // Allow only digits and dots
                        if (newVal.all { c -> c.isDigit() || c == '.' }) {
                            onValueChange(key, newVal)
                        }
                    },
                    label = { Text(field.label + if (field.isRequired) " *" else "") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = readOnly,
                    isError = isError,
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            InputType.DATE -> {
                DateField(
                    label = field.label + if (field.isRequired) " *" else "",
                    value = value,
                    onValueChange = { onValueChange(key, it) },
                    readOnly = readOnly,
                    isError = isError
                )
            }

            InputType.DROPDOWN -> {
                DropdownField(
                    label = field.label + if (field.isRequired) " *" else "",
                    value = value,
                    options = field.dropdownOptions.split(",").map { it.trim() }.filter { it.isNotBlank() },
                    onValueChange = { onValueChange(key, it) },
                    readOnly = readOnly,
                    isError = isError
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

/* ─── Date picker field ──────────────────────────────────── */

@Composable
private fun DateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    readOnly: Boolean,
    isError: Boolean
) {
    val context = LocalContext.current

    OutlinedTextField(
        value = value,
        onValueChange = {},
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!readOnly) Modifier.clickable {
                    val cal = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            onValueChange("$day/${month + 1}/$year")
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                    ).show()
                } else Modifier
            ),
        readOnly = true,
        isError = isError,
        shape = MaterialTheme.shapes.medium,
        trailingIcon = {
            if (!readOnly) {
                IconButton(onClick = {
                    val cal = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            onValueChange("$day/${month + 1}/$year")
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Pick date")
                }
            }
        }
    )
}

/* ─── Dropdown field ─────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    readOnly: Boolean,
    isError: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && !readOnly,
        onExpandedChange = { if (!readOnly) expanded = it }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                if (!readOnly) ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            isError = isError,
            shape = MaterialTheme.shapes.medium
        )
        ExposedDropdownMenu(
            expanded = expanded && !readOnly,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
