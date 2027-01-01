package com.example.dailyplanner.view.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.dailyplanner.R

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String? = null,
    dismissText: String? = null,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val resolvedConfirm = confirmText ?: stringResource(R.string.action_yes)
    val resolvedDismiss = dismissText ?: stringResource(R.string.action_cancel)
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = resolvedConfirm,
                    color = if (isDestructive) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(resolvedDismiss)
            }
        }
    )
}

@Composable
fun PasswordConfirmDialog(
    title: String,
    message: String,
    confirmText: String? = null,
    dismissText: String? = null,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val resolvedConfirm = confirmText ?: stringResource(R.string.action_delete)
    val resolvedDismiss = dismissText ?: stringResource(R.string.action_cancel)
    val passwordRequiredMessage = stringResource(R.string.error_password_required)
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(title) },
        text = {
            Column {
                Text(message)
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null },
                    label = { Text(stringResource(R.string.label_password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )
                localError?.let {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm_compact)))
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (password.isBlank()) {
                        localError = passwordRequiredMessage
                    } else {
                        onConfirm(password)
                    }
                }
            ) {
                Text(resolvedConfirm, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(resolvedDismiss)
            }
        }
    )
}