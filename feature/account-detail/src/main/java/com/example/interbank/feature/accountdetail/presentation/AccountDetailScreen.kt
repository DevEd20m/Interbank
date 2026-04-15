package com.example.interbank.feature.accountdetail.presentation

import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.interbank.core.navigation.Route
import com.example.interbank.core.ui.ErrorDialog
import com.example.interbank.core.ui.FullScreenLoader
import com.example.interbank.core.ui.InlineErrorItem
import com.example.interbank.feature.accountdetail.domain.Movement
import java.util.Locale

/**
 * Account Detail screen — shows account header + movements list.
 *
 * Validates session on entry, loads movements, supports pull-to-refresh.
 * Share action launches Android's native ShareSheet via [Intent.ACTION_SEND].
 *
 * @param navArgs Route arguments containing account data.
 * @param onNavigateToLogin Called when session expires; NavHost clears back stack.
 * @param onNavigateBack Called when the user presses the back arrow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    navArgs: Route.AccountDetail,
    onNavigateToLogin: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AccountDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Session validation + initial load on first composition
    LaunchedEffect(Unit) {
        viewModel.validateSession()
    }

    // Collect one-shot effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AccountDetailEffect.ShareText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    context.startActivity(
                        Intent.createChooser(shareIntent, "Compartir información de cuenta")
                    )
                }
                is AccountDetailEffect.NavigateToLogin -> onNavigateToLogin(effect.message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detalle de cuenta",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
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
            Column(modifier = Modifier.fillMaxSize()) {
                // ---- Account Header Card ----
                AccountHeaderCard(
                    accountName = navArgs.accountName,
                    accountNumber = navArgs.accountNumber,
                    balance = navArgs.balance,
                    onCopiar = { viewModel.processIntent(AccountDetailIntent.ShareAccountInfo) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )

                // ---- Movimientos Section ----
                Text(
                    text = "Movimientos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = {
                        if (!uiState.isLoading && !uiState.isRefreshing) {
                            viewModel.processIntent(AccountDetailIntent.RefreshMovements)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    if (uiState.movements.isEmpty() && uiState.errorMessage != null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            InlineErrorItem(message = uiState.errorMessage!!)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = uiState.movements,
                                key = { it.movementId }
                            ) { movement ->
                                MovementRow(movement = movement, currency = "S/")
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }

            // Fullscreen loader during initial load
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
                        viewModel.processIntent(AccountDetailIntent.RetryLoad)
                    } else {
                        viewModel.processIntent(AccountDetailIntent.DismissError)
                    }
                },
                onDismiss = {
                    viewModel.processIntent(AccountDetailIntent.DismissError)
                }
            )
        }
    }
}

@Composable
private fun AccountHeaderCard(
    accountName: String,
    accountNumber: String,
    balance: Double,
    onCopiar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = accountName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatDisplayBalance(balance),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Número de cuenta",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = accountNumber,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Button(
                    onClick = onCopiar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(text = "Copiar")
                }
            }
        }
    }
}

@Composable
private fun MovementRow(
    movement: Movement,
    currency: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: description + date
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movement.description,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = movement.date,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Right: amount colored by sign
        val isPositive = movement.amount >= 0
        val displayAmount = formatMovementAmount(currency, movement.amount)
        Text(
            text = displayAmount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (isPositive) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.error
            }
        )
    }
}

private fun formatDisplayBalance(balance: Double): String {
    val sign = if (balance < 0) "-" else ""
    val abs = Math.abs(balance)
    return "S/ $sign${String.format(Locale.US, "%,.2f", abs)}"
}

private fun formatMovementAmount(currency: String, amount: Double): String {
    val sign = if (amount >= 0) "+" else "-"
    val abs = Math.abs(amount)
    return "$currency $sign${String.format(Locale.US, "%.2f", abs)}"
}
