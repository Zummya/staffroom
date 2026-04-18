package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.NewsEntity
import kotlinx.coroutines.flow.*

/**
 * Single data class for a mock time-table slot.
 */
data class TimeSlot(
    val time: String,
    val subject: String,
    val room: String,
    val type: String       // "Lecture", "Lab", "Tutorial"
)

/**
 * Single data class for a mock upcoming exam.
 */
data class UpcomingExam(
    val subject: String,
    val date: String,
    val daysLeft: Int,
    val type: String       // "Mid-term", "Final", "Quiz"
)

/**
 * A quick-link item for the global search bar.
 */
data class QuickLink(
    val icon: String,       // icon name hint for the UI
    val title: String,
    val subtitle: String,
    val route: String       // navigation target or "stub"
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val newsDao = (application as IMSApplication).database.newsDao()

    /* ── Real data: latest 3 news from Room DB ─────────────── */
    val latestNews: StateFlow<List<NewsEntity>> = newsDao.getAll()
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /* ── Mock data: today's timetable ──────────────────────── */
    val todayTimeTable: List<TimeSlot> = listOf(
        TimeSlot("09:00 – 09:50", "Data Structures & Algorithms", "Room 301", "Lecture"),
        TimeSlot("10:00 – 10:50", "Operating Systems", "Room 204", "Lecture"),
        TimeSlot("11:00 – 12:30", "DBMS Lab", "Lab 102", "Lab"),
        TimeSlot("14:00 – 14:50", "Software Engineering", "Room 301", "Lecture"),
        TimeSlot("15:00 – 15:50", "Computer Networks", "Room 110", "Tutorial")
    )

    /* ── Mock data: upcoming exams ─────────────────────────── */
    val upcomingExams: List<UpcomingExam> = listOf(
        UpcomingExam("Data Structures & Algorithms", "Apr 25, 2026", 7, "Mid-term"),
        UpcomingExam("Operating Systems", "Apr 28, 2026", 10, "Mid-term"),
        UpcomingExam("Computer Networks", "May 5, 2026", 17, "Quiz")
    )

    /* ── Global search: mock quick-links + live news titles ── */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val mockQuickLinks = listOf(
        QuickLink("person_search", "Search Student: John Doe", "Student Directory", "stub"),
        QuickLink("school", "Go to Course: CS101", "Course Details", "stub"),
        QuickLink("checklist", "View Attendance", "Attendance Module", "stub"),
        QuickLink("assignment", "View Exam Schedule", "Exams Module", "stub"),
        QuickLink("newspaper", "Browse News", "News Feed", "news"),
        QuickLink("people", "Employee Directory", "HR Module", "employee_directory"),
        QuickLink("edit_note", "Apply for Leave", "Leave Management", "leave_form"),
        QuickLink("build", "Form Builder", "Admin Tool", "form_builder"),
        QuickLink("mark_attendance", "Mark Attendance: CS201", "Stub", "stub"),
        QuickLink("report", "Global Attendance Report", "Admin Report", "stub"),
        QuickLink("course", "Course Allocations", "Dean Tool", "stub")
    )

    val searchResults: StateFlow<List<QuickLink>> = combine(
        _searchQuery,
        latestNews
    ) { query, news ->
        if (query.isBlank()) return@combine emptyList()

        val q = query.lowercase().trim()

        // Filter mock quick-links
        val linkResults = mockQuickLinks.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }

        // Filter real news titles and convert to QuickLinks
        val newsResults = news.filter {
            it.title.lowercase().contains(q) || it.body.lowercase().contains(q)
        }.map { newsItem ->
            QuickLink(
                icon = "article",
                title = "News: ${newsItem.title}",
                subtitle = "Published news article",
                route = "news_detail/${newsItem.postId}"
            )
        }

        (linkResults + newsResults).take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
