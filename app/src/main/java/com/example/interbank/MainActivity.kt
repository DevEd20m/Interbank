package com.example.interbank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.interbank.core.designsystem.theme.InterbankTheme
import com.example.interbank.core.navigation.Route
import com.example.interbank.feature.accounts.domain.Account
import com.example.interbank.feature.accounts.presentation.AccountsScreen
import com.example.interbank.feature.auth.presentation.LoginScreen
import com.example.interbank.feature.accountdetail.presentation.AccountDetailScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InterbankTheme {
                InterbankNavHost()
            }
        }
    }
}

@Composable
private fun InterbankNavHost() {
    val navController: NavHostController = rememberNavController()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Login,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Route.Login> {
                LoginScreen(
                    onNavigateToAccounts = {
                        navController.navigate(Route.Accounts) {
                            popUpTo(Route.Login) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<Route.Accounts> {
                AccountsScreen(
                    onNavigateToDetail = { account ->
                        navController.navigateToAccountDetail(account)
                    },
                    onNavigateToLogin = { _ ->
                        navController.navigateToLoginClearingStack()
                    }
                )
            }

            composable<Route.AccountDetail> { backStackEntry ->
                val detail: Route.AccountDetail = backStackEntry.toRoute<Route.AccountDetail>()
                AccountDetailScreen(
                    navArgs = detail,
                    onNavigateToLogin = { _ ->
                        navController.navigateToLoginClearingStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

/**
 * Navigates to [Route.AccountDetail], mapping the [Account] domain entity to route arguments.
 * Route construction is kept in the app module to preserve module boundaries —
 * feature:accounts only emits the domain entity via effect.
 */
private fun NavController.navigateToAccountDetail(account: Account) {
    navigate(
        Route.AccountDetail(
            accountId = account.accountId,
            accountName = account.accountName,
            accountNumber = account.accountNumber,
            balance = account.balance
        )
    )
}

/**
 * Navigates to Login and clears the entire back stack.
 * Used when session expiry is detected on a protected screen.
 */
private fun NavController.navigateToLoginClearingStack() {
    navigate(Route.Login) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}
