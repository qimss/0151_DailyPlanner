package com.example.dailyplanner.view.routine

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.dailyplanner.R
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dailyplanner.modeldata.Routine
import com.example.dailyplanner.modeldata.RoutineConstants
import com.example.dailyplanner.view.components.ConfirmDialog
import com.example.dailyplanner.view.components.TimePickerField
import com.example.dailyplanner.viewmodel.RoutineViewModel

@Composable
fun RoutineScreen(
    viewModel: RoutineViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingRoutine by remember { mutableStateOf<Routine?>(null) }
    var deletingRoutine by remember { mutableStateOf<Routine?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadRoutines()
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        if (!showFormDialog) {
            uiState.errorMessage?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearMessages()
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                shape = CircleShape,
                onClick = {
                    viewModel.clearMessages()
                    editingRoutine = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Jadwal Rutin")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Jadwal Tetap Mingguan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Cari rutinitas...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedCategory == null,
                            onClick = { viewModel.selectCategory(null) },
                            label = { Text("Semua") }
                        )
                    }
                    items(RoutineConstants.CATEGORIES) { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category) }
                        )
                    }
                }
            }

            val selectedTabIndex = RoutineConstants.DAYS.indexOf(uiState.selectedDay).coerceAtLeast(0)
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                edgePadding = 16.dp
            ) {
                RoutineConstants.DAYS.forEach { day ->
                    Tab(
                        selected = uiState.selectedDay == day,
                        onClick = { viewModel.selectDay(day) },
                        text = { Text(day) }
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.routines.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada jadwal rutin",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.routines, key = { it.id }) { routine ->
                            RoutineCard(
                                routine = routine,
                                onEdit = {
                                    viewModel.clearMessages()
                                    editingRoutine = routine
                                    showFormDialog = true
                                },
                                onDelete = { deletingRoutine = routine }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        RoutineFormDialog(
            initialRoutine = editingRoutine,
            defaultDay = uiState.selectedDay,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onDismiss = {
                viewModel.clearMessages()
                showFormDialog = false
                editingRoutine = null
            },
            onSave = { title, category, day, startTime, endTime, location ->
                val target = editingRoutine
                if (target == null) {
                    viewModel.createRoutine(
                        title = title,
                        category = category,
                        dayOfWeek = day,
                        startTime = startTime,
                        endTime = endTime,
                        location = location,
                        onSuccess = {
                            showFormDialog = false
                            editingRoutine = null
                        }
                    )
                } else {
                    viewModel.updateRoutine(
                        id = target.id,
                        title = title,
                        category = category,
                        dayOfWeek = day,
                        startTime = startTime,
                        endTime = endTime,
                        location = location,
                        onSuccess = {
                            showFormDialog = false
                            editingRoutine = null
                        }
                    )
                }
            }
        )
    }

    deletingRoutine?.let { routine ->
        ConfirmDialog(
            title = "Hapus Jadwal Rutin",
            message = "Yakin ingin menghapus jadwal ini?",
            confirmText = "Hapus",
            dismissText = stringResource(R.string.action_cancel),
            isDestructive = true,
            onConfirm = {
                deletingRoutine = null
                viewModel.deleteRoutine(routine.id)
            },
            onDismiss = { deletingRoutine = null }
        )
    }
}

@Composable
private fun RoutineCard(
    routine: Routine,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = routine.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${formatTimeDisplay(routine.startTime)} - ${formatTimeDisplay(routine.endTime)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (!routine.location.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = routine.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Jadwal")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus Jadwal",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineFormDialog(
    initialRoutine: Routine?,
    defaultDay: String,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        location: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialRoutine?.title.orEmpty()) }
    var category by remember { mutableStateOf(initialRoutine?.category ?: RoutineConstants.CATEGORIES.first()) }
    var dayOfWeek by remember { mutableStateOf(initialRoutine?.dayOfWeek ?: defaultDay) }
    var startTime by remember { mutableStateOf(formatTimeDisplay(initialRoutine?.startTime ?: "08:00")) }
    var endTime by remember { mutableStateOf(formatTimeDisplay(initialRoutine?.endTime ?: "09:40")) }
    var location by remember { mutableStateOf(initialRoutine?.location.orEmpty()) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Text(
                text = if (initialRoutine == null) "Tambah Jadwal Rutin" else "Ubah Jadwal Rutin",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; localError = null },
                    label = { Text("Judul Kegiatan") },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RoutineConstants.CATEGORIES) { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item) }
                        )
                    }
                }

                Text("Hari", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RoutineConstants.DAYS) { day ->
                        FilterChip(
                            selected = dayOfWeek == day,
                            onClick = { dayOfWeek = day },
                            label = { Text(day) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimePickerField(
                        value = startTime,
                        onValueChange = { startTime = it; localError = null },
                        label = "Mulai",
                        modifier = Modifier.weight(1f)
                    )
                    TimePickerField(
                        value = endTime,
                        onValueChange = { endTime = it; localError = null },
                        label = "Selesai",
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi (opsional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )

                val displayError = localError ?: serverError
                if (!displayError.isNullOrBlank()) {
                    Text(
                        text = displayError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    when {
                        title.isBlank() -> localError = "Judul kegiatan wajib diisi."
                        toMinutes(endTime) <= toMinutes(startTime) ->
                            localError = "Jam selesai harus lebih besar dari jam mulai."
                        else -> {
                            localError = null
                            onSave(title, category, dayOfWeek, startTime, endTime, location)
                        }
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.action_save))
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

private fun formatTimeDisplay(time: String): String {
    return if (time.length >= 5) time.substring(0, 5) else time
}

private fun toMinutes(time: String): Int {
    val parts = time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return hour * 60 + minute
}