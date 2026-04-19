package com.ims.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,
    val email: String,
    val password: String,
    val role: Role,
    val name: String = "",
    val department: String = "",
    val researchLab: String = "PRECOG",
    val cabinNumber: String = "Not Assigned",
    val employmentStatus: EmploymentStatus = EmploymentStatus.ACTIVE
)
