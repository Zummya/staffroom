package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leave_requests")
data class LeaveRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val leaveId: Int = 0,
    val employeeId: Int,
    val startDate: String,
    val endDate: String,
    val reason: String,
    val hodRemarks: String = "",
    val deanRemarks: String = "",
    val status: LeaveStatus = LeaveStatus.PENDING_HOD
)
