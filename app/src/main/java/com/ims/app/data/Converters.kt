package com.ims.app.data

import androidx.room.TypeConverter
import com.ims.app.data.model.*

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

    @TypeConverter
    fun fromEmploymentStatus(value: EmploymentStatus): String = value.name

    @TypeConverter
    fun toEmploymentStatus(value: String): EmploymentStatus = EmploymentStatus.valueOf(value)

    @TypeConverter
    fun fromInputType(value: InputType): String = value.name

    @TypeConverter
    fun toInputType(value: String): InputType = InputType.valueOf(value)

    @TypeConverter
    fun fromFormType(value: FormType): String = value.name

    @TypeConverter
    fun toFormType(value: String): FormType = FormType.valueOf(value)
}
