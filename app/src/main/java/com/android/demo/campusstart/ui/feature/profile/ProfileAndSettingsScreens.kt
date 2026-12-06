package com.android.demo.campusstart.ui.feature.profile

import android.Manifest
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.demo.campusstart.BuildConfig
import com.android.demo.campusstart.core.datastore.ThemeMode
import com.android.demo.campusstart.navigation.Route
import com.android.demo.campusstart.ui.components.CampusBadge
import com.android.demo.campusstart.ui.components.SectionHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showEditSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { evt ->
            if (evt is ProfileUiEvent.Message) {
                snackbarHostState.showSnackbar(evt.text)
            }
        }
    }

    val name = state.studentProfile?.name?.ifBlank { null } ?: state.session?.displayName ?: "Student"
    val studentId = state.studentProfile?.studentId?.ifBlank { null } ?: "DEMO-2026"
    val department = state.studentProfile?.department?.ifBlank { null } ?: "Computer Science"
    val course = state.studentProfile?.course?.ifBlank { null } ?: "B.Tech"
    val year = state.studentProfile?.academicYear?.ifBlank { null } ?: "1st Year"
    val uniName = state.university?.name ?: "CampusStart"

    val qrBitmap = remember(studentId, name, state.preferences.activeUniversityId) {
        generateStudentPassBitmap("${state.preferences.activeUniversityId}|$studentId|$name")
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Student Profile",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = { showEditSheet = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                        }
                        IconButton(onClick = { onNavigate(Route.Settings) }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                }
            }

            // Digital Student ID Pass
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uniName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF2DD4BF),
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                        Surface(shape = RoundedCornerShape(12.dp), color = Color.White) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Digital student pass code",
                                modifier = Modifier
                                    .size(124.dp)
                                    .padding(8.dp)
                            )
                        }

                        Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("ID: $studentId • $course ($year)", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                        Text(department, style = MaterialTheme.typography.bodySmall, color = Color(0xFF93C5FD))

                        CampusBadge(
                            text = "Onboarding: ${state.completedTasks} / ${state.tasks.size}",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White
                        )
                    }
                }
            }

            // University & Role Info
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Active University", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(uniName, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Role: ${state.session?.role?.displayName ?: "Student"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedButton(onClick = { onNavigate(Route.UniversitySelection) }) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Switch")
                        }
                    }
                }
            }

            // Favorite Locations
            item {
                SectionHeader(
                    title = "Favorite Campus Locations (${state.favoriteLocations.size})",
                    actionText = "Explore",
                    onActionClick = { onNavigate(Route.Explore) }
                )
            }
            if (state.favoriteLocations.isEmpty()) {
                item {
                    Text(
                        text = "Mark buildings as favorites in Campus Explorer for quick access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(state.favoriteLocations, key = { it.locationId }) { loc ->
                    OutlinedCard(
                        onClick = { onNavigate(Route.LocationDetail(loc.locationId)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(loc.name, fontWeight = FontWeight.SemiBold)
                            Text(loc.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Saved Events
            item {
                SectionHeader(
                    title = "Saved Events (${state.savedEvents.size})",
                    actionText = "Events",
                    onActionClick = { onNavigate(Route.Events) }
                )
            }
            if (state.savedEvents.isEmpty()) {
                item {
                    Text(
                        text = "Bookmark events on the Events tab to view them here offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(state.savedEvents, key = { it.eventId }) { evt ->
                    OutlinedCard(
                        onClick = { onNavigate(Route.EventDetail(evt.eventId)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(evt.title, fontWeight = FontWeight.SemiBold)
                            Text(evt.venue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        var editName by remember(name) { mutableStateOf(name) }
        var editId by remember(studentId) { mutableStateOf(studentId) }
        var editDept by remember(department) { mutableStateOf(department) }
        var editCourse by remember(course) { mutableStateOf(course) }
        var editYear by remember(year) { mutableStateOf(year) }

        ModalBottomSheet(onDismissRequest = { showEditSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text("Edit Student Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = editId, onValueChange = { editId = it }, label = { Text("Student / Roll ID") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = editDept, onValueChange = { editDept = it }, label = { Text("Department") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = editCourse, onValueChange = { editCourse = it }, label = { Text("Course (e.g., B.Tech)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = editYear, onValueChange = { editYear = it }, label = { Text("Academic Year") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        viewModel.updateProfile(editName, editId, editDept, editCourse, editYear)
                        showEditSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Profile") }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    onOpenSupport: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setNotificationsEnabled(granted)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { evt ->
            when (evt) {
                is ProfileUiEvent.Message -> snackbarHostState.showSnackbar(evt.text)
                ProfileUiEvent.SignedOut -> onSignedOut()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Accessibility", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.preferences.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Language (App & AI Assistant)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("en" to "English", "te" to "తెలుగు", "hi" to "हिन्दी").forEach { (code, label) ->
                                FilterChip(
                                    selected = state.preferences.languageCode == code,
                                    onClick = { viewModel.setLanguage(code) },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Accessibility", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("High-Contrast Mode", fontWeight = FontWeight.Medium)
                                Text("Increases text and surface contrast", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = state.preferences.highContrast,
                                onCheckedChange = viewModel::setHighContrast
                            )
                        }
                        Text("Text Scale: ${(state.preferences.fontScaleMultiplier * 100).toInt()}%")
                        Slider(
                            value = state.preferences.fontScaleMultiplier,
                            onValueChange = viewModel::setFontScale,
                            valueRange = 0.85f..1.35f
                        )
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Notifications & Offline Sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Campus Alerts & Reminders", fontWeight = FontWeight.Medium)
                                Text("Event and assignment notifications", style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = state.preferences.notificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.setNotificationsEnabled(enable)
                                    }
                                }
                            )
                        }
                        val lastSyncText = if (state.preferences.lastSyncMillis > 0L) {
                            SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                                .format(Date(state.preferences.lastSyncMillis))
                        } else {
                            "Local cache active"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Last sync: $lastSyncText", style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = viewModel::syncOfflineData) {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sync Now")
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Privacy, Support & About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("CampusStart v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { showPrivacyDialog = true }) {
                            Text("Privacy Policy & Terms Summary")
                        }
                        TextButton(onClick = onOpenSupport) {
                            Text("Help & Student Support")
                        }
                        OutlinedButton(
                            onClick = viewModel::signOut,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Out")
                        }
                        Button(
                            onClick = { showDeleteDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Request Account Deletion")
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy & Terms") },
            text = {
                Text(
                    "CampusStart collects only the minimum profile details you provide (name, registration ID, department, and selected university) to personalize onboarding and campus services. Location permission is requested only when you tap location features on the map. You can delete your account and associated data at any time from Settings."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account & Local Data?") },
            text = {
                Text("This clears your local profile and submits a permanent account deletion request for your cloud student data and AI conversation history.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteAccount()
                }) {
                    Text("Confirm Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

private fun generateStudentPassBitmap(seedText: String): Bitmap {
    val size = 21
    val scale = 8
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
