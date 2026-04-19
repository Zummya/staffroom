package com.ims.app.ui.screens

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
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.*
import com.ims.app.ui.components.FormRenderer
import com.ims.app.ui.components.LeaveStatusChip
import com.ims.app.ui.components.PayrollStatusChip
import com.ims.app.viewmodel.EmployeeDirectoryViewModel
import com.ims.app.viewmodel.FormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeProfileScreen(
    userId: Int,
    currentUser: UserEntity,
    directoryViewModel: EmployeeDirectoryViewModel,
    formViewModel: FormViewModel,
    onBack: () -> Unit
) {
    var profileUser by remember { mutableStateOf<UserEntity?>(null) }
    var formDataMap by remember { mutableStateOf<Map<FormType, Map<String, String>>>(emptyMap()) }
    var formFieldsMap by remember { mutableStateOf<Map<FormType, List<FormFieldEntity>>>(emptyMap()) }
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val leaves by remember(userId) {
        directoryViewModel.getLeavesForEmployee(userId)
    }.collectAsState(initial = emptyList())

    val payrolls by remember(userId) {
        directoryViewModel.getPayrollsForEmployee(userId)
    }.collectAsState(initial = emptyList())

    // Load profile data
    LaunchedEffect(userId) {
        profileUser = directoryViewModel.getUserById(userId)

        // Load form submissions
        val submissions = directoryViewModel.getFormDataForEmployee(userId)
        val dataMap = mutableMapOf<FormType, Map<String, String>>()
        submissions.forEach { entity ->
            dataMap[entity.formType] = FormViewModel.jsonToMap(entity.formDataJson)
        }
        formDataMap = dataMap

        // Load form field schemas
        val fieldsMap = mutableMapOf<FormType, List<FormFieldEntity>>()
        FormType.values().forEach { type ->
            fieldsMap[type] = directoryViewModel.getFormFields(type)
        }
        formFieldsMap = fieldsMap
    }

    val user = profileUser

    val isSelf = user?.userId == currentUser.userId
    val isDeanOrAdmin = currentUser.role in listOf(Role.DEAN, Role.ACADS_ADMIN)
    val isHod = currentUser.role == Role.HOD

    // HODs only see Leave History for others
    val canViewForms = isSelf || isDeanOrAdmin
    val canViewLeaves = isSelf || isDeanOrAdmin || isHod
    val canViewPayrolls = isSelf || isDeanOrAdmin

    val availableTabs = remember(canViewForms, canViewLeaves, canViewPayrolls) {
        val tabs = mutableListOf<String>()
        if (canViewForms) tabs.add("Profile Data")
        if (canViewLeaves) tabs.add("Leave History")
        if (canViewPayrolls) tabs.add("Payroll History")
        tabs
    }

    LaunchedEffect(availableTabs) {
        if (availableTabs.isNotEmpty() && selectedTab >= availableTabs.size) {
            selectedTab = 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(user?.name ?: "Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        if (user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading profile...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Profile header card ──
            item(key = "profile_header_card") {
                ProfileHeaderCard(
                    user = user,
                    canManage = currentUser.role in listOf(Role.DEAN, Role.ACADS_ADMIN)
                            && user.userId != currentUser.userId
                            && user.employmentStatus != EmploymentStatus.EXITED,
                    onExitClick = { showExitDialog = true }
                )
            }

            // ── Tab selector ──
            if (availableTabs.isNotEmpty()) {
                item(key = "profile_tab_selector") {
                    TabRow(selectedTabIndex = selectedTab) {
                        availableTabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title) }
                            )
                        }
                    }
                }

                val currentTabName = availableTabs.getOrNull(selectedTab)

                when (currentTabName) {
                    "Profile Data" -> {
                        // ── Profile forms data ──
                        FormType.values().forEach { formType ->
                            val fields = formFieldsMap[formType] ?: emptyList()
                            val data = formDataMap[formType] ?: emptyMap()

                            item(key = "form_header_${formType.name}") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formType.name.lowercase().replaceFirstChar { it.uppercase() }} Form",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (fields.isEmpty()) {
                                item(key = "form_empty_${formType.name}") {
                                    Text(
                                        "No form template configured.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else if (data.isEmpty()) {
                                item(key = "form_notsubmitted_${formType.name}") {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Text(
                                            "Not submitted yet.",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                item(key = "form_data_${formType.name}") {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            FormRenderer(
                                                fields = fields,
                                                values = data,
                                                onValueChange = { _, _ -> },
                                                readOnly = true,
                                                showErrors = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Leave History" -> {
                        // ── Leave history ──
                        if (leaves.isEmpty()) {
                            item(key = "profile_leaves_empty") {
                                EmptySection("No leave records found.")
                            }
                        } else {
                            items(leaves, key = { "profile_leave_${it.leaveId}" }) { leave ->
                                LeaveHistoryCard(leave)
                            }
                        }
                    }

                    "Payroll History" -> {
                        // ── Payroll history ──
                        if (payrolls.isEmpty()) {
                            item(key = "profile_payrolls_empty") {
                                EmptySection("No payroll records found.")
                            }
                        } else {
                            items(payrolls, key = { "profile_payroll_${it.payrollId}" }) { payroll ->
                                PayrollHistoryCard(payroll)
                            }
                        }
                    }
                }
            }

            item(key = "profile_bottom_spacer") { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    // ── Exit confirmation dialog ──
    if (showExitDialog && user != null) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            icon = {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            title = { Text("Exit Employee") },
            text = {
                Text("Are you sure you want to mark ${user.name} as EXITED? This will deactivate their login capabilities.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        directoryViewModel.updateEmploymentStatus(user.userId, EmploymentStatus.EXITED)
                        profileUser = user.copy(employmentStatus = EmploymentStatus.EXITED)
                        showExitDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Confirm Exit") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Cancel") }
            }
        )
    }
}

/* ─── Profile header ────────────────────────────────────── */

@Composable
private fun ProfileHeaderCard(
    user: UserEntity,
    canManage: Boolean,
    onExitClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.name.take(1).uppercase().ifBlank { "?" },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name.ifBlank { "—" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoChip(label = "Role", value = user.role.name.replace("_", " "))
                InfoChip(label = "Dept", value = user.department.ifBlank { "—" })
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoChip(label = "Lab", value = user.researchLab)
                InfoChip(label = "Cabin", value = user.cabinNumber)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmploymentStatusChip(user.employmentStatus)

                if (canManage) {
                    OutlinedButton(
                        onClick = onExitClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exit Employee")
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoChip(label: String, value: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ─── Leave card (read-only) ────────────────────────────── */

@Composable
private fun LeaveHistoryCard(leave: LeaveRequestEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Leave #${leave.leaveId}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                LeaveStatusChip(leave.status)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("${leave.startDate} → ${leave.endDate}", style = MaterialTheme.typography.bodyMedium)
            Text(leave.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/* ─── Payroll card (read-only) ──────────────────────────── */

@Composable
private fun PayrollHistoryCard(payroll: PayrollEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(payroll.month, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "Base: ₹${String.format("%,.0f", payroll.baseSalary)} → Net: ₹${String.format("%,.0f", payroll.netSalary)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PayrollStatusChip(payroll.status)
        }
    }
}

/* ─── Empty section placeholder ─────────────────────────── */

@Composable
private fun EmptySection(text: String) {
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
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
