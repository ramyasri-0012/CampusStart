package com.android.demo.campusstart.ui.feature.services

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.demo.campusstart.data.seed.LpuDemoSeed
import com.android.demo.campusstart.ui.components.CampusBadge
import com.android.demo.campusstart.ui.components.EmptyStateView
import com.android.demo.campusstart.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportCenterScreen(
    viewModel: StudentServicesViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showTicketSheet by remember { mutableStateOf(false) }
    var showFeedbackSheet by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf("HELP") }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { snackbarHostState.showSnackbar(it) }
    }

    val helplines = if (state.university?.universityId == LpuDemoSeed.ID) listOf(
        Triple("Emergency services", state.university?.emergencyPhone ?: "112", "India emergency response"),
        Triple("LPU general enquiries", LpuDemoSeed.GENERAL_PHONE, "University contact desk")
    ) else listOf(
        Triple("Emergency & Anti-Ragging 24x7", state.university?.emergencyPhone ?: "18001805522", "Immediate Safety Support"),
        Triple("University Support Desk", "+910000000101", "Admissions, ID & General Queries"),
        Triple("Campus Medical Aid", "+910000000104", "Health & First Aid"),
        Triple("IT & Portal Helpdesk", "+910000000105", "Student Email & Wi-Fi")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Support Center", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { showFeedbackSheet = true }) {
                        Icon(Icons.Default.Feedback, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Feedback")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showTicketSheet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Ticket") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedSection == "HELP",
                    onClick = { selectedSection = "HELP" },
                    label = { Text("Contacts & FAQs") }
                )
                FilterChip(
                    selected = selectedSection == "TICKETS",
                    onClick = { selectedSection = "TICKETS" },
                    label = { Text("My Tickets (${state.tickets.size})") }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                if (selectedSection == "HELP") {
                    item { SectionHeader(title = "Emergency & Support Helplines") }
                    items(helplines) { (title, phone, subtitle) ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "$subtitle • $phone",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalIconButton(onClick = {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call $title")
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionHeader(title = "Frequently Asked Questions")
                    }
                    items(state.faqs, key = { it.faqId }) { faq ->
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                CampusBadge(text = faq.category)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(faq.question, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = faq.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    if (state.tickets.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No support tickets yet",
                                description = "Tap New Ticket to request Academic, IT, Hostel, Transport, Library, or Medical support."
                            )
                        }
                    } else {
                        items(state.tickets, key = { it.ticketId }) { ticket ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        CampusBadge(text = ticket.category)
                                        CampusBadge(
                                            text = ticket.status,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(ticket.title, fontWeight = FontWeight.Bold)
                                    Text(ticket.description, style = MaterialTheme.typography.bodySmall)
                                    if (ticket.latestResponse.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = ticket.latestResponse,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTicketSheet) {
        val categories = listOf("Academic", "IT", "Hostel", "Transport", "Library", "Administrative", "Medical")
        var selectedCategory by remember { mutableStateOf("Academic") }
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { showTicketSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text("Submit Support Ticket", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Ticket Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe your issue") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        viewModel.submitSupportTicket(title, description, selectedCategory)
                        showTicketSheet = false
                        selectedSection = "TICKETS"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit Ticket")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showFeedbackSheet) {
        var category by remember { mutableStateOf("Campus Facilities") }
        var comment by remember { mutableStateOf("") }
        var rating by remember { mutableFloatStateOf(4f) }

        ModalBottomSheet(onDismissRequest = { showFeedbackSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text("Campus Feedback & Suggestions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Service / Facility") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Rating: ${rating.toInt()} / 5")
                Slider(value = rating, onValueChange = { rating = it }, valueRange = 1f..5f, steps = 3)
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Your feedback") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.submitFeedback(category, comment, rating.toInt())
                        showFeedbackSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send Feedback")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
