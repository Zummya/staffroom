package com.ims.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.*
import com.ims.app.viewmodel.DashboardViewModel
import com.ims.app.viewmodel.QuickLink
import com.ims.app.viewmodel.TimeSlot
import com.ims.app.viewmodel.UpcomingExam
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    currentUser: UserEntity,
    dashboardViewModel: DashboardViewModel,
    onNavigate: (String) -> Unit = {}
) {
    val latestNews by dashboardViewModel.latestNews.collectAsState()
    val searchQuery by dashboardViewModel.searchQuery.collectAsState()
    val searchResults by dashboardViewModel.searchResults.collectAsState()
    var searchActive by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // ══════════════════════════════════════════════════════
        //  GLOBAL SEARCH BAR (sticky at top)
        // ══════════════════════════════════════════════════════
        SearchBar(
            query = searchQuery,
            onQueryChange = { dashboardViewModel.onSearchQueryChange(it) },
            onSearch = { searchActive = false },
            active = searchActive,
            onActiveChange = { searchActive = it },
            placeholder = { Text("Search anything…") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchActive || searchQuery.isNotBlank()) {
                    IconButton(onClick = {
                        dashboardViewModel.onSearchQueryChange("")
                        searchActive = false
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // ── Search results dropdown ──
            if (searchResults.isEmpty() && searchQuery.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No results for \"$searchQuery\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                searchResults.forEach { link ->
                    ListItem(
                        headlineContent = { Text(link.title) },
                        supportingContent = { Text(link.subtitle, style = MaterialTheme.typography.bodySmall) },
                        leadingContent = {
                            Icon(
                                getQuickLinkIcon(link.icon),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        modifier = Modifier.clickable {
                            searchActive = false
                            dashboardViewModel.onSearchQueryChange("")
                            if (link.route != "stub") {
                                onNavigate(link.route)
                            }
                        }
                    )
                }
            }
        }

        // ══════════════════════════════════════════════════════
        //  SCROLLABLE WIDGET BODY
        // ══════════════════════════════════════════════════════
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Greeting header ──
            item(key = "greeting") {
                GreetingHeader(currentUser)
            }

            // ── Widget 1: Latest News (all roles) ──
            item(key = "latest_news") {
                LatestNewsWidget(
                    news = latestNews,
                    onNewsClick = { postId -> onNavigate("news_detail/$postId") },
                    onViewAllClick = { onNavigate("news") }
                )
            }

            // ── Widget 2: Today's Time Table (stub) ──
            item(key = "timetable") {
                TimeTableWidget(slots = dashboardViewModel.todayTimeTable)
            }

            // ── Widget 3: Upcoming Exams (stub) ──
            item(key = "exams") {
                UpcomingExamsWidget(exams = dashboardViewModel.upcomingExams)
            }

            // ── Widget 4: Quick Actions Grid (role-dependent) ──
            item(key = "quick_actions") {
                QuickActionsWidget(
                    currentUser = currentUser,
                    onAction = { route -> onNavigate(route) }
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  GREETING HEADER
 * ═══════════════════════════════════════════════════════════ */

@Composable
private fun GreetingHeader(user: UserEntity) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Column {
        Text(
            text = "$greeting,",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = user.name.ifBlank { user.email.substringBefore("@") },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    user.role.name.replace("_", " "),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (user.department.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        user.department,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  WIDGET 1: LATEST NEWS
 * ═══════════════════════════════════════════════════════════ */

@Composable
private fun LatestNewsWidget(
    news: List<NewsEntity>,
    onNewsClick: (Int) -> Unit,
    onViewAllClick: () -> Unit
) {
    DashboardCard(
        title = "Latest News",
        icon = Icons.Default.Newspaper,
        actionLabel = "View All",
        onAction = onViewAllClick
    ) {
        if (news.isEmpty()) {
            Text(
                "No news published yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(news, key = { it.postId }) { article ->
                    NewsCompactCard(article = article, onClick = { onNewsClick(article.postId) })
                }
            }
        }
    }
}

@Composable
private fun NewsCompactCard(article: NewsEntity, onClick: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = article.body.take(80).replace("\n", " ") + "…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = dateFormat.format(Date(article.publishedOn)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  WIDGET 2: TODAY'S TIME TABLE (STUB)
 * ═══════════════════════════════════════════════════════════ */

@Composable
private fun TimeTableWidget(slots: List<TimeSlot>) {
    DashboardCard(
        title = "Today's Schedule",
        icon = Icons.Default.Schedule
    ) {
        slots.forEachIndexed { index, slot ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time column
                Column(
                    modifier = Modifier.width(80.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = slot.time.substringBefore("–").trim(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = slot.time.substringAfter("–").trim(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Timeline dot + line
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(20.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = when (slot.type) {
                            "Lab" -> MaterialTheme.colorScheme.tertiary
                            "Tutorial" -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(10.dp)
                    ) {}
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Subject info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = slot.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = slot.room,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = when (slot.type) {
                                "Lab" -> MaterialTheme.colorScheme.tertiaryContainer
                                "Tutorial" -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.primaryContainer
                            }
                        ) {
                            Text(
                                text = slot.type,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            if (index < slots.lastIndex) {
                Divider(
                    modifier = Modifier.padding(start = 92.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  WIDGET 3: UPCOMING EXAMS (STUB)
 * ═══════════════════════════════════════════════════════════ */

@Composable
private fun UpcomingExamsWidget(exams: List<UpcomingExam>) {
    DashboardCard(
        title = "Upcoming Exams",
        icon = Icons.Default.Quiz
    ) {
        exams.forEach { exam ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Countdown badge
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = when {
                        exam.daysLeft <= 7 -> MaterialTheme.colorScheme.errorContainer
                        exam.daysLeft <= 14 -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.size(52.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "${exam.daysLeft}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                exam.daysLeft <= 7 -> MaterialTheme.colorScheme.onErrorContainer
                                exam.daysLeft <= 14 -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                        Text(
                            text = "days",
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                exam.daysLeft <= 7 -> MaterialTheme.colorScheme.onErrorContainer
                                exam.daysLeft <= 14 -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exam.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = exam.date,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = exam.type,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  WIDGET 4: QUICK ACTIONS GRID (ROLE-DEPENDENT)
 * ═══════════════════════════════════════════════════════════ */

@Composable
private fun QuickActionsWidget(
    currentUser: UserEntity,
    onAction: (String) -> Unit
) {
    data class QuickAction(val icon: ImageVector, val label: String, val route: String)

    val actions = when (currentUser.role) {
        Role.HOD -> listOf(
            QuickAction(Icons.Default.Checklist, "Mark Attendance", "stub"),
            QuickAction(Icons.Default.MenuBook, "Manage Courses", "stub"),
            QuickAction(Icons.Default.People, "Student Details", "stub"),
            QuickAction(Icons.Default.Send, "Apply Leave", "leave_form"),
            QuickAction(Icons.Default.Description, "My Forms", "form_submission/ADMISSION")
        )
        Role.DEAN, Role.ACADS_ADMIN -> listOf(
            QuickAction(Icons.Default.Assessment, "Attendance Report", "stub"),
            QuickAction(Icons.Default.Assignment, "Course Allocations", "stub"),
            QuickAction(Icons.Default.People, "Employee Directory", "employee_directory"),
            QuickAction(Icons.Default.Build, "Form Builder", "form_builder"),
            QuickAction(Icons.Default.Newspaper, "Post News", "create_news")
        )
        else -> listOf(      // EMPLOYEE and default
            QuickAction(Icons.Default.Description, "Admission Form", "form_submission/ADMISSION"),
            QuickAction(Icons.Default.AccountBalance, "Payroll Form", "form_submission/PAYROLL"),
            QuickAction(Icons.Default.Send, "Apply Leave", "leave_form"),
            QuickAction(Icons.Default.Newspaper, "News Feed", "news")
        )
    }

    DashboardCard(
        title = "Quick Actions",
        icon = Icons.Default.Bolt
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            actions.forEach { action ->
                FilledTonalButton(
                    onClick = {
                        if (action.route != "stub") onAction(action.route)
                    },
                    modifier = Modifier.height(48.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Icon(action.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(action.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  REUSABLE DASHBOARD CARD WRAPPER
 * ═══════════════════════════════════════════════════════════ */

@Composable
private fun DashboardCard(
    title: String,
    icon: ImageVector,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (actionLabel != null && onAction != null) {
                    TextButton(onClick = onAction) {
                        Text(actionLabel, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

/* ═══════════════════════════════════════════════════════════
 *  HELPER: Map icon string to ImageVector
 * ═══════════════════════════════════════════════════════════ */

private fun getQuickLinkIcon(iconName: String): ImageVector {
    return when (iconName) {
        "person_search" -> Icons.Default.PersonSearch
        "school" -> Icons.Default.School
        "checklist" -> Icons.Default.Checklist
        "assignment" -> Icons.Default.Assignment
        "newspaper" -> Icons.Default.Newspaper
        "people" -> Icons.Default.People
        "edit_note" -> Icons.Default.EditNote
        "build" -> Icons.Default.Build
        "article" -> Icons.Default.Article
        "report" -> Icons.Default.Assessment
        "course" -> Icons.Default.MenuBook
        "mark_attendance" -> Icons.Default.Checklist
        else -> Icons.Default.Link
    }
}
