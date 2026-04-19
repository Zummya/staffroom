package com.ims.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.ims.app.viewmodel.EmployeeDirectoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDirectoryScreen(
    directoryViewModel: EmployeeDirectoryViewModel,
    onEmployeeClick: (Int) -> Unit
) {
    val employees by directoryViewModel.filteredEmployees.collectAsState()
    val searchQuery by directoryViewModel.searchQuery.collectAsState()
    val roleFilter by directoryViewModel.roleFilter.collectAsState()
    val departmentFilter by directoryViewModel.departmentFilter.collectAsState()
    val statusFilter by directoryViewModel.statusFilter.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    val hasActiveFilters = roleFilter.isNotBlank() || departmentFilter.isNotBlank() || statusFilter.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // ── Header ──
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Employee Directory",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        // ── Search bar ──
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { directoryViewModel.onSearchQueryChange(it) },
            placeholder = { Text("Search by name or email…") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                Row {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { directoryViewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                    IconButton(onClick = { showFilters = !showFilters }) {
                        BadgedBox(
                            badge = {
                                if (hasActiveFilters) Badge()
                            }
                        ) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Filters",
                                tint = if (hasActiveFilters) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large
        )

        // ── Filter chips (collapsible) ──
        AnimatedVisibility(visible = showFilters) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text("Role", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "filter_role_all") {
                        FilterChip(
                            selected = roleFilter.isBlank(),
                            onClick = { directoryViewModel.onRoleFilterChange("") },
                            label = { Text("All") }
                        )
                    }
                    items(Role.values().toList(), key = { "filter_role_${it.name}" }) { role ->
                        FilterChip(
                            selected = roleFilter == role.name,
                            onClick = {
                                directoryViewModel.onRoleFilterChange(
                                    if (roleFilter == role.name) "" else role.name
                                )
                            },
                            label = { Text(role.name.replace("_", " ")) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Department", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                val departments = listOf("Computer Science", "Mathematics", "Physics", "Administration")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "filter_dept_all") {
                        FilterChip(
                            selected = departmentFilter.isBlank(),
                            onClick = { directoryViewModel.onDepartmentFilterChange("") },
                            label = { Text("All") }
                        )
                    }
                    items(departments, key = { "filter_dept_$it" }) { dept ->
                        FilterChip(
                            selected = departmentFilter == dept,
                            onClick = {
                                directoryViewModel.onDepartmentFilterChange(
                                    if (departmentFilter == dept) "" else dept
                                )
                            },
                            label = { Text(dept) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "filter_status_all") {
                        FilterChip(
                            selected = statusFilter.isBlank(),
                            onClick = { directoryViewModel.onStatusFilterChange("") },
                            label = { Text("All") }
                        )
                    }
                    items(EmploymentStatus.values().toList(), key = { "filter_status_${it.name}" }) { status ->
                        FilterChip(
                            selected = statusFilter == status.name,
                            onClick = {
                                directoryViewModel.onStatusFilterChange(
                                    if (statusFilter == status.name) "" else status.name
                                )
                            },
                            label = { Text(status.name) }
                        )
                    }
                }

                if (hasActiveFilters) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { directoryViewModel.clearFilters() }) {
                        Icon(Icons.Default.ClearAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear All Filters")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Result count ──
        Text(
            text = "${employees.size} employee${if (employees.size != 1) "s" else ""} found",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ── Results list ──
        if (employees.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No employees match your search",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(employees, key = { it.userId }) { user ->
                    EmployeeCard(user = user, onClick = { onEmployeeClick(user.userId) })
                }
            }
        }
    }
}

/* ─── Employee card ─────────────────────────────────────── */

@Composable
private fun EmployeeCard(user: UserEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar circle
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = user.name.take(1).uppercase().ifBlank { "?" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name.ifBlank { user.email },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${user.department} • ${user.role.name.replace("_", " ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Lab: ${user.researchLab} • Cabin: ${user.cabinNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            EmploymentStatusChip(user.employmentStatus)
        }
    }
}

/* ─── Status badge ──────────────────────────────────────── */

@Composable
fun EmploymentStatusChip(status: EmploymentStatus) {
    val (color, label) = when (status) {
        EmploymentStatus.ACTIVE    -> MaterialTheme.colorScheme.tertiary to "Active"
        EmploymentStatus.APPLICANT -> MaterialTheme.colorScheme.secondary to "Applicant"
        EmploymentStatus.SUSPENDED -> MaterialTheme.colorScheme.error to "Suspended"
        EmploymentStatus.EXITED    -> MaterialTheme.colorScheme.outline to "Exited"
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
