package com.example.dailyplanner.view.timeline

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.dailyplanner.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import java.io.File
import com.example.dailyplanner.local.ProofPhotoHelper
import com.example.dailyplanner.modeldata.AiSlotOption
import com.example.dailyplanner.modeldata.AiUiState
import com.example.dailyplanner.modeldata.RescheduleData
import com.example.dailyplanner.modeldata.Task
import com.example.dailyplanner.modeldata.TaskConstants
import com.example.dailyplanner.modeldata.TimelineItem
import com.example.dailyplanner.modeldata.WeeklyGoal
import com.example.dailyplanner.view.components.ConfirmDialog
import com.example.dailyplanner.view.components.TimePickerField
import com.example.dailyplanner.viewmodel.AiViewModel
import com.example.dailyplanner.viewmodel.GoalViewModel
import com.example.dailyplanner.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TimelineScreen(
    viewModel: TaskViewModel,
    goalViewModel: GoalViewModel,
    aiViewModel: AiViewModel,
    minDate: String? = null
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val goalUiState by goalViewModel.uiState.collectAsStateWithLifecycle()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var selectedCreateCategory by remember { mutableStateOf<String?>(null) }
    var fabExpanded by remember { mutableStateOf(false) }
    var completingTask by remember { mutableStateOf<Task?>(null) }
    var deletingTask by remember { mutableStateOf<Task?>(null) }
    var reschedulingTask by remember { mutableStateOf<Task?>(null) }

    val hasActiveFilter = uiState.selectedCategory != null ||
            uiState.selectedStatus != null ||
            uiState.onlyAiRecommended ||
            uiState.searchQuery.isNotBlank()

    LaunchedEffect(Unit) {
        viewModel.loadTimeline()
    }

    LaunchedEffect(uiState.selectedDate) {
        if (uiState.selectedDate.isNotBlank()) {
            goalViewModel.loadGoalsForDate(uiState.selectedDate)
        }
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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "Linimasa Harian",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Date Navigator
                LaunchedEffect(minDate, uiState.selectedDate) {
                    if (minDate != null && uiState.selectedDate < minDate) {
                        viewModel.selectDate(minDate)
                    }
                }
                val canGoPrevDay = minDate == null || uiState.selectedDate > minDate
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        enabled = canGoPrevDay,
                        onClick = {
                            val prev = shiftIsoDate(uiState.selectedDate, -1)
                            if (minDate == null || prev >= minDate) {
                                viewModel.selectDate(prev)
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Hari sebelumnya")
                    }
                    Surface(
                        onClick = {
                            openDatePicker(
                                context = context,
                                isoDate = uiState.selectedDate,
                                minDateMillis = minDate?.let(::isoDateToMillis)
                            ) { picked ->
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
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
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
                        contentPadding = PaddingValues(
    start = dimensionResource(R.dimen.screen_padding),
    end = dimensionResource(R.dimen.screen_padding),
    top = dimensionResource(R.dimen.spacing_xs),
    bottom = dimensionResource(R.dimen.list_bottom_padding_fab)
),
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
                                onReschedule = fullTask?.let { t ->
                                    {
                                        aiViewModel.clearReschedule()
                                        reschedulingTask = t
                                        aiViewModel.rescheduleTask(taskId = t.id)
                                    }
                                },
                                onComplete = fullTask?.let { t ->
                                    {
                                        viewModel.clearMessages()
                                        completingTask = t
                                    }
                                },
                                onEdit = fullTask?.let { t ->
                                    {
                                        viewModel.clearMessages()
                                        aiViewModel.clearRecommendation()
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
                        contentPadding = PaddingValues(
    start = dimensionResource(R.dimen.screen_padding),
    end = dimensionResource(R.dimen.screen_padding),
    top = dimensionResource(R.dimen.spacing_xs),
    bottom = dimensionResource(R.dimen.list_bottom_padding_fab)
),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = uiState.tasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onReschedule = {
                                    aiViewModel.clearReschedule()
                                    reschedulingTask = task
                                    aiViewModel.rescheduleTask(taskId = task.id)
                                },
                                onComplete = {
                                    viewModel.clearMessages()
                                    completingTask = task
                                },
                                onEdit = {
                                    viewModel.clearMessages()
                                    aiViewModel.clearRecommendation()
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
                        TaskConstants.CATEGORIES.forEach { cat ->
                            TimelineFabAction(
                                label = cat,
                                icon = categoryIcon(cat),
                                onClick = {
                                    fabExpanded = false
                                    viewModel.clearMessages()
                                    editingTask = null
                                    selectedCreateCategory = cat
                                    showFormDialog = true
                                }
                            )
                        }
                    }
                }

                FloatingActionButton(
                    shape = CircleShape,
                    onClick = { fabExpanded = !fabExpanded }
                ) {
                    Icon(
                        imageVector = if (fabExpanded) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = if (fabExpanded) "Tutup menu kategori" else "Tambah Aktivitas"
                    )
                }
            }
        }
    }

    if (showFormDialog) {
        val activeCategory = editingTask?.category ?: selectedCreateCategory ?: TaskConstants.CATEGORIES.first()
        val weekGoalsForCategory = if (editingTask == null) {
            goalUiState.goals.filter { it.category == activeCategory }
        } else {
            emptyList()
        }
        TaskFormDialog(
            initialTask = editingTask,
            initialCategory = selectedCreateCategory,
            availableGoals = weekGoalsForCategory,
            goalDeadlines = goalUiState.goalDeadlines,
            aiUiState = aiUiState,
            onRequestAiSlots = { title, category, scheduledDate, durationMinutes, deadline ->
                aiViewModel.recommendSlots(
                    title = title,
                    category = category,
                    scheduledDate = scheduledDate,
                    durationMinutes = durationMinutes,
                    deadline = deadline
                )
            },
            defaultDate = uiState.selectedDate,
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onDismiss = {
                showFormDialog = false
                editingTask = null
                selectedCreateCategory = null
                aiViewModel.clearRecommendation()
                viewModel.clearMessages()
            },
            onSubmit = { title, category, subType, goalId, scheduledDate, startTime, endTime, deadline, isAiRecommended ->
                val target = editingTask
                if (target == null) {
                    viewModel.createTask(
                        title = title,
                        category = category,
                        subType = subType,
                        goalId = goalId,
                        scheduledDate = scheduledDate,
                        startTime = startTime,
                        endTime = endTime,
                        deadline = deadline,
                        isAiRecommended = isAiRecommended,
                        onSuccess = {
                            showFormDialog = false
                            editingTask = null
                            selectedCreateCategory = null
                            aiViewModel.clearRecommendation()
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
                            selectedCreateCategory = null
                            aiViewModel.clearRecommendation()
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
            onSubmit = { status, isSubmitted, distanceKm, pace, actualEndTime, proofPhotoPath ->
                viewModel.completeTask(
                    id = task.id,
                    status = status,
                    isSubmitted = isSubmitted,
                    runDistanceKm = distanceKm,
                    runPace = pace,
                    overtimeMinutes = null,
                    actualEndTime = actualEndTime,
                    proofPhotoPath = proofPhotoPath,
                    onSuccess = { completingTask = null }
                )
            }
        )
    }

    reschedulingTask?.let { task ->
        AiRescheduleDialog(
            task = task,
            aiUiState = aiUiState,
            isSubmitting = uiState.isSubmitting,
            saveError = uiState.errorMessage,
            onRetry = { aiViewModel.rescheduleTask(taskId = task.id) },
            onSelectSlot = { targetDate, slot ->
                viewModel.updateTask(
                    id = task.id,
                    title = task.title,
                    category = task.category,
                    subType = task.subType,
                    goalId = task.goalId,
                    scheduledDate = targetDate,
                    startTime = formatShortTime(slot.startTime),
                    endTime = formatShortTime(slot.endTime),
                    deadline = task.deadline,
                    status = "Belum Selesai",
                    isAiRecommended = true,
                    onSuccess = {
                        reschedulingTask = null
                        aiViewModel.clearReschedule()
                    }
                )
            },
            onDismiss = {
                reschedulingTask = null
                aiViewModel.clearReschedule()
                viewModel.clearMessages()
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
                if (task.isAiRecommended) {
                    aiViewModel.deleteAiTask(task.id) { viewModel.loadTimeline() }
                } else {
                    viewModel.deleteTask(task.id)
                }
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
    onReschedule: (() -> Unit)?,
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
                    if (onReschedule != null && (item.status == "Belum Selesai" || item.status == "Terlambat")) {
                        IconButton(onClick = onReschedule) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "Jadwalkan Ulang AI",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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
    onReschedule: () -> Unit,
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
            startTime = task.startTime ?: "--:--",
            endTime = task.endTime ?: "--:--",
            goalId = task.goalId,
            subType = task.subType,
            scheduledDate = task.scheduledDate,
            deadline = task.deadline,
            status = task.status,
            isAiRecommended = task.isAiRecommended
        ),
        onReschedule = onReschedule,
        onComplete = onComplete,
        onEdit = onEdit,
        onDelete = onDelete
    )
}

@Composable
private fun TaskFormDialog(
    initialTask: Task?,
    initialCategory: String?,
    availableGoals: List<WeeklyGoal>,
    goalDeadlines: Map<Int, String>,
    aiUiState: AiUiState,
    onRequestAiSlots: (
        title: String,
        category: String,
        scheduledDate: String,
        durationMinutes: Int,
        deadline: String?
    ) -> Unit,
    defaultDate: String,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        category: String,
        subType: String?,
        goalId: Int?,
        scheduledDate: String,
        startTime: String,
        endTime: String,
        deadline: String?,
        isAiRecommended: Boolean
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
    val category = remember {
        initialTask?.category ?: initialCategory ?: TaskConstants.CATEGORIES.first()
    }
    val pickFromGoal = isCreateMode && (category == "Tugas Kampus" || category == "Belajar Mandiri")
    val initialDate = if (isCreateMode && defaultDate < todayIso) todayIso else defaultDate

    val initialLinkedGoal = remember(availableGoals, pickFromGoal, isCreateMode) {
        if (isCreateMode && !pickFromGoal && availableGoals.size == 1) availableGoals.first() else null
    }
    var selectedGoal by remember { mutableStateOf(initialLinkedGoal) }
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var subType by remember { mutableStateOf(initialTask?.subType ?: "") }
    var scheduledDate by remember { mutableStateOf(initialTask?.scheduledDate ?: initialDate) }
    var startTime by remember { mutableStateOf(formatShortTime(initialTask?.startTime ?: "08:00")) }
    var endTime by remember { mutableStateOf(formatShortTime(initialTask?.endTime ?: "09:00")) }
    var deadlineDate by remember {
        mutableStateOf(initialTask?.deadline?.take(10) ?: initialDate)
    }
    var aiDurationText by remember { mutableStateOf("60") }
    var usedAiSlot by remember { mutableStateOf(initialTask?.isAiRecommended ?: false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val selectedGoalDeadline = selectedGoal?.let { goal ->
        if (category == "Tugas Kampus") goalDeadlines[goal.id] else goal.weekEndDate
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(if (isCreateMode) "Tambah Aktivitas" else "Edit Aktivitas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = true,
                    enabled = false,
                    onClick = {},
                    leadingIcon = {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(category) }
                )

                if (pickFromGoal) {
                    Text(
                        text = "Pilih dari Target Minggu Ini",
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (availableGoals.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada target $category pada minggu ini. Tambahkan dulu di menu Target.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            availableGoals.forEach { goal ->
                                val isSelected = selectedGoal?.id == goal.id
                                val dl = if (category == "Tugas Kampus") goalDeadlines[goal.id] else null
                                Surface(
                                    onClick = {
                                        selectedGoal = goal
                                        title = goal.title
                                        if (category == "Tugas Kampus") {
                                            if (!dl.isNullOrBlank()) {
                                                deadlineDate = dl
                                                if (scheduledDate > dl) {
                                                    scheduledDate = if (dl < todayIso) todayIso else dl
                                                }
                                            }
                                        } else {
                                            deadlineDate = goal.weekEndDate
                                            val minStart = maxOf(todayIso, goal.weekStartDate)
                                            if (scheduledDate < minStart) scheduledDate = minStart
                                            if (scheduledDate > goal.weekEndDate) scheduledDate = goal.weekEndDate
                                        }
                                        localError = null
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = goal.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        if (category == "Tugas Kampus") {
                                            Text(
                                                text = if (!dl.isNullOrBlank()) "Deadline: $dl" else "Deadline belum diatur",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        } else {
                                            Text(
                                                text = "Periode: ${goal.weekStartDate} s.d. ${goal.weekEndDate}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; localError = null },
                        label = { Text("Judul") },
                        singleLine = true,
                        readOnly = !isCreateMode && (category == "Tugas Kampus" || category == "Belajar Mandiri") && initialTask?.goalId != null,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = subType,
                        onValueChange = { subType = it },
                        label = { Text("Sub-tipe (opsional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isCreateMode && availableGoals.isNotEmpty()) {
                        Text(
                            text = "Kaitkan ke Target Mingguan (opsional)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(availableGoals) { goal ->
                                val isSelected = selectedGoal?.id == goal.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedGoal = if (isSelected) null else goal
                                    },
                                    label = { Text(goal.title) }
                                )
                            }
                        }
                    }
                }

                val isCampusTask = category == "Tugas Kampus"
                val minScheduledMillis = if (isCreateMode) {
                    if (pickFromGoal && category == "Belajar Mandiri" && selectedGoal != null) {
                        maxOf(todayMillis, isoDateToMillis(selectedGoal!!.weekStartDate) ?: todayMillis)
                    } else todayMillis
                } else null
                val maxScheduledMillis = if (isCreateMode) {
                    when {
                        pickFromGoal && isCampusTask && !selectedGoalDeadline.isNullOrBlank() -> {
                            isoDateToMillis(selectedGoalDeadline)
                        }
                        pickFromGoal && category == "Belajar Mandiri" && selectedGoal != null -> {
                            isoDateToMillis(selectedGoal!!.weekEndDate)
                        }
                        !pickFromGoal && isCampusTask && deadlineDate > scheduledDate -> {
                            isoDateToMillis(deadlineDate)
                        }
                        else -> null
                    }
                } else null

                DatePickerField(
                    value = scheduledDate,
                    onValueChange = { picked ->
                        scheduledDate = picked
                        if (!pickFromGoal && isCreateMode && isCampusTask && deadlineDate < picked) {
                            deadlineDate = picked
                        }
                        localError = null
                    },
                    label = "Tanggal Pengerjaan",
                    minDateMillis = minScheduledMillis,
                    maxDateMillis = maxScheduledMillis,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimePickerField(
                        value = startTime,
                        onValueChange = { startTime = it; usedAiSlot = false; localError = null },
                        label = "Mulai",
                        modifier = Modifier.weight(1f)
                    )
                    TimePickerField(
                        value = endTime,
                        onValueChange = { endTime = it; usedAiSlot = false; localError = null },
                        label = "Selesai",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isCreateMode) {
                    HorizontalAiSlotSection(
                        aiUiState = aiUiState,
                        durationText = aiDurationText,
                        onDurationChange = { aiDurationText = it; localError = null },
                        onSelectSlot = { targetDate, slot ->
                            scheduledDate = targetDate
                            startTime = formatShortTime(slot.startTime)
                            endTime = formatShortTime(slot.endTime)
                            usedAiSlot = true
                            localError = null
                        }
                    )
                }

                if (isCampusTask && !pickFromGoal) {
                    val minDeadlineMillis = if (isCreateMode) {
                        maxOf(todayMillis, isoDateToMillis(scheduledDate) ?: todayMillis)
                    } else null
                    DatePickerField(
                        value = deadlineDate,
                        onValueChange = { picked ->
                            deadlineDate = picked
                            if (isCreateMode && scheduledDate > picked) {
                                scheduledDate = picked
                            }
                            localError = null
                        },
                        label = "Deadline",
                        minDateMillis = minDeadlineMillis,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (pickFromGoal && isCampusTask && selectedGoal != null) {
                    Text(
                        text = if (!selectedGoalDeadline.isNullOrBlank()) {
                            "Deadline dari Target: $selectedGoalDeadline"
                        } else {
                            "Deadline belum diatur di menu Target."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCreateMode) {
                    OutlinedButton(
                        enabled = !aiUiState.isLoading,
                        onClick = {
                            val dur = aiDurationText.toIntOrNull()
                            when {
                                title.isBlank() -> localError = "Isi judul/pilih item dulu sebelum minta rekomendasi AI."
                                dur == null || dur !in 15..480 -> localError = "Durasi AI harus 15–480 menit."
                                else -> {
                                    val deadlineIso = when (category) {
                                        "Tugas Kampus" -> {
                                            val dl = if (pickFromGoal) selectedGoalDeadline else deadlineDate
                                            if (!dl.isNullOrBlank()) "${dl}T23:59:00Z" else null
                                        }
                                        "Belajar Mandiri" -> selectedGoal?.let { "${it.weekEndDate}T23:59:00+07:00" }
                                        else -> null
                                    }
                                    localError = null
                                    onRequestAiSlots(title, category, scheduledDate, dur, deadlineIso)
                                }
                            }
                        },
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
                    ) {
                        if (aiUiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Slot AI")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                    Button(
                        enabled = !isSubmitting && (!pickFromGoal || selectedGoal != null),
                        onClick = {
                            if (pickFromGoal && selectedGoal == null) {
                                localError = "Pilih salah satu item dari Target minggu ini."
                                return@Button
                            }
                            if (title.isBlank()) {
                                localError = "Judul wajib diisi."
                                return@Button
                            }
                            if (isCreateMode && scheduledDate < todayIso) {
                                localError = "Tanggal tidak boleh kurang dari hari ini."
                                return@Button
                            }
                            if (pickFromGoal && category == "Tugas Kampus") {
                                val dl = selectedGoalDeadline
                                if (dl.isNullOrBlank()) {
                                    localError = "Deadline tugas belum diatur di menu Target."
                                    return@Button
                                }
                                if (scheduledDate > dl) {
                                    localError = "Tanggal pengerjaan tidak boleh melewati deadline ($dl)."
                                    return@Button
                                }
                            }
                            if (pickFromGoal && category == "Belajar Mandiri" && selectedGoal != null) {
                                val goal = selectedGoal!!
                                if (scheduledDate < goal.weekStartDate || scheduledDate > goal.weekEndDate) {
                                    localError = "Tanggal pengerjaan harus dalam periode ${goal.weekStartDate} s.d. ${goal.weekEndDate}."
                                    return@Button
                                }
                            }
                            if (!pickFromGoal && isCreateMode && category == "Tugas Kampus" && scheduledDate > deadlineDate) {
                                localError = "Tanggal pengerjaan tidak boleh lebih dari deadline."
                                return@Button
                            }
                            if (endTime <= startTime) {
                                localError = "Jam selesai harus lebih besar dari jam mulai."
                                return@Button
                            }
                            val deadlineIso = when (category) {
                                "Tugas Kampus" -> "${if (pickFromGoal) selectedGoalDeadline!! else deadlineDate}T23:59:00Z"
                                "Belajar Mandiri" -> selectedGoal?.let { "${it.weekEndDate}T23:59:00+07:00" }
                                else -> null
                            }
                            onSubmit(
                                title,
                                category,
                                subType.ifBlank { null },
                                if (isCreateMode) selectedGoal?.id else initialTask?.goalId,
                                scheduledDate,
                                startTime,
                                endTime,
                                deadlineIso,
                                usedAiSlot
                            )
                        }
                    ) {
                        Text(if (isSubmitting) stringResource(R.string.action_saving) else stringResource(R.string.action_save))
                    }
                }
            }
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
        actualEndTime: String?,
        proofPhotoPath: String?
    ) -> Unit
) {
    val context = LocalContext.current
    var selectedStatus by remember { mutableStateOf("Selesai") }
    var distanceText by remember { mutableStateOf(task.runDistanceKm ?: "") }
    var paceText by remember { mutableStateOf(task.runPace ?: "") }
    var actualEndTime by remember { mutableStateOf(formatShortTime(task.endTime ?: "09:00")) }
    var proofPhotoPath by remember { mutableStateOf(task.proofPhotoPath) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = ProofPhotoHelper.copyToInternalStorage(context, uri, task.id)
            if (savedPath != null) {
                proofPhotoPath = savedPath
                localError = null
            } else {
                localError = "Gagal menyimpan foto bukti."
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCameraPath
        if (success && path != null) {
            proofPhotoPath = path
            localError = null
        } else {
            ProofPhotoHelper.deleteLocalFile(path)
        }
        pendingCameraPath = null
    }

    val launchCamera: () -> Unit = {
        try {
            val photoFile = ProofPhotoHelper.createPhotoFile(context, task.id)
            pendingCameraPath = photoFile.absolutePath
            val uri = ProofPhotoHelper.getFileUri(context, photoFile)
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            pendingCameraPath = null
            localError = "Gagal membuka kamera."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text("Selesaikan Aktivitas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(task.title, fontWeight = FontWeight.SemiBold)

                if (task.category != "Hiburan Pribadi" && task.category != "Lari") {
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
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = paceText,
                        onValueChange = { paceText = it; localError = null },
                        label = { Text("Pace (menit/km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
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

                // Foto Bukti Lokal (tersimpan di context.filesDir)
                Text("Foto Bukti (opsional)", style = MaterialTheme.typography.labelLarge)
                if (!proofPhotoPath.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = File(proofPhotoPath!!),
                            contentDescription = "Preview foto bukti",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = launchCamera) {
                            Text(stringResource(R.string.label_camera))
                        }
                        TextButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                            Text(stringResource(R.string.label_gallery))
                        }
                        TextButton(onClick = { proofPhotoPath = null }) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = launchCamera,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.label_camera))
                        }
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.label_gallery))
                        }
                    }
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
                        if (task.category == "Hiburan Pribadi") actualEndTime else null,
                        proofPhotoPath
                    )
                }
            ) {
                Text(if (isSubmitting) stringResource(R.string.action_saving) else stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    minDateMillis: Long? = null,
    maxDateMillis: Long? = null,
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
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_pill)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    openDatePicker(context, value, minDateMillis, maxDateMillis, onValueChange)
                }
        )
    }
}

@Composable
private fun TimelineFabAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 4.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
        SmallFloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    }
}

private fun categoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        "Tugas Kampus" -> Icons.Default.School
        "Belajar Mandiri" -> Icons.AutoMirrored.Filled.MenuBook
        "Lari" -> Icons.AutoMirrored.Filled.DirectionsRun
        "Hiburan Pribadi" -> Icons.Default.SportsEsports
        else -> Icons.Default.Add
    }
}

@Composable
private fun HorizontalAiSlotSection(
    aiUiState: AiUiState,
    durationText: String,
    onDurationChange: (String) -> Unit,
    onSelectSlot: (targetDate: String, slot: AiSlotOption) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = durationText,
            onValueChange = onDurationChange,
            label = { Text("Durasi untuk AI (menit)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
            modifier = Modifier.fillMaxWidth()
        )

        aiUiState.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        aiUiState.recommendation?.let { rec ->
            Text(
                text = "Rekomendasi AI (${rec.dayOfWeek}, ${rec.scheduledDate}):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            rec.options.forEach { slot ->
                AiSlotOptionCard(
                    slot = slot,
                    onClick = { onSelectSlot(rec.scheduledDate, slot) }
                )
            }
        }
    }
}

@Composable
private fun AiRescheduleDialog(
    task: Task,
    aiUiState: AiUiState,
    isSubmitting: Boolean,
    saveError: String?,
    onRetry: () -> Unit,
    onSelectSlot: (targetDate: String, slot: AiSlotOption) -> Unit,
    onDismiss: () -> Unit
) {
    val result: RescheduleData? = aiUiState.rescheduleResult

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Jadwalkan Ulang AI")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(task.title, fontWeight = FontWeight.SemiBold)
                saveError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                when {
                    aiUiState.isLoading || isSubmitting -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    aiUiState.errorMessage != null -> {
                        Text(
                            text = aiUiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    result != null -> {
                        Text(
                            text = "Pilih slot baru (${result.dayOfWeek}, ${result.targetDate}):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        result.options.forEach { slot ->
                            AiSlotOptionCard(
                                slot = slot,
                                onClick = { onSelectSlot(result.targetDate, slot) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (aiUiState.errorMessage != null) {
                TextButton(onClick = onRetry) { Text("Coba Lagi") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
private fun AiSlotOptionCard(
    slot: AiSlotOption,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = "${formatShortTime(slot.startTime)} - ${formatShortTime(slot.endTime)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            if (slot.aiReasoning.isNotBlank()) {
                Text(
                    text = slot.aiReasoning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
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

private fun isoDateToMillis(isoDate: String): Long? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = sdf.parse(isoDate) ?: return null
        Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    } catch (_: Exception) {
        null
    }
}

private fun openDatePicker(
    context: android.content.Context,
    isoDate: String,
    minDateMillis: Long? = null,
    maxDateMillis: Long? = null,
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
        maxDateMillis?.let { datePicker.maxDate = it }
    }.show()
}