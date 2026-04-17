package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.LeaveRequestEntity
import com.ims.app.data.model.LeaveStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(leave: LeaveRequestEntity)

    @Query("SELECT * FROM leave_requests WHERE employeeId = :employeeId ORDER BY leaveId DESC")
    fun getByEmployee(employeeId: Int): Flow<List<LeaveRequestEntity>>

    @Query("SELECT * FROM leave_requests WHERE status = :status ORDER BY leaveId DESC")
    fun getByStatus(status: LeaveStatus): Flow<List<LeaveRequestEntity>>

    @Query("UPDATE leave_requests SET status = :status WHERE leaveId = :leaveId")
    suspend fun updateStatus(leaveId: Int, status: LeaveStatus)

    @Query("UPDATE leave_requests SET hodRemarks = :remarks WHERE leaveId = :leaveId")
    suspend fun updateHodRemarks(leaveId: Int, remarks: String)

    @Query("UPDATE leave_requests SET deanRemarks = :remarks WHERE leaveId = :leaveId")
    suspend fun updateDeanRemarks(leaveId: Int, remarks: String)

    @Query("SELECT * FROM leave_requests ORDER BY leaveId DESC")
    fun getAll(): Flow<List<LeaveRequestEntity>>
}
