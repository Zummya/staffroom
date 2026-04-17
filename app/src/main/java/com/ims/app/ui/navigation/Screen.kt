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
}
