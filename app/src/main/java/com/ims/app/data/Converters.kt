package com.ims.app.data

import androidx.room.TypeConverter
import com.ims.app.data.model.LeaveStatus
import com.ims.app.data.model.PayrollStatus
import com.ims.app.data.model.Role

class Converters {
    @TypeConverter
    fun fromRole(value: Role): String = value.name

    @TypeConverter
    fun toRole(value: String): Role = Role.valueOf(value)

    @TypeConverter
    fun fromLeaveStatus(value: LeaveStatus): String = value.name

    @TypeConverter
    fun toLeaveStatus(value: String): LeaveStatus = LeaveStatus.valueOf(value)

    @TypeConverter
    fun fromPayrollStatus(value: PayrollStatus): String = value.name

    @TypeConverter
    fun toPayrollStatus(value: String): PayrollStatus = PayrollStatus.valueOf(value)
}
