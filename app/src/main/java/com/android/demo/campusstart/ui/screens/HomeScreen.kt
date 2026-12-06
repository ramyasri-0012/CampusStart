package com.android.demo.campusstart.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.demo.campusstart.data.local.CampusTask
import com.android.demo.campusstart.ui.components.CampusBadge
import com.android.demo.campusstart.ui.components.EmptyStateView
import com.android.demo.campusstart.ui.components.LoadingSkeletonList
import com.android.demo.campusstart.ui.components.OfflineStatusBanner
import com.android.demo.campusstart.ui.viewmodel.CampusUiEvent
import com.android.demo.campusstart.ui.viewmodel.CampusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CampusViewModel,
    onOpenMap: (CampusTask?) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSheet by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<CampusTask?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            if (event is CampusUiEvent.ShowSnackbar) {
                snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (selectedTab) {
                            0 -> "CampusStart"
                            1 -> "Campus Hub & SOS"
                            else -> "Digital Student ID"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { onOpenMap(null) }) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Open Campus Map"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Checklist") },
                    label = { Text("Checklist") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Campus Hub") },
                    label = { Text("Campus Hub") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "ID Pass") },
                    label = { Text("ID Pass") }
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(visible = selectedTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Task") },
                    text = { Text("New Task") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> ChecklistTab(
                isLoading = uiState.isLoading,
                isOnline = uiState.isOnline,
                tasks = uiState.tasks,
                progress = uiState.progress,
                completedCount = uiState.completedCount,
                studentName = uiState.studentProfile?.name ?: "Student",
                onToggleTask = viewModel::toggleTask,
                onOpenMap = onOpenMap,
                onRequestDelete = { taskToDelete = it },
                modifier = Modifier.padding(innerPadding)
            )
            1 -> CampusHubTab(modifier = Modifier.padding(innerPadding))
            2 -> ProfileTab(
                name = uiState.studentProfile?.name ?: "Student Name",
                studentId = uiState.studentProfile?.studentId ?: "REG-2026",
                department = uiState.studentProfile?.department ?: "Computer Science",
                completedTasks = uiState.completedCount,
                totalTasks = uiState.tasks.size,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showAddSheet) {
        var newTitle by remember { mutableStateOf("") }
        var newLocation by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { showAddSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Add Orientation Milestone",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Task Title (e.g., Library Biometric)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = newLocation,
                    onValueChange = { newLocation = it },
                    label = { Text("Category / Block (e.g., Documents, Admin)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        viewModel.addTask(newTitle, newLocation)
                        showAddSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Save Milestone")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Remove Milestone?") },
            text = { Text("Delete '${task.title}' from your orientation checklist?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTask(task)
                    taskToDelete = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ChecklistTab(
    isLoading: Boolean,
    isOnline: Boolean,
    tasks: List<CampusTask>,
    progress: Float,
    completedCount: Int,
    studentName: String,
    onToggleTask: (CampusTask) -> Unit,
    onOpenMap: (CampusTask) -> Unit,
    onRequestDelete: (CampusTask) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600),
        label = "progressRing"
    )
    val categories = listOf("All", "Pending", "Completed")
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredTasks = remember(tasks, selectedFilter) {
        when (selectedFilter) {
            "All" -> tasks
            "Pending" -> tasks.filter { !it.isCompleted }
            "Completed" -> tasks.filter { it.isCompleted }
            else -> tasks.filter { it.locationTag.contains(selectedFilter, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            OfflineStatusBanner(isOnline = isOnline, isCachedDemo = true)
        }

        // Gradient Hero Card with Animated Circular Ring
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1E3A8A), Color(0xFF0D9488))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back, $studentName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (progress >= 1f && tasks.isNotEmpty())
                                "All set! You are 100% campus ready."
                            else
                                "$completedCount of ${tasks.size} onboarding steps done",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color.White.copy(alpha = 0.25f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedFilter == category,
                        onClick = { selectedFilter = category },
                        label = { Text(category) }
                    )
                }
            }
        }

        // Task Items
        if (isLoading) {
            item {
                LoadingSkeletonList(itemCount = 4)
            }
        } else if (filteredTasks.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No milestones match \"$selectedFilter\"",
                    description = "Try switching filters or add a personal campus milestone.",
                    icon = Icons.Default.CheckCircle
                )
            }
        } else {
            items(filteredTasks, key = { it.taskId }) { task ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleTask(task)
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                color = if (task.isCompleted)
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = task.locationTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onOpenMap(task) }) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = "Locate ${task.title} on map",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onRequestDelete(task) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusHubTab(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val schedule = listOf(
        Triple("09:30 AM", "Freshers Induction & Dean Welcome", "Main Auditorium"),
        Triple("11:30 AM", "Document & ID Verification", "Admin Block - Ground Floor"),
        Triple("02:00 PM", "Department & Lab Orientation", "CSE Block - Seminar Hall"),
        Triple("04:00 PM", "Library & Wi-Fi Portal Activation", "Central Library")
    )
    val helplines = listOf(
        Triple("Anti-Ragging 24x7 Helpline", "18001805522", "Emergency Support"),
        Triple("Campus Medical Center", "+919876543210", "Health & First Aid"),
        Triple("Academic & Exam Cell", "+919876543211", "Registration Queries"),
        Triple("IT & Wi-Fi Helpdesk", "+919876543212", "Student Portal Access")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
    ) {
        item {
            Text(
                text = "Orientation Day Schedule",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(schedule) { (time, event, venue) ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CampusBadge(text = time)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(event, fontWeight = FontWeight.SemiBold)
                        Text(venue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "One-Tap Campus Helplines",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(helplines) { (title, phone, subtitle) ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontWeight = FontWeight.SemiBold)
                        Text("$subtitle • $phone", style = MaterialTheme.typography.bodySmall)
                    }
                    FilledTonalIconButton(onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                        context.startActivity(dialIntent)
                    }) {
                        Icon(Icons.Default.Call, contentDescription = "Call $title")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTab(
    name: String,
    studentId: String,
    department: String,
    completedTasks: Int,
    totalTasks: Int,
    modifier: Modifier = Modifier
) {
    val qrBitmap = remember(studentId, name) {
        generateDeterministicQrBitmap("$studentId|$name|$department")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E3A8A), Color(0xFF1E293B))
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "OFFICIAL FRESHERS PASS",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF2DD4BF),
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Student QR Code",
                        modifier = Modifier
                            .size(140.dp)
                            .padding(10.dp)
                    )
                }

                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Reg ID: $studentId",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = department,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF93C5FD)
                )
                Spacer(modifier = Modifier.height(6.dp))
                CampusBadge(
                    text = "Milestones Verified: $completedTasks / $totalTasks",
                    containerColor = Color.White.copy(alpha = 0.16f),
                    contentColor = Color.White
                )
            }
        }
    }
}

private fun generateDeterministicQrBitmap(seedText: String): Bitmap {
    val size = 21
    val scale = 10
    val bitmap = Bitmap.createBitmap(size * scale, size * scale, Bitmap.Config.ARGB_8888)
    val hash = seedText.hashCode()

    for (y in 0 until size) {
        for (x in 0 until size) {
            val isFinder = (x < 7 && y < 7) || (x >= size - 7 && y < 7) || (x < 7 && y >= size - 7)
            val isBlack = if (isFinder) {
                val fx = if (x >= size - 7) x - (size - 7) else x
                val fy = if (y >= size - 7) y - (size - 7) else y
                fx == 0 || fx == 6 || fy == 0 || fy == 6 || (fx in 2..4 && fy in 2..4)
            } else {
                ((hash shr ((x + y * 3) % 31)) and 1) == 1 || ((x * 7 + y * 13 + seedText.length) % 3 == 0)
            }
            val color = if (isBlack) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            for (dy in 0 until scale) {
                for (dx in 0 until scale) {
                    bitmap.setPixel(x * scale + dx, y * scale + dy, color)
                }
            }
        }
    }
    return bitmap
}