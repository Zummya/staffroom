package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "form_fields")
data class FormFieldEntity(
    @PrimaryKey(autoGenerate = true)
    val fieldId: Int = 0,
    val formType: FormType,
    val label: String,
    val inputType: InputType,
    val isRequired: Boolean = false,
    val dropdownOptions: String = "",   // comma-separated values for DROPDOWN
    val displayOrder: Int = 0
)
