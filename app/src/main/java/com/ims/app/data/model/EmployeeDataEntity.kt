package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employee_data")
data class EmployeeDataEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val employeeId: Int,
    val formType: FormType,
    val formDataJson: String    // JSON object mapping fieldId → value
)
