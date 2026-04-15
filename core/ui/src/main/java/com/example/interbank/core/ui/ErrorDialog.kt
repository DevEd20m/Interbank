package com.example.interbank.core.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Configurable error dialog for displaying error messages with an action button.
 *
 * @param message The error message to display.
 * @param buttonText The text on the action button.
 * @param onAction Callback invoked when the action button is clicked.
 * @param modifier Optional modifier.
 * @param title Optional dialog title.
 * @param onDismiss Callback invoked when the dialog is dismissed. Defaults to [onAction].
 */
@Composable
fun ErrorDialog(
    message: String,
    buttonText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismiss: () -> Unit = onAction
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = title?.let {
            { Text(text = it, style = MaterialTheme.typography.headlineMedium) }
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onAction()
            }) {
                Text(
                    text = buttonText,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        modifier = modifier
    )
}
