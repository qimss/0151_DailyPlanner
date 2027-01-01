package com.example.dailyplanner.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.dailyplanner.R
import com.example.dailyplanner.helper.validateDailySchedule
import com.example.dailyplanner.modeldata.UpdateProfileRequest
import com.example.dailyplanner.modeldata.User
import com.example.dailyplanner.view.components.ConfirmDialog
import com.example.dailyplanner.view.components.PasswordConfirmDialog
import com.example.dailyplanner.view.components.TimePickerField
import com.example.dailyplanner.viewmodel.AuthViewModel
import java.net.URLEncoder

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showDeletePasswordDialog by remember { mutableStateOf(false) }
    var fabExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = dimensionResource(R.dimen.screen_padding),
                    end = dimensionResource(R.dimen.screen_padding),
                    top = dimensionResource(R.dimen.spacing_md),
                    bottom = dimensionResource(R.dimen.list_bottom_padding_fab)
                )
        ) {
            Text(
                text = stringResource(R.string.title_profile),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

        uiState.successMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(
                    text = msg,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        uiState.errorMessage?.let { err ->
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

        if (uiState.isLoading && uiState.user == null) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val user = uiState.user
            if (user != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(56.dp)
                        ) {
                            val seed = URLEncoder.encode(user.nickname, "UTF-8")
                            AsyncImage(
                                model = "https://api.dicebear.com/9.x/thumbs/png?seed=$seed",
                                contentDescription = "Avatar ${user.nickname}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = user.nickname,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Preferensi Jam",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Jam Tidur & Bangun",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        TimeInfoRow("Jam Bangun", user.wakeTime.take(5))
                        TimeInfoRow("Jam Tidur", user.sleepTime.take(5))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Jam Produktif",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TimeInfoRow("Mulai", user.productiveStart.take(5))
                        TimeInfoRow("Selesai", user.productiveEnd.take(5))
                    }
                }
            }
        }
        }

        AnimatedVisibility(
            visible = fabExpanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { fabExpanded = false }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(
                visible = fabExpanded,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.user != null) {
                        ProfileFabAction(
                            label = stringResource(R.string.action_edit_profile),
                            icon = Icons.Default.Edit,
                            onClick = {
                                fabExpanded = false
                                viewModel.clearMessages()
                                showEditDialog = true
                            }
                        )
                        ProfileFabAction(
                            label = stringResource(R.string.action_change_password),
                            icon = Icons.Default.Lock,
                            onClick = {
                                fabExpanded = false
                                viewModel.clearMessages()
                                showChangePasswordDialog = true
                            }
                        )
                    }
                    ProfileFabAction(
                        label = stringResource(R.string.action_logout),
                        icon = Icons.AutoMirrored.Filled.Logout,
                        onClick = {
                            fabExpanded = false
                            showLogoutDialog = true
                        }
                    )
                    ProfileFabAction(
                        label = stringResource(R.string.action_delete_account),
                        icon = Icons.Default.DeleteForever,
                        isDestructive = true,
                        onClick = {
                            fabExpanded = false
                            viewModel.clearMessages()
                            showDeleteConfirmDialog = true
                        }
                    )
                }
            }

            FloatingActionButton(
                shape = CircleShape,
                onClick = { fabExpanded = !fabExpanded }
            ) {
                Icon(
                    imageVector = if (fabExpanded) Icons.Default.Close else Icons.Default.Settings,
                    contentDescription = if (fabExpanded) "Tutup menu profil" else "Menu profil"
                )
            }
        }
    }

    if (showEditDialog && uiState.user != null) {
        EditProfileDialog(
            user = uiState.user!!,
            isLoading = uiState.isLoading,
            serverError = uiState.errorMessage,
            onDismiss = {
                showEditDialog = false
                viewModel.clearMessages()
            },
            onSave = { req ->
                viewModel.updateProfile(req) {
                    showEditDialog = false
                }
            }
        )
    }

    if (showChangePasswordDialog && uiState.user != null) {
        ChangePasswordDialog(
            isLoading = uiState.isLoading,
            serverError = uiState.errorMessage,
            onDismiss = {
                showChangePasswordDialog = false
                viewModel.clearMessages()
            },
            onSave = { currentPassword, newPassword ->
                viewModel.changePassword(
                    currentPassword = currentPassword,
                    newPassword = newPassword
                ) {
                    showChangePasswordDialog = false
                    onNavigateToLogin()
                }
            }
        )
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Log Out",
            message = "Yakin ingin keluar dari akun?",
            confirmText = "Ya, Keluar",
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onLoggedOut = onNavigateToLogin)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showDeleteConfirmDialog) {
        ConfirmDialog(
            title = "Hapus Akun",
            message = "Yakin Hapus Akun? Seluruh jadwal, tugas, dan riwayat evaluasimu akan terhapus permanen.",
            confirmText = "Ya",
            dismissText = "Tidak",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirmDialog = false
                showDeletePasswordDialog = true
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }

    if (showDeletePasswordDialog) {
        PasswordConfirmDialog(
            title = "Verifikasi Password",
            message = "Masukkan password akunmu untuk mengonfirmasi penghapusan permanen.",
            confirmText = "Hapus Akun",
            onConfirm = { password ->
                showDeletePasswordDialog = false
                viewModel.deleteAccount(password, onDeleted = onNavigateToLogin)
            },
            onDismiss = { showDeletePasswordDialog = false }
        )
    }
}

@Composable
private fun ProfileFabAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = if (isDestructive) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            shadowElevation = 4.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isDestructive) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        SmallFloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = if (isDestructive) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
            contentColor = if (isDestructive) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    }
}

@Composable
private fun TimeInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "$value WIB", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EditProfileDialog(
    user: User,
    isLoading: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSave: (UpdateProfileRequest) -> Unit
) {
    var nickname by remember { mutableStateOf(user.nickname) }
    var wakeTime by remember { mutableStateOf(user.wakeTime.take(5)) }
    var sleepTime by remember { mutableStateOf(user.sleepTime.take(5)) }
    var productiveStart by remember { mutableStateOf(user.productiveStart.take(5)) }
    var productiveEnd by remember { mutableStateOf(user.productiveEnd.take(5)) }
    var localError by remember { mutableStateOf<String?>(null) }
    val nicknameMinError = stringResource(R.string.error_nickname_min)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(stringResource(R.string.action_edit_profile)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                (localError ?: serverError)?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it; localError = null },
                    label = { Text(stringResource(R.string.label_nickname)) },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimePickerField(wakeTime, { wakeTime = it; localError = null }, "Bangun", Modifier.weight(1f))
                    TimePickerField(sleepTime, { sleepTime = it; localError = null }, "Tidur", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimePickerField(productiveStart, { productiveStart = it; localError = null }, "Mulai Fokus", Modifier.weight(1f))
                    TimePickerField(productiveEnd, { productiveEnd = it; localError = null }, "Selesai Fokus", Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isLoading,
                onClick = {
                    val scheduleError = validateDailySchedule(
                        wakeTime = wakeTime,
                        sleepTime = sleepTime,
                        productiveStart = productiveStart,
                        productiveEnd = productiveEnd
                    )
                    when {
                        nickname.trim().length < 2 -> {
                            localError = nicknameMinError
                        }
                        scheduleError != null -> {
                            localError = scheduleError
                        }
                        else -> {
                            onSave(
                                UpdateProfileRequest(
                                    nickname = nickname.trim(),
                                    wakeTime = wakeTime,
                                    sleepTime = sleepTime,
                                    productiveStart = productiveStart,
                                    productiveEnd = productiveEnd
                                )
                            )
                        }
                    }
                }
            ) {
                Text(stringResource(R.string.action_save_changes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun ChangePasswordDialog(
    isLoading: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSave: (currentPassword: String, newPassword: String) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    val passwordMinError = stringResource(R.string.error_password_min)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(stringResource(R.string.action_change_password)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                (localError ?: serverError)?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it; localError = null },
                    label = { Text("Password Lama") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md_compact)))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; localError = null },
                    label = { Text("Password Baru (min. 6)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md_compact)))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; localError = null },
                    label = { Text("Konfirmasi Password Baru") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isLoading,
                onClick = {
                    when {
                        currentPassword.isEmpty() -> {
                            localError = "Password lama wajib diisi."
                        }
                        newPassword.length < 6 -> {
                            localError = passwordMinError
                        }
                        newPassword != confirmPassword -> {
                            localError = "Konfirmasi password baru tidak cocok."
                        }
                        else -> onSave(currentPassword, newPassword)
                    }
                }
            ) {
                Text("Simpan Password")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}