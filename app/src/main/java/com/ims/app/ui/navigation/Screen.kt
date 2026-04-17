package com.ims.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Main : Screen("main")
    object Dashboard : Screen("dashboard")
    object HR : Screen("hr")
    object News : Screen("news")
    object LeaveForm : Screen("leave_form")
    object CreateNews : Screen("create_news")
    object NewsDetail : Screen("news_detail/{postId}") {
        fun createRoute(postId: Int) = "news_detail/$postId"
    }
    object FormBuilder : Screen("form_builder")
    object FormSubmission : Screen("form_submission/{formType}") {
        fun createRoute(formType: String) = "form_submission/$formType"
    }
    object EmployeeDirectory : Screen("employee_directory")
    object EmployeeProfile : Screen("employee_profile/{userId}") {
        fun createRoute(userId: Int) = "employee_profile/$userId"
    }
}
