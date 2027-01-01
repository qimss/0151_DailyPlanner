package com.example.dailyplanner.view.target

import android.app.DatePickerDialog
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dailyplanner.modeldata.GoalConstants
import com.example.dailyplanner.modeldata.WeeklyGoal
import com.example.dailyplanner.view.components.ConfirmDialog
import com.example.dailyplanner.viewmodel.GoalViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val TIME_BASED_UNITS = listOf("menit", "jam")

@Composable
fun TargetScreen(
    viewModel: GoalViewModel,
    minDate: String? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<WeeklyGoal?>(null) }
    var selectedCreateCategory by remember { mutableStateOf<String?>(null) }
    var fabExpanded by remember { mutableStateOf(false) }
    var deletingGoal by remember { mutableStateOf<WeeklyGoal?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadGoals()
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

    val visibleCategories = if (uiState.selectedCategory != null) {
        listOf(uiState.selectedCategory!!)
    } else {
        GoalConstants.CATEGORIES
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
                        text = "Target Mingguan",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Week Navigator
                    val weekStartIso = uiState.selectedWeekStart
                    val minWeekStart = remember(minDate) { minDate?.let(::weekMondayForDate) }
                    val canGoPrevWeek = minWeekStart == null || (weekStartIso != null && weekStartIso > minWeekStart)
                    val weekHeader = remember(weekStartIso) { formatWeekHeader(weekStartIso) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            enabled = canGoPrevWeek,
                            onClick = {
                                if (canGoPrevWeek) viewModel.shiftWeek(-1)
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Minggu sebelumnya"
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = weekHeader.first,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = weekHeader.second,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.shiftWeek(1) }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Minggu berikutnya"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        placeholder = { Text("Cari target...") },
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
                        items(GoalConstants.CATEGORIES) { cat ->
                            FilterChip(
                                selected = uiState.selectedCategory == cat,
                                onClick = { viewModel.selectCategory(cat) },
                                label = { Text(shortCategoryLabel(cat)) }
                            )
                        }
                    }
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    val grouped = uiState.goals.groupBy { it.category }
                    LazyColumn(
                        contentPadding = PaddingValues(
    start = dimensionResource(R.dimen.screen_padding),
    end = dimensionResource(R.dimen.screen_padding),
    top = dimensionResource(R.dimen.spacing_xs),
    bottom = dimensionResource(R.dimen.list_bottom_padding_fab)
),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = visibleCategories, key = { it }) { cat ->
                            val itemsInCategory = grouped[cat].orEmpty()
                            GoalCategorySectionCard(
                                category = cat,
                                items = itemsInCategory,
                                deadlines = uiState.goalDeadlines,
                                onEdit = { goal ->
                                    viewModel.clearMessages()
                                    editingGoal = goal
                                    showFormDialog = true
                                },
                                onDelete = { goal -> deletingGoal = goal }
                            )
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
                        GoalConstants.CATEGORIES.forEach { cat ->
                            GoalFabAction(
                                label = cat,
                                icon = goalCategoryIcon(cat),
                                onClick = {
                                    fabExpanded = false
                                    viewModel.clearMessages()
                                    editingGoal = null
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
                        contentDescription = if (fabExpanded) "Tutup menu kategori target" else "Tambah Target Mingguan"
                    )
                }
            }
        }
    }

    if (showFormDialog) {
        GoalFormDialog(
            initialGoal = editingGoal,
            initialCategory = selectedCreateCategory,
            initialDeadline = editingGoal?.let { uiState.goalDeadlines[it.id] },
            isSubmitting = uiState.isSubmitting,
            serverError = uiState.errorMessage,
            onDismiss = {
                showFormDialog = false
                editingGoal = null
                selectedCreateCategory = null
                viewModel.clearMessages()
            },
            onSubmit = { title, category, targetValue, unit, deadlineDate ->
                val target = editingGoal
                if (target == null) {
                    viewModel.createGoal(
                        title = title,
                        category = category,
                        targetValue = targetValue,
                        unit = unit,
                        period = null,
                        weekStartDate = uiState.selectedWeekStart,
                        deadlineDate = deadlineDate,
                        onSuccess = {
                            showFormDialog = false
                            editingGoal = null
                            selectedCreateCategory = null
                        }
                    )
                } else {
                    viewModel.updateGoal(
                        id = target.id,
                        title = title,
                        category = category,
                        targetValue = targetValue,
                        currentValue = null,
                        unit = unit,
                        period = null,
                        deadlineDate = deadlineDate,
                        onSuccess = {
                            showFormDialog = false
                            editingGoal = null
                            selectedCreateCategory = null
                        }
                    )
                }
            }
        )
    }

    deletingGoal?.let { goal ->
        ConfirmDialog(
            title = "Hapus Target",
            message = "Yakin hapus target \"${goal.title}\"?",
            confirmText = "Hapus",
            isDestructive = true,
            onConfirm = {
                viewModel.deleteGoal(goal.id)
                deletingGoal = null
            },
            onDismiss = { deletingGoal = null }
        )
    }
}

@Composable
private fun GoalCategorySectionCard(
    category: String,
    items: List<WeeklyGoal>,
    deadlines: Map<Int, String>,
    onEdit: (WeeklyGoal) -> Unit,
    onDelete: (WeeklyGoal) -> Unit
) {
    val isTaskBased = isTaskBasedCategory(category)
    val completedCount = if (isTaskBased) {
        items.count { isGoalItemCompleted(it) }
    } else 0
    val completionProgress = if (isTaskBased && items.isNotEmpty()) {
        (completedCount.toFloat() / items.size).coerceIn(0f, 1f)
    } else 0f
    val completionPercent = (completionProgress * 100).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = goalCategoryIcon(category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${shortCategoryLabel(category)} (${items.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isTaskBased && items.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (completionPercent >= 100) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ) {
                        Text(
                            text = "$completionPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (completionPercent >= 100) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (isTaskBased && items.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { completionProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Completion Rate: $completedCount / ${items.size} selesai ($completionPercent%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (items.isEmpty()) {
                Text(
                    text = "Belum ada item pada minggu ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                items.forEachIndexed { index, goal ->
                    if (index > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                    if (isTaskBased) {
                        TaskGoalItemRow(
                            goal = goal,
                            deadline = deadlines[goal.id],
                            isCompleted = isGoalItemCompleted(goal),
                            onEdit = { onEdit(goal) },
                            onDelete = { onDelete(goal) }
                        )
                    } else {
                        NumericGoalItemRow(
                            goal = goal,
                            onEdit = { onEdit(goal) },
                            onDelete = { onDelete(goal) }
                        )
                    }
                }
            }
        }
    }
}

private fun isGoalItemCompleted(goal: WeeklyGoal): Boolean {
    val current = goal.currentValue.toDoubleOrNull() ?: 0.0
    val target = goal.targetValue.toDoubleOrNull() ?: 1.0
    return current >= target || goal.tasks.any { it.status == "Selesai" }
}

@Composable
private fun TaskGoalItemRow(
    goal: WeeklyGoal,
    deadline: String?,
    isCompleted: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "• ${goal.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (isCompleted) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Selesai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (goal.category == "Tugas Kampus") {
                Text(
                    text = if (!deadline.isNullOrBlank()) "Deadline: $deadline" else "Deadline: belum diatur",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (goal.category == "Belajar Mandiri") {
                Text(
                    text = "Deadline otomatis: Minggu (${goal.weekEndDate}) 23:59",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Row {
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun NumericGoalItemRow(
    goal: WeeklyGoal,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val current = goal.currentValue.toDoubleOrNull() ?: 0.0
    val target = goal.targetValue.toDoubleOrNull() ?: 0.0
    val progress = if (target > 0.0) (current / target).coerceIn(0.0, 1.0).toFloat() else 0f
    val percent = (progress * 100).toInt()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "• ${goal.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Target: ${formatNumber(current)} / ${formatNumber(target)} ${goal.unit} ($percent%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
    }
}

@Composable
private fun GoalFormDialog(
    initialGoal: WeeklyGoal?,
    initialCategory: String?,
    initialDeadline: String?,
    isSubmitting: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        category: String,
        targetValue: Double,
        unit: String,
        deadlineDate: String?
    ) -> Unit
) {
    val isCreateMode = initialGoal == null
    val defaultCat = initialGoal?.category ?: initialCategory ?: GoalConstants.CATEGORIES.first()
    val isTaskBased = isTaskBasedCategory(defaultCat)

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

    var title by remember { mutableStateOf(initialGoal?.title ?: "") }
    var targetText by remember {
        mutableStateOf(
            if (isTaskBased) "1"
            else initialGoal?.targetValue?.toDoubleOrNull()?.let { formatNumber(it) } ?: ""
        )
    }
    var unit by remember {
        mutableStateOf(
            when {
                isTaskBased -> "task"
                initialGoal?.unit in TIME_BASED_UNITS -> initialGoal!!.unit
                else -> "menit"
            }
        )
    }
    var deadlineDate by remember {
        mutableStateOf(initialDeadline ?: "")
    }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.dialog_horizontal_padding)),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text(if (isCreateMode) "Tambah ${shortCategoryLabel(defaultCat)}" else "Edit Target") },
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
                            imageVector = goalCategoryIcon(defaultCat),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(shortCategoryLabel(defaultCat)) }
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; localError = null },
                    label = {
                        Text(
                            when (defaultCat) {
                                "Tugas Kampus" -> "Nama Tugas"
                                "Belajar Mandiri" -> "Materi / Kegiatan Belajar"
                                else -> "Judul Target"
                            }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                    modifier = Modifier.fillMaxWidth()
                )

                if (defaultCat == "Tugas Kampus") {
                    GoalDatePickerField(
                        value = deadlineDate,
                        onValueChange = { deadlineDate = it; localError = null },
                        label = "Deadline (wajib)",
                        minDateMillis = if (isCreateMode) todayMillis else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isTaskBased) {
                    Text(
                        text = "Satuan: task (otomatis 1 item per daftar)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it; localError = null },
                        label = { Text("Nominal Target") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Satuan", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TIME_BASED_UNITS.forEach { u ->
                            FilterChip(
                                selected = unit == u,
                                onClick = { unit = u },
                                label = { Text(u) }
                            )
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
                    if (title.isBlank()) {
                        localError = "Judul wajib diisi."
                        return@Button
                    }
                    if (defaultCat == "Tugas Kampus" && deadlineDate.isBlank()) {
                        localError = "Deadline tugas wajib diisi."
                        return@Button
                    }
                    if (isCreateMode && defaultCat == "Tugas Kampus" && deadlineDate < todayIso) {
                        localError = "Deadline tidak boleh kurang dari hari ini."
                        return@Button
                    }
                    val parsedTarget = if (isTaskBased) 1.0 else targetText.toDoubleOrNull()
                    if (parsedTarget == null || parsedTarget <= 0.0) {
                        localError = "Nominal target harus lebih besar dari 0."
                        return@Button
                    }
                    onSubmit(
                        title,
                        defaultCat,
                        parsedTarget,
                        if (isTaskBased) "task" else unit,
                        if (defaultCat == "Tugas Kampus") deadlineDate else null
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
private fun GoalDatePickerField(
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
            placeholder = { Text("Pilih tanggal") },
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
                    val cal = Calendar.getInstance()
                    val parts = value.split("-")
                    val year = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
                    val month = parts.getOrNull(1)?.toIntOrNull()?.minus(1) ?: cal.get(Calendar.MONTH)
                    val day = parts.getOrNull(2)?.toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)

                    DatePickerDialog(
                        context,
                        { _, y, m, d ->
                            onValueChange(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
                        },
                        year,
                        month,
                        day
                    ).apply {
                        minDateMillis?.let { datePicker.minDate = it }
                    }.show()
                }
        )
    }
}

@Composable
private fun GoalFabAction(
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

private fun isTaskBasedCategory(category: String): Boolean {
    return category == "Tugas Kampus" || category == "Belajar Mandiri"
}

private fun shortCategoryLabel(category: String): String {
    return when (category) {
        "Tugas Kampus" -> "Tugas"
        "Hiburan Pribadi" -> "Hiburan"
        else -> category
    }
}

private fun goalCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        "Tugas Kampus" -> Icons.Default.School
        "Belajar Mandiri" -> Icons.AutoMirrored.Filled.MenuBook
        "Lari" -> Icons.AutoMirrored.Filled.DirectionsRun
        "Hiburan Pribadi" -> Icons.Default.SportsEsports
        else -> Icons.Default.Add
    }
}

private fun formatNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.2f", value)
    }
}

private fun formatWeekHeader(weekStartIso: String?): Pair<String, String> {
    if (weekStartIso.isNullOrBlank()) return "Minggu Ini" to "-"
    return try {
        val idLocale = Locale.forLanguageTag("id-ID")
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val startDate = isoFormat.parse(weekStartIso) ?: return "Minggu Ini" to weekStartIso

        val cal = Calendar.getInstance(idLocale).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 1
            time = startDate
        }
        val weekOfMonth = cal.get(Calendar.WEEK_OF_MONTH)
        val endCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 6) }

        val shortFmt = SimpleDateFormat("d MMM", idLocale)
        val fullFmt = SimpleDateFormat("d MMM yyyy", idLocale)
        val sameYear = cal.get(Calendar.YEAR) == endCal.get(Calendar.YEAR)
        val rangeText = if (sameYear) {
            "${shortFmt.format(cal.time)} - ${fullFmt.format(endCal.time)}"
        } else {
            "${fullFmt.format(cal.time)} - ${fullFmt.format(endCal.time)}"
        }
        "Minggu ke-$weekOfMonth" to rangeText
    } catch (_: Exception) {
        "Minggu Ini" to weekStartIso
    }
}

private fun weekMondayForDate(isoDate: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = sdf.parse(isoDate) ?: return isoDate
        val cal = Calendar.getInstance().apply {
            time = parsed
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        sdf.format(cal.time)
    } catch (_: Exception) {
        isoDate
    }
}
