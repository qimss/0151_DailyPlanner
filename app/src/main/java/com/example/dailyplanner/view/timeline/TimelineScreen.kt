package com.example.dailyplanner.view.timeline

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dailyplanner.modeldata.Task
import com.example.dailyplanner.modeldata.TaskConstants
import com.example.dailyplanner.modeldata.TimelineItem
import com.example.dailyplanner.view.components.ConfirmDialog
import com.example.dailyplanner.view.components.TimePickerField
import com.example.dailyplanner.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TimelineScreen(
    viewModel: TaskViewModel
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var completingTask by remember { mutableStateOf<Task?>(null) }
    var deletingTask by remember { mutableStateOf<Task?>(null) }

    val hasActiveFilter = uiState.selectedCategory != null ||
            uiState.selectedStatus != null ||
            uiState.onlyAiRecommended ||
            uiState.searchQuery.isNotBlank()

    LaunchedEffect(Unit) {
        viewModel.loadTimeline()
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        if (!showFormDialog && completingTask == null) {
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
                onClick = {
                    viewModel.clearMessages()
                    editingTask = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Aktivitas")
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
                    text = "Linimasa Harian",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Date Navigator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewModel.selectDate(shiftIsoDate(uiState.selectedDate, -1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Hari sebelumnya")
                    }
                    Surface(
                        onClick = {
                            openDatePicker(context, uiState.selectedDate) { picked ->
                                viewModel.selectDate(picked)
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = buildString {
                                if (uiState.dayOfWeek.isNotBlank()) append("${uiState.dayOfWeek}, ")
                                append(uiState.selectedDate)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.selectDate(shiftIsoDate(uiState.selectedDate, 1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Hari berikutnya")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Cari aktivitas...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.onlyAiRecommended,
                            onClick = viewModel::toggleAiFilter,
                            label = { Text("AI") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                    items(TaskConstants.CATEGORIES) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.selectCategory(cat) },
                            label = { Text(cat) }
                        )
                    }
                    items(TaskConstants.STATUSES) { status ->
                        FilterChip(
                            selected = uiState.selectedStatus == status,
                            onClick = { viewModel.selectStatus(status) },
                            label = { Text(status) }
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (!hasActiveFilter) {
                if (uiState.timelineItems.isEmpty()) {
                    EmptyState("Belum ada jadwal pada tanggal ini.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.timelineItems,
                            key = { "${it.itemType}-${it.id}" }
                        ) { item ->
                            val fullTask = if (item.itemType == "task") {
                                uiState.tasks.find { it.id == item.id }
                            } else null

                            TimelineItemCard(
                                item = item,
                                onComplete = fullTask?.let { t ->
                                    {
                                        viewModel.clearMessages()
                                        completingTask = t
                                    }
                                },
                                onEdit = fullTask?.let { t ->
                                    {
                                        viewModel.clearMessages()
                                        editingTask = t
                                        showFormDialog = true
                                    }
                                },
                                onDelete = fullTask?.let { t ->
                                    { deletingTask = t }
                                }
                            )
                        }
                    }
                }
            } else {
                if (uiState.tasks.isEmpty()) {
                    EmptyState("Tidak ada aktivitas sesuai filter.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = uiState.tasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onComplete = {
                                    viewModel.clearMessages()
                                    completingTask = task
                                },
                                onEdit = {
                                    viewModel.clearMessages()
                                    editingTask = task
                                    showFormDialog = true
                                },
                                onDelete = { deletingTask = task }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        TaskFormDialog(
            initialTask = editingTask,
            defaultDate = uiState.selectedDate,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onDismiss = {
                showFormDialog = false
                editingTask = null
                viewModel.clearMessages()
            },
            onSubmit = { title, category, subType, scheduledDate, startTime, endTime, deadline ->
                val target = editingTask
                if (target == null) {
                    viewModel.createTask(
                        title = title,
                        category = category,
                        subType = subType,
                        goalId = null,
                        scheduledDate = scheduledDate,
                        startTime = startTime,
                        endTime = endTime,
                        deadline = deadline,
                        onSuccess = {
                            showFormDialog = false
                            editingTask = null
                        }
                    )
                } else {
                    viewModel.updateTask(
                        id = target.id,
                        title = title,
                        category = category,
                        subType = subType,
                        goalId = target.goalId,
                        scheduledDate = scheduledDate,
                        startTime = startTime,
                        endTime = endTime,
                        deadline = deadline,
                        status = target.status,
                        onSuccess = {
                            showFormDialog = false
                            editingTask = null
                        }
                    )
                }
            }
        )
    }

    completingTask?.let { task ->
        CompleteTaskDialog(
            task = task,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onDismiss = {
                completingTask = null
                viewModel.clearMessages()
            },
            onSubmit = { status, isSubmitted, distanceKm, pace, actualEndTime ->
                viewModel.completeTask(
                    id = task.id,
                    status = status,
                    isSubmitted = isSubmitted,
                    runDistanceKm = distanceKm,
                    runPace = pace,
                    overtimeMinutes = null,
                    actualEndTime = actualEndTime,
                    proofPhotoPath = task.proofPhotoPath,
                    onSuccess = { completingTask = null }
                )
            }
        )
    }

    deletingTask?.let { task ->
        ConfirmDialog(
            title = "Hapus Aktivitas",
            message = "Yakin hapus \"${task.title}\"?",
            confirmText = "Hapus",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTask(task.id)
                deletingTask = null
            },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TimelineItemCard(
    item: TimelineItem,
    onComplete: (() -> Unit)?,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val isRoutine = item.itemType == "routine"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRoutine) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.isAiRecommended == true) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Rekomendasi AI",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isRoutine) "Rutin • ${item.category}" else item.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!isRoutine) {
                    Spacer(modifier = Modifier.width(8.dp))
                    val statusText = item.status ?: "Belum Selesai"
                    val (badgeBg, badgeFg) = when (statusText) {
                        "Selesai" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        "Terlambat" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                        "Tidak Mengumpulkan" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${formatShortTime(item.startTime)} - ${formatShortTime(item.endTime)}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (!item.location.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = item.location, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (!isRoutine && onComplete != null && onEdit != null && onDelete != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (item.status != "Selesai") {
                        IconButton(onClick = onComplete) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selesaikan")
                        }
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: Task,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    TimelineItemCard(
        item = TimelineItem(
            itemType = "task",
            id = task.id,
            title = task.title,
            category = task.category,
            startTime = task.startTime,
            endTime = task.endTime,
            goalId = task.goalId,
            subType = task.subType,
            scheduledDate = task.scheduledDate,
            deadline = task.deadline,
            status = task.status,
            isAiRecommended = task.isAiRecommended
        ),
        onComplete = onComplete,
        onEdit = onEdit,
        onDelete = onDelete
    )
}

@Composable
private fun TaskFormDialog(
    initialTask: Task?,
    defaultDate: String,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        category: String,
        subType: String?,
        scheduledDate: String,
        startTime: String,
        endTime: String,
        deadline: String?
    ) -> Unit
) {
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }
    val todayMillis = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val isCreateMode = initialTask == null
    val initialDate = if (isCreateMode && defaultDate < todayIso) todayIso else defaultDate

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var category by remember { mutableStateOf(initialTask?.category ?: TaskConstants.CATEGORIES.first()) }
    var subType by remember { mutableStateOf(initialTask?.subType ?: "") }
    var scheduledDate by remember { mutableStateOf(initialTask?.scheduledDate ?: initialDate) }
    var startTime by remember { mutableStateOf(formatShortTime(initialTask?.startTime ?: "08:00")) }
    var endTime by remember { mutableStateOf(formatShortTime(initialTask?.endTime ?: "09:00")) }
    var deadlineDate by remember {
        mutableStateOf(initialTask?.deadline?.take(10) ?: initialDate)
    }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTask == null) "Tambah Aktivitas" else "Edit Aktivitas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; localError = null },
                    label = { Text("Judul") },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                if (isCreateMode) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TaskConstants.CATEGORIES) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat; localError = null },
                                label = { Text(cat) }
                            )
                        }
                    }
                } else {
                    FilterChip(
                        selected = true,
                        enabled = false,
                        onClick = {},
                        label = { Text(category) }
                    )
                }

                OutlinedTextField(
                    value = subType,
                    onValueChange = { subType = it },
                    label = { Text("Sub-tipe (opsional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                DatePickerField(
                    value = scheduledDate,
                    onValueChange = { scheduledDate = it; localError = null },
                    label = "Tanggal",
                    minDateMillis = if (isCreateMode) todayMillis else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                if (category == "Tugas Kampus") {
                    DatePickerField(
                        value = deadlineDate,
                        onValueChange = { deadlineDate = it; localError = null },
                        label = "Deadline",
                        minDateMillis = if (isCreateMode) todayMillis else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                (localError ?: serverError)?.let {
                    Text(
                        text = it,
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
                    if (title.isBlank()) {
                        localError = "Judul wajib diisi."
                        return@Button
                    }
                    if (isCreateMode && scheduledDate < todayIso) {
                        localError = "Tanggal tidak boleh kurang dari hari ini."
                        return@Button
                    }
                    if (isCreateMode && category == "Tugas Kampus" && deadlineDate < todayIso) {
                        localError = "Deadline tidak boleh kurang dari hari ini."
                        return@Button
                    }
                    if (endTime <= startTime) {
                        localError = "Jam selesai harus lebih besar dari jam mulai."
                        return@Button
                    }
                    val deadlineIso = if (category == "Tugas Kampus") {
                        "${deadlineDate}T23:59:00Z"
                    } else null
                    onSubmit(title, category, subType.ifBlank { null }, scheduledDate, startTime, endTime, deadlineIso)
                }
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun CompleteTaskDialog(
    task: Task,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        status: String,
        isSubmitted: Boolean?,
        distanceKm: Double?,
        pace: Double?,
        actualEndTime: String?
    ) -> Unit
) {
    var selectedStatus by remember { mutableStateOf("Selesai") }
    var distanceText by remember { mutableStateOf(task.runDistanceKm ?: "") }
    var paceText by remember { mutableStateOf(task.runPace ?: "") }
    var actualEndTime by remember { mutableStateOf(formatShortTime(task.endTime)) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Selesaikan Aktivitas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(task.title, fontWeight = FontWeight.SemiBold)

                if (task.category != "Hiburan Pribadi") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TaskConstants.COMPLETE_STATUSES) { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(status) }
                            )
                        }
                    }
                }

                if (task.category == "Lari") {
                    OutlinedTextField(
                        value = distanceText,
                        onValueChange = { distanceText = it; localError = null },
                        label = { Text("Jarak (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = paceText,
                        onValueChange = { paceText = it; localError = null },
                        label = { Text("Pace (menit/km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (task.category == "Hiburan Pribadi") {
                    TimePickerField(
                        value = actualEndTime,
                        onValueChange = { actualEndTime = it },
                        label = "Jam Selesai Aktual"
                    )
                }

                (localError ?: serverError)?.let {
                    Text(
                        text = it,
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
                    val distance = if (task.category == "Lari") {
                        distanceText.toDoubleOrNull() ?: run {
                            localError = "Jarak lari harus berupa angka."
                            return@Button
                        }
                    } else null
                    val pace = if (task.category == "Lari") {
                        paceText.toDoubleOrNull() ?: run {
                            localError = "Pace lari harus berupa angka."
                            return@Button
                        }
                    } else null

                    onSubmit(
                        selectedStatus,
                        if (task.category == "Tugas Kampus") selectedStatus != "Tidak Mengumpulkan" else null,
                        distance,
                        pace,
                        if (task.category == "Hiburan Pribadi") actualEndTime else null
                    )
                }
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minDateMillis: Long? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Pilih $label"
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(30.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    openDatePicker(context, value, minDateMillis, onValueChange)
                }
        )
    }
}

private fun formatShortTime(time: String): String {
    return if (time.length >= 5) time.substring(0, 5) else time
}

private fun shiftIsoDate(isoDate: String, days: Int): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.time = sdf.parse(isoDate) ?: return isoDate
        cal.add(Calendar.DAY_OF_MONTH, days)
        sdf.format(cal.time)
    } catch (_: Exception) {
        isoDate
    }
}

private fun openDatePicker(
    context: android.content.Context,
    isoDate: String,
    minDateMillis: Long? = null,
    onPicked: (String) -> Unit
) {
    val parts = isoDate.split("-")
    val cal = Calendar.getInstance()
    val year = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
    val month = (parts.getOrNull(1)?.toIntOrNull()?.minus(1)) ?: cal.get(Calendar.MONTH)
    val day = parts.getOrNull(2)?.toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)

    DatePickerDialog(
        context,
        { _, y, m, d ->
            onPicked(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
        },
        year,
        month,
        day
    ).apply {
        minDateMillis?.let { datePicker.minDate = it }
    }.show()
}