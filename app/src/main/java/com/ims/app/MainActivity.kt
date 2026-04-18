package com.ims.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.ui.screens.LoginScreen
import com.ims.app.ui.screens.MainScreen
import com.ims.app.ui.theme.IMSTheme
import com.ims.app.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IMSTheme {
                val authViewModel: AuthViewModel = viewModel()
                val leaveViewModel: LeaveViewModel = viewModel()
                val payrollViewModel: PayrollViewModel = viewModel()
                val newsViewModel: NewsViewModel = viewModel()
                val commentViewModel: CommentViewModel = viewModel()
                val formViewModel: FormViewModel = viewModel()
                val directoryViewModel: EmployeeDirectoryViewModel = viewModel()
                val dashboardViewModel: DashboardViewModel = viewModel()

                val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
                val currentUser by authViewModel.currentUser.collectAsState()

                if (isLoggedIn && currentUser != null) {
                    MainScreen(
                        currentUser = currentUser!!,
                        authViewModel = authViewModel,
                        leaveViewModel = leaveViewModel,
                        payrollViewModel = payrollViewModel,
                        newsViewModel = newsViewModel,
                        commentViewModel = commentViewModel,
                        formViewModel = formViewModel,
                        directoryViewModel = directoryViewModel,
                        dashboardViewModel = dashboardViewModel,
                        onLogout = { authViewModel.logout() }
                    )
                } else {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onLoginSuccess = { /* handled by state */ }
                    )
                }
            }
        }
    }
}
