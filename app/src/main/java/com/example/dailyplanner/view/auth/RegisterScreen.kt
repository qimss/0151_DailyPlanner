package com.example.dailyplanner.view.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.dailyplanner.R
import com.example.dailyplanner.helper.validateDailySchedule
import com.example.dailyplanner.view.components.TimePickerField
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dailyplanner.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val registerRequiredError = stringResource(R.string.error_register_required)
    val passwordMinError = stringResource(R.string.error_password_min)

    var nickname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var wakeTime by remember { mutableStateOf("06:00") }
    var sleepTime by remember { mutableStateOf("22:00") }
    var productiveStart by remember { mutableStateOf("06:59") }
    var productiveEnd by remember { mutableStateOf("21:59") }

    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.auth_screen_padding))
    ) {
        Text(
            text = stringResource(R.string.title_register),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Atur akun & preferensi jam biologismu sebagai acuan AI",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        val displayError = localError ?: uiState.errorMessage
        displayError?.let { err ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(
                    text = err,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it; localError = null },
            label = { Text(stringResource(R.string.label_nickname)) },
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentType = ContentType.Username }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                localError = null
                if (it.contains("@") && it.contains(".")) {
                    viewModel.checkEmailAvailability(it.trim())
                }
            },
            label = { Text(stringResource(R.string.label_email)) },
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            supportingText = {
                when (uiState.isEmailAvailable) {
                    true -> Text("Email tersedia", color = MaterialTheme.colorScheme.primary)
                    false -> Text("Email sudah terdaftar", color = MaterialTheme.colorScheme.error)
                    null -> {}
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentType = ContentType.EmailAddress }
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text(stringResource(R.string.label_password_min)) },
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Preferensi Jam Biologis & Produktif",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimePickerField(
                value = wakeTime,
                onValueChange = { wakeTime = it; localError = null },
                label = stringResource(R.string.label_wake_time),
                modifier = Modifier.weight(1f)
            )
            TimePickerField(
                value = sleepTime,
                onValueChange = { sleepTime = it; localError = null },
                label = stringResource(R.string.label_sleep_time),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))) {
            TimePickerField(
                value = productiveStart,
                onValueChange = { productiveStart = it; localError = null },
                label = stringResource(R.string.label_productive_start),
                modifier = Modifier.weight(1f)
            )
            TimePickerField(
                value = productiveEnd,
                onValueChange = { productiveEnd = it; localError = null },
                label = stringResource(R.string.label_productive_end),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Catatan",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Catatan",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pilih rentang jam fokus terbaikmu (di luar jam kuliah). AI akan memprioritaskan tugas berat & belajar di jam ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val scheduleError = validateDailySchedule(
                    wakeTime = wakeTime,
                    sleepTime = sleepTime,
                    productiveStart = productiveStart,
                    productiveEnd = productiveEnd
                )
                when {
                    nickname.isBlank() || email.isBlank() || password.isBlank() -> {
                        localError = registerRequiredError
                    }
                    password.length < 6 -> {
                        localError = passwordMinError
                    }
                    scheduleError != null -> {
                        localError = scheduleError
                    }
                    else -> {
                        viewModel.register(
                            nickname = nickname.trim(),
                            email = email.trim(),
                            password = password,
                            wakeTime = wakeTime,
                            sleepTime = sleepTime,
                            productiveStart = productiveStart,
                            productiveEnd = productiveEnd,
                            onSuccess = onNavigateToLogin
                        )
                    }
                }
            },
            enabled = !uiState.isLoading,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.action_register))
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.prompt_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.action_login),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(id = R.color.register_color),
                modifier = Modifier.clickable {
                    viewModel.clearMessages()
                    onNavigateToLogin()
                }
            )
        }
    }
}