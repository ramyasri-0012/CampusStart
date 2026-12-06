package com.android.demo.campusstart.ui.feature.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.demo.campusstart.data.repository.UserRole
import com.android.demo.campusstart.ui.components.CampusBadge
import com.android.demo.campusstart.ui.components.EmptyStateView
import com.android.demo.campusstart.ui.feature.services.StudentServicesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: StudentServicesViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var section by remember { mutableStateOf("PUBLISH") }

    val role = state.session?.role ?: UserRole.STUDENT
    val isAuthorizedRole = role in setOf(UserRole.FACULTY, UserRole.UNIVERSITY_ADMIN, UserRole.SUPER_ADMIN)
    val isDemoPreview = state.session?.isDemoMode == true

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("University Admin Console", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (!isAuthorizedRole && !isDemoPreview) {
            EmptyStateView(
                title = "Administrator Access Required",
                description = "Your Firebase account role (${role.displayName}) does not permit administrative writes. Firestore Security Rules enforce this server-side.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (!isAuthorizedRole && isDemoPreview) {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Demo Admin Preview (${state.university?.shortName ?: ""}): Changes update your local Room demo workspace only. Production writes require server-verified university_admin or faculty custom claims.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = section == "PUBLISH", onClick = { section = "PUBLISH" }, label = { Text("Publish") })
                FilterChip(selected = section == "MODERATE", onClick = { section = "MODERATE" }, label = { Text("Moderate") })
                FilterChip(selected = section == "TICKETS", onClick = { section = "TICKETS" }, label = { Text("Tickets & Feedback") })
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                when (section) {
                    "PUBLISH" -> {
                        item {
                            var annTitle by remember { mutableStateOf("") }
                            var annBody by remember { mutableStateOf("") }
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Publish Official Announcement", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Announcement Body") }, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        viewModel.publishOfficialAnnouncement(annTitle, annBody, "University announcements")
                                        annTitle = ""
                                        annBody = ""
                                    }) { Text("Publish Notice") }
                                }
                            }
                        }

                        item {
                            var evtTitle by remember { mutableStateOf("") }
                            var evtVenue by remember { mutableStateOf("") }
                            var evtDesc by remember { mutableStateOf("") }
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Create Campus Event", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = evtTitle, onValueChange = { evtTitle = it }, label = { Text("Event Title") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = evtVenue, onValueChange = { evtVenue = it }, label = { Text("Venue") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = evtDesc, onValueChange = { evtDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        viewModel.createOfficialEvent(evtTitle, evtDesc, "Technical events", evtVenue, "University Office")
                                        evtTitle = ""
                                        evtVenue = ""
                                        evtDesc = ""
                                    }) { Text("Create Event") }
                                }
                            }
                        }

                        item {
                            var faqQ by remember { mutableStateOf("") }
                            var faqA by remember { mutableStateOf("") }
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Add Verified FAQ (AI Grounding)", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = faqQ, onValueChange = { faqQ = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = faqA, onValueChange = { faqA = it }, label = { Text("Official Answer") }, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        viewModel.addVerifiedFaq("Official", faqQ, faqA)
                                        faqQ = ""
                                        faqA = ""
                                    }) { Text("Save FAQ") }
                                }
                            }
                        }

                        item {
                            var locName by remember { mutableStateOf("") }
                            var locCat by remember { mutableStateOf("LAB") }
                            var locDesc by remember { mutableStateOf("") }
                            var locHours by remember { mutableStateOf("9:00 AM - 5:00 PM") }
                            val uniLat = state.university?.centerLat ?: 16.8123
                            val uniLng = state.university?.centerLng ?: 81.2634
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Add Campus Building / Facility", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = locName, onValueChange = { locName = it }, label = { Text("Building / Facility Name") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = locCat, onValueChange = { locCat = it }, label = { Text("Category (LAB, LIBRARY, HOSTEL, etc.)") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = locDesc, onValueChange = { locDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = locHours, onValueChange = { locHours = it }, label = { Text("Opening Hours") }, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        viewModel.addOfficialLocation(locName, locCat, locDesc, locHours, uniLat, uniLng)
                                        locName = ""
                                        locDesc = ""
                                    }) { Text("Add Location") }
                                }
                            }
                        }

                        item {
                            var uniDesc by remember(state.university?.universityId) {
                                mutableStateOf(state.university?.description.orEmpty())
                            }
                            var uniEmail by remember(state.university?.universityId) {
                                mutableStateOf(state.university?.supportEmail.orEmpty())
                            }
                            var uniPhone by remember(state.university?.universityId) {
                                mutableStateOf(state.university?.emergencyPhone.orEmpty())
                            }
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Manage University Profile", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = uniDesc, onValueChange = { uniDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = uniEmail, onValueChange = { uniEmail = it }, label = { Text("Support Email") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = uniPhone, onValueChange = { uniPhone = it }, label = { Text("Emergency Phone") }, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        viewModel.updateUniversityProfile(uniDesc, uniEmail, uniPhone)
                                    }) { Text("Update University Profile") }
                                }
                            }
                        }
                    }

                    "MODERATE" -> {
                        items(state.marketplace, key = { it.id }) { listing ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    CampusBadge(text = "${listing.status} • Reports: ${listing.reportCount}")
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(listing.title, fontWeight = FontWeight.Bold)
                                    Text("By ${listing.sellerAlias}", style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = { viewModel.moderateListing(listing.id, "ACTIVE") }) {
                                            Text("Approve")
                                        }
                                        TextButton(onClick = { viewModel.moderateListing(listing.id, "REMOVED") }) {
                                            Text("Remove", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        items(state.tickets, key = { it.ticketId }) { ticket ->
                            var responseInput by remember(ticket.ticketId) { mutableStateOf(ticket.latestResponse) }
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CampusBadge(text = "${ticket.category} • ${ticket.status}")
                                    Text(ticket.title, fontWeight = FontWeight.Bold)
                                    Text(ticket.description, style = MaterialTheme.typography.bodySmall)
                                    OutlinedTextField(
                                        value = responseInput,
                                        onValueChange = { responseInput = it },
                                        label = { Text("Admin Response") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = {
                                            viewModel.updateSupportTicket(ticket, "IN_REVIEW", responseInput)
                                        }) { Text("Mark In Review") }
                                        TextButton(onClick = {
                                            viewModel.updateSupportTicket(ticket, "RESOLVED", responseInput)
                                        }) { Text("Resolve") }
                                    }
                                }
                            }
                        }
                        items(state.feedbackList, key = { it.id }) { fb ->
                            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    CampusBadge(text = "${fb.category} • Rating ${fb.rating}/5")
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(fb.comment)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
