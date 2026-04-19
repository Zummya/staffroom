package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.LeaveRequestEntity
import com.ims.app.data.model.LeaveStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LeaveViewModel(application: Application) : AndroidViewModel(application) {

    private val leaveDao = (application as IMSApplication).database.leaveDao()
    private val userDao = (application as IMSApplication).database.userDao()

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    private val _approvalResult = MutableStateFlow<String?>(null)
    val approvalResult: StateFlow<String?> = _approvalResult.asStateFlow()

    fun getByEmployee(employeeId: Int): Flow<List<LeaveRequestEntity>> =
        leaveDao.getByEmployee(employeeId)

    fun getByStatus(status: LeaveStatus): Flow<List<LeaveRequestEntity>> =
        leaveDao.getByStatus(status)

    fun getAllLeaves(): Flow<List<LeaveRequestEntity>> = leaveDao.getAll()

    fun submitLeave(employeeId: Int, startDate: String, endDate: String, reason: String) {
        viewModelScope.launch {
            val leave = LeaveRequestEntity(
                employeeId = employeeId,
                startDate = startDate,
                endDate = endDate,
                reason = reason,
                status = LeaveStatus.PENDING_HOD
            )
            leaveDao.insert(leave)
            _submitSuccess.value = true
        }
    }

    fun forwardToDean(leaveId: Int, hodRemarks: String) {
        viewModelScope.launch {
            leaveDao.updateHodRemarks(leaveId, hodRemarks)
            leaveDao.updateStatus(leaveId, LeaveStatus.PENDING_DEAN)
            _approvalResult.value = "Leave #$leaveId forwarded to Dean."
        }
    }

    fun approveLeave(leaveId: Int, deanRemarks: String) {
        viewModelScope.launch {
            leaveDao.updateDeanRemarks(leaveId, deanRemarks)
            leaveDao.updateStatus(leaveId, LeaveStatus.APPROVED)
            _approvalResult.value = "Leave #$leaveId has been approved."
        }
    }

    fun rejectLeave(leaveId: Int, deanRemarks: String) {
        viewModelScope.launch {
            leaveDao.updateDeanRemarks(leaveId, deanRemarks)
            leaveDao.updateStatus(leaveId, LeaveStatus.REJECTED)
            _approvalResult.value = "Leave #$leaveId has been rejected."
        }
    }

    fun resetSubmitSuccess() {
        _submitSuccess.value = false
    }

    fun clearApprovalResult() {
        _approvalResult.value = null
    }

    suspend fun getEmployeeEmail(employeeId: Int): String {
        return userDao.getById(employeeId)?.email ?: "Unknown"
    }
}
