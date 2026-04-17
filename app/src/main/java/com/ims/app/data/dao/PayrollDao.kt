package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.PayrollEntity
import com.ims.app.data.model.PayrollStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PayrollDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payroll: PayrollEntity)

    @Query("SELECT * FROM payroll WHERE status = :status ORDER BY payrollId DESC")
    fun getByStatus(status: PayrollStatus): Flow<List<PayrollEntity>>

    @Query("UPDATE payroll SET status = 'APPROVED' WHERE status = 'PENDING'")
    suspend fun approveAll()

    @Query("SELECT * FROM payroll WHERE employeeId = :employeeId ORDER BY payrollId DESC")
    fun getByEmployee(employeeId: Int): Flow<List<PayrollEntity>>

    @Query("UPDATE payroll SET status = :status WHERE payrollId = :payrollId")
    suspend fun updateStatus(payrollId: Int, status: PayrollStatus)

    @Query("SELECT * FROM payroll ORDER BY payrollId DESC")
    fun getAll(): Flow<List<PayrollEntity>>
}
