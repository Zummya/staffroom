package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.PayrollEntity
import com.ims.app.data.model.PayrollStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PayrollViewModel(application: Application) : AndroidViewModel(application) {

    private val payrollDao = (application as IMSApplication).database.payrollDao()
    private val userDao = (application as IMSApplication).database.userDao()

    private val _approvalResult = MutableStateFlow<String?>(null)
    val approvalResult: StateFlow<String?> = _approvalResult.asStateFlow()

    fun getPendingPayrolls(): Flow<List<PayrollEntity>> =
        payrollDao.getByStatus(PayrollStatus.PENDING)

    fun getAllPayrolls(): Flow<List<PayrollEntity>> = payrollDao.getAll()

    fun getByEmployee(employeeId: Int): Flow<List<PayrollEntity>> =
        payrollDao.getByEmployee(employeeId)

    fun approvePayroll(payrollId: Int) {
        viewModelScope.launch {
            payrollDao.updateStatus(payrollId, PayrollStatus.APPROVED)
            _approvalResult.value = "Payslip approved"
        }
    }

    fun rejectPayroll(payrollId: Int) {
        viewModelScope.launch {
            payrollDao.updateStatus(payrollId, PayrollStatus.REJECTED)
            _approvalResult.value = "Payslip rejected"
        }
    }

    fun approveAllWithPin(pin: String) {
        viewModelScope.launch {
            if (pin == "1234") {
                payrollDao.approveAll()
                _approvalResult.value = "All payslips approved successfully!"
            } else {
                _approvalResult.value = "Invalid PIN. Approval failed."
            }
        }
    }

    fun clearApprovalResult() {
        _approvalResult.value = null
    }

    suspend fun getEmployeeEmail(employeeId: Int): String {
        return userDao.getById(employeeId)?.email ?: "Unknown"
    }
}
