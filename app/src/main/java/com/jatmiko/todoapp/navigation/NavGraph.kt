package com.jatmiko.todoapp.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jatmiko.todoapp.ui.theme.LoginScreen
import com.jatmiko.todoapp.ui.theme.RegisterScreen
import com.jatmiko.todoapp.ui.theme.TodoListScreen
import com.jatmiko.todoapp.ViewModel.AuthViewModel
import com.jatmiko.todoapp.ViewModel.TodoViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val TODOS = "todos"
}

@Composable
fun AppNavigation(contentPadding: PaddingValues = PaddingValues(0.dp)) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val todoViewModel: TodoViewModel = viewModel()

    val startDestination = if (authViewModel.isLoggedIn) Routes.TODOS else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.padding(contentPadding)
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.TODOS) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.TODOS) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.TODOS) {
            TodoListScreen(
                todoViewModel = todoViewModel,
                authViewModel = authViewModel,
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}