package com.example.interbank.feature.accounts.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.interbank.core.ui.ErrorDialog
import com.example.interbank.core.ui.FullScreenLoader
import com.example.interbank.core.ui.InlineErrorItem
import com.example.interbank.feature.accounts.domain.Account

/**
 * Accounts screen composable — the home screen for logged-in users.
 *
 * Responsibilities:
 * - Trigger session validation on entry via [AccountsViewModel.validateSession]
 * - Render account list, pull-to-refresh, error states purely from [AccountsUiState]
 * - Forward navigation callbacks to the caller (never constructs routes directly)
 *
 * @param onNavigateToDetail Called when the user taps an account; resolved by the NavHost
 * @param onNavigateToLogin Called with a message when session expires; resolved by the NavHost
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    onNavigateToDetail: (Account) -> Unit,
    onNavigateToLogin: (String) -> Unit,
    viewModel: AccountsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Session validation + initial load triggered once per composition lifecycle
    LaunchedEffect(Unit) {
        viewModel.validateSession()
    }

    // Collect one-shot effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AccountsEffect.NavigateToDetail -> onNavigateToDetail(effect.account)
                is AccountsEffect.NavigateToLogin -> onNavigateToLogin(effect.message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mis Cuentas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Pull-to-refresh wraps the account list content
            // Refresh gesture is disabled while isLoading or isRefreshing
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = {
                    if (!uiState.isLoading && !uiState.isRefreshing) {
                        viewModel.processIntent(AccountsIntent.RefreshAccounts)
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                if (uiState.accounts.isEmpty() && uiState.errorMessage != null) {
                    // Inline error item shown when list is empty and there is an error
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        InlineErrorItem(message = uiState.errorMessage!!)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.accounts,
                            key = { it.accountId }
                        ) { account ->
                            AccountCard(
                                account = account,
                                onClick = {
                                    viewModel.processIntent(AccountsIntent.SelectAccount(account))
                                }
                            )
                        }
                    }
                }
            }

            // Fullscreen loader overlays everything during initial load
            FullScreenLoader(isLoading = uiState.isLoading)
        }

        // Error dialog — data-driven by ErrorDialogConfig
        if (uiState.showErrorDialog && uiState.errorDialogConfig != null) {
            val config = uiState.errorDialogConfig!!
            val isInitialLoadError = config.buttonText == "Reintentar"

            ErrorDialog(
                title = config.title,
                message = config.message,
                buttonText = config.buttonText,
                onAction = {
                    if (isInitialLoadError) {
                        viewModel.processIntent(AccountsIntent.RetryLoad)
                    } else {
                        viewModel.processIntent(AccountsIntent.DismissError)
                    }
                },
                onDismiss = {
                    viewModel.processIntent(AccountsIntent.DismissError)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountCard(
    account: Account,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = account.accountName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = account.accountNumber,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = account.currency,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formatBalance(account.balance),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (account.balance < 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

private fun formatBalance(balance: Double): String {
    val sign = if (balance < 0) "-" else ""
    val absValue = Math.abs(balance)
    return "$sign${String.format("%.2f", absValue)}"
}
