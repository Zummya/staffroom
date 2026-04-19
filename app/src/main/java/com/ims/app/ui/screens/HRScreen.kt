package com.ims.app.ui.screens

import com.ims.app.data.model.FormType

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.*
import com.ims.app.ui.components.LeaveStatusChip
import com.ims.app.ui.components.PayrollStatusChip
import com.ims.app.viewmodel.LeaveViewModel
import com.ims.app.viewmodel.PayrollViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HRScreen(
    currentUser: UserEntity,
    leaveViewModel: LeaveViewModel,
    payrollViewModel: PayrollViewModel,
    onApplyLeave: () -> Unit,
    onFormBuilder: () -> Unit = {},
    onFormSubmission: (FormType) -> Unit = {}
) {
    var showPinDialog by remember { mutableStateOf(false) }
    val approvalResult by payrollViewModel.approvalResult.collectAsState()
    val leaveApprovalResult by leaveViewModel.approvalResult.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Lift ALL collectAsState calls here (composable scope), before LazyColumn
    val employeeLeaves by remember(currentUser.userId) { leaveViewModel.getByEmployee(currentUser.userId) }.collectAsState(initial = emptyList())
    val employeePayrolls by remember(currentUser.userId) { payrollViewModel.getByEmployee(currentUser.userId) }.collectAsState(initial = emptyList())
    val pendingHodLeaves by remember { leaveViewModel.getByStatus(LeaveStatus.PENDING_HOD) }.collectAsState(initial = emptyList())
    val pendingDeanLeaves by remember { leaveViewModel.getByStatus(LeaveStatus.PENDING_DEAN) }.collectAsState(initial = emptyList())
    val allLeaves by remember { leaveViewModel.getAllLeaves() }.collectAsState(initial = emptyList())
    val pendingPayrolls by remember { payrollViewModel.getPendingPayrolls() }.collectAsState(initial = emptyList())
    val allPayrolls by remember { payrollViewModel.getAllPayrolls() }.collectAsState(initial = emptyList())

    LaunchedEffect(approvalResult) {
        approvalResult?.let {
            snackbarHostState.showSnackbar(it)
            payrollViewModel.clearApprovalResult()
        }
    }

    LaunchedEffect(leaveApprovalResult) {
        leaveApprovalResult?.let {
            snackbarHostState.showSnackbar(it)
            leaveViewModel.clearApprovalResult()
        }
    }

    if (showPinDialog) {
        PinAuthDialog(
            onDismiss = { showPinDialog = false },
            onConfirm = { pin ->
                payrollViewModel.approveAllWithPin(pin)
                showPinDialog = false
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (currentUser.role == Role.EMPLOYEE) {
                ExtendedFloatingActionButton(
                    onClick = onApplyLeave,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Apply Leave") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Header
            item {
                Text(
                    text = "HR Management",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Logged in as ${currentUser.email} (${currentUser.role.name})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            when (currentUser.role) {
                Role.EMPLOYEE -> {
                    // ── My Forms section ──
                    item(key = "hr_emp_forms_header") { SectionHeader("My Forms") }
                    item(key = "hr_emp_forms_buttons") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onFormSubmission(FormType.ADMISSION) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Admission Form")
                            }
                            OutlinedButton(
                                onClick = { onFormSubmission(FormType.PAYROLL) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Payroll Form")
                            }
                        }
                    }

                    item(key = "hr_emp_leave_header") { Spacer(modifier = Modifier.height(8.dp)); SectionHeader("My Leave Requests") }
                    if (employeeLeaves.isEmpty()) {
                        item(key = "hr_emp_leave_empty") { EmptyStateCard("No leave requests yet. Tap + to apply.") }
                    } else {
                        items(employeeLeaves, key = { "employee_leave_${it.leaveId}" }) { leave ->
                            EmployeeLeaveCard(leave)
                        }
                    }

                    item(key = "hr_emp_payroll_header") { Spacer(modifier = Modifier.height(8.dp)); SectionHeader("My Payslips") }
                    if (employeePayrolls.isEmpty()) {
                        item(key = "hr_emp_payroll_empty") { EmptyStateCard("No payslips available.") }
                    } else {
                        items(employeePayrolls, key = { "employee_payroll_${it.payrollId}" }) { payroll ->
                            PayrollCard(payroll)
                        }
                    }
                }

                Role.HOD -> {
                    item(key = "hr_hod_pending_header") { SectionHeader("Pending HOD Approval") }
                    if (pendingHodLeaves.isEmpty()) {
                        item(key = "hr_hod_pending_empty") { EmptyStateCard("No pending leave requests for HOD review.") }
                    } else {
                        items(pendingHodLeaves, key = { "hod_pending_leave_${it.leaveId}" }) { leave ->
                            HODLeaveCard(leave = leave, leaveViewModel = leaveViewModel)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)); SectionHeader("All Leave Requests") }
                    items(allLeaves, key = { "all_${it.leaveId}" }) { leave ->
                        EmployeeLeaveCard(leave)
                    }
                }

                Role.DEAN -> {
                    item(key = "hr_dean_pending_leaves_header") { SectionHeader("Pending Dean Approval") }
                    if (pendingDeanLeaves.isEmpty()) {
                        item(key = "hr_dean_pending_leaves_empty") { EmptyStateCard("No pending leave requests for Dean review.") }
                    } else {
                        items(pendingDeanLeaves, key = { "dean_pending_leave_${it.leaveId}" }) { leave ->
                            DeanLeaveCard(leave = leave, leaveViewModel = leaveViewModel)
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionHeader("Payroll Management")
                    }
                    if (pendingPayrolls.isEmpty()) {
                        item { EmptyStateCard("No pending payslips.") }
                    } else {
                        item {
                            Button(
                                onClick = { showPinDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary
                                )
                            ) {
                                Icon(Icons.Default.DoneAll, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("One-Click Approve All (${pendingPayrolls.size})")
                            }
                        }
                        items(pendingPayrolls, key = { "dean_pending_payroll_${it.payrollId}" }) { payroll ->
                            PayrollCard(
                                payroll = payroll,
                                onApprove = { payrollViewModel.approvePayroll(payroll.payrollId) },
                                onReject = { payrollViewModel.rejectPayroll(payroll.payrollId) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)); SectionHeader("All Leave Requests") }
                    items(allLeaves, key = { "dean_all_${it.leaveId}" }) { leave ->
                        EmployeeLeaveCard(leave)
                    }
                }

                Role.ACADS_ADMIN -> {
                    // ── Form Builder ──
                    item { SectionHeader("Form Management") }
                    item {
                        Button(
                            onClick = onFormBuilder,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Form Builder")
                        }
                    }

                    item(key = "hr_admin_leaves_header") { Spacer(modifier = Modifier.height(8.dp)); SectionHeader("My Leave Requests") }
                    if (employeeLeaves.isEmpty()) {
                        item(key = "hr_admin_leaves_empty") { EmptyStateCard("No leave requests.") }
                    } else {
                        items(employeeLeaves, key = { "admin_leave_${it.leaveId}" }) { leave ->
                            EmployeeLeaveCard(leave)
                        }
                    }

                    item(key = "hr_admin_payrolls_header") { Spacer(modifier = Modifier.height(8.dp)); SectionHeader("All Payroll Records") }
                    if (allPayrolls.isEmpty()) {
                        item(key = "hr_admin_payrolls_empty") { EmptyStateCard("No payroll records.") }
                    } else {
                        items(allPayrolls, key = { "admin_payroll_${it.payrollId}" }) { payroll ->
                            PayrollCard(payroll)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmployeeLeaveCard(leave: LeaveRequestEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Leave #${leave.leaveId}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                LeaveStatusChip(leave.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text("From", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leave.startDate, style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("To", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leave.endDate, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Reason", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(leave.reason, style = MaterialTheme.typography.bodyMedium)

            if (leave.hodRemarks.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("HOD Remarks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                Text(leave.hodRemarks, style = MaterialTheme.typography.bodySmall)
            }
            if (leave.deanRemarks.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Dean Remarks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(leave.deanRemarks, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun HODLeaveCard(leave: LeaveRequestEntity, leaveViewModel: LeaveViewModel) {
    var remarks by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Leave #${leave.leaveId} (Emp: ${leave.employeeId})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                LeaveStatusChip(leave.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text("From", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leave.startDate, style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("To", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leave.endDate, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Reason", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(leave.reason, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(12.dp))

            if (!expanded) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Review & Forward")
                }
            } else {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("HOD Remarks") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        leaveViewModel.forwardToDean(leave.leaveId, remarks)
                        expanded = false
                        remarks = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Forward, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Forward to Dean")
                }
            }
        }
    }
}

@Composable
private fun DeanLeaveCard(leave: LeaveRequestEntity, leaveViewModel: LeaveViewModel) {
    var remarks by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Leave #${leave.leaveId} (Emp: ${leave.employeeId})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                LeaveStatusChip(leave.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text("From", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leave.startDate, style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("To", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(leave.endDate, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Reason", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(leave.reason, style = MaterialTheme.typography.bodyMedium)

            if (leave.hodRemarks.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("HOD Remarks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                Text(leave.hodRemarks, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!expanded) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Review & Decide")
                }
            } else {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Dean Remarks") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            leaveViewModel.approveLeave(leave.leaveId, remarks)
                            expanded = false
                            remarks = ""
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve")
                    }
                    Button(
                        onClick = {
                            leaveViewModel.rejectLeave(leave.leaveId, remarks)
                            expanded = false
                            remarks = ""
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject")
                    }
                }
            }
        }
    }
}

@Composable
private fun PayrollCard(
    payroll: PayrollEntity,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = payroll.month,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                PayrollStatusChip(payroll.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Employee ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${payroll.employeeId}", style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("Base Salary", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹${String.format("%,.0f", payroll.baseSalary)}", style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("Net Salary", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "₹${String.format("%,.0f", payroll.netSalary)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (onApprove != null && onReject != null && payroll.status == PayrollStatus.PENDING) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve")
                    }
                    Button(
                        onClick = onReject,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject")
                    }
                }
            }
        }
    }
}

@Composable
private fun PinAuthDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Security Authentication")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter your Security PIN to approve all pending payslips.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        pin = it
                        showError = false
                    },
                    label = { Text("Security PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    isError = showError
                )
                if (showError) {
                    Text(
                        text = "PIN is required",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin.isBlank()) {
                        showError = true
                    } else {
                        onConfirm(pin)
                    }
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
