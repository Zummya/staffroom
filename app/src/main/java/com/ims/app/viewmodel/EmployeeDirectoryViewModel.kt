package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EmployeeDirectoryViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = (application as IMSApplication).database.userDao()
    private val leaveDao = (application as IMSApplication).database.leaveDao()
    private val payrollDao = (application as IMSApplication).database.payrollDao()
    private val employeeDataDao = (application as IMSApplication).database.employeeDataDao()
    private val formFieldDao = (application as IMSApplication).database.formFieldDao()

    /* ── Search & filter state ─────────────────────────────── */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _roleFilter = MutableStateFlow("")
    val roleFilter: StateFlow<String> = _roleFilter.asStateFlow()

    private val _departmentFilter = MutableStateFlow("")
    val departmentFilter: StateFlow<String> = _departmentFilter.asStateFlow()

    private val _statusFilter = MutableStateFlow("")
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    /** Combined reactive query – any filter change re-triggers the DB search. */
    private val _searchParams = combine(
        combine(_searchQuery, _roleFilter) { q, r -> q to r },
        combine(_departmentFilter, _statusFilter) { d, s -> d to s }
    ) { (query, role), (dept, status) ->
        SearchParams(query, role, dept, status)
    }

    val filteredEmployees: StateFlow<List<UserEntity>> = _searchParams
        .flatMapLatest { p ->
            userDao.searchUsers(
                query = p.query,
                role = p.role,
                department = p.department,
                status = p.status
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }
    fun onRoleFilterChange(role: String) { _roleFilter.value = role }
    fun onDepartmentFilterChange(dept: String) { _departmentFilter.value = dept }
    fun onStatusFilterChange(status: String) { _statusFilter.value = status }
    fun clearFilters() {
        _searchQuery.value = ""
        _roleFilter.value = ""
        _departmentFilter.value = ""
        _statusFilter.value = ""
    }

    /* ── Profile loading ───────────────────────────────────── */
    suspend fun getUserById(userId: Int): UserEntity? = userDao.getById(userId)

    fun getLeavesForEmployee(employeeId: Int): Flow<List<LeaveRequestEntity>> =
        leaveDao.getByEmployee(employeeId)

    fun getPayrollsForEmployee(employeeId: Int): Flow<List<PayrollEntity>> =
        payrollDao.getByEmployee(employeeId)

    suspend fun getFormDataForEmployee(employeeId: Int): List<EmployeeDataEntity> =
        employeeDataDao.getByEmployeeOnce(employeeId)

    suspend fun getFormFields(formType: FormType): List<FormFieldEntity> =
        formFieldDao.getFieldsByFormTypeOnce(formType)

    /* ── Lifecycle transitions ─────────────────────────────── */
    fun updateEmploymentStatus(userId: Int, status: EmploymentStatus) {
        viewModelScope.launch {
            userDao.updateEmploymentStatus(userId, status)
        }
    }

    private data class SearchParams(
        val query: String,
        val role: String,
        val department: String,
        val status: String
    )
}
