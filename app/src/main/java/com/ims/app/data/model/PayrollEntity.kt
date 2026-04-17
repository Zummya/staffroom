package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payroll")
data class PayrollEntity(
    @PrimaryKey(autoGenerate = true)
    val payrollId: Int = 0,
    val employeeId: Int,
    val baseSalary: Double,
    val netSalary: Double,
    val month: String,
    val status: PayrollStatus = PayrollStatus.PENDING
)
