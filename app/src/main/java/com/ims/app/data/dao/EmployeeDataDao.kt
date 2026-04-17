package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.EmployeeDataEntity
import com.ims.app.data.model.FormType
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDataDao {
    @Query("SELECT * FROM employee_data WHERE employeeId = :employeeId AND formType = :formType LIMIT 1")
    suspend fun getByEmployeeAndType(employeeId: Int, formType: FormType): EmployeeDataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: EmployeeDataEntity)

    @Query("SELECT * FROM employee_data WHERE employeeId = :employeeId")
    fun getByEmployee(employeeId: Int): Flow<List<EmployeeDataEntity>>

    @Query("SELECT * FROM employee_data WHERE employeeId = :employeeId")
    suspend fun getByEmployeeOnce(employeeId: Int): List<EmployeeDataEntity>
}
