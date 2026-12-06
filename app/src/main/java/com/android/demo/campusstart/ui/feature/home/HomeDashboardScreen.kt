package com.android.demo.campusstart.ui.feature.home

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.HelpCenter
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.demo.campusstart.navigation.Route
import com.android.demo.campusstart.ui.components.CampusBadge
import com.android.demo.campusstart.ui.components.LoadingSkeletonList
import com.android.demo.campusstart.ui.components.OfflineStatusBanner
import com.android.demo.campusstart.ui.components.SectionHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    viewModel: HomeDashboardViewModel,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val displayName = state.studentProfile?.name?.ifBlank { null }
        ?: state.session?.displayName?.ifBlank { null }
        ?: "Student"

    val animatedProgress by animateFloatAsState(
        targetValue = state.onboardingProgress,
        animationSpec = tween(durationMillis = 600),
        label = "dashboardProgressRing"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        item {
            OfflineStatusBanner(
                isOnline = state.isOnline,
                isCachedDemo = state.isDemoMode
            )
        }

        // Welcome & University Switcher Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(46.dp)
                            .clickable { onNavigate(Route.Profile) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Welcome, $displayName",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.university?.name ?: "Select University",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row {
                    IconButton(onClick = { viewModel.triggerSyncNow() }) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sync campus data"
                        )
                    }
                    FilledTonalButton(
                        onClick = { onNavigate(Route.UniversitySelection) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Switch", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Smart Global Search Bar
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Search buildings, events, notices, FAQs, services...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.searchQuery.isNotBlank()) {
            if (state.searchResults.isEmpty()) {
                item {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No campus items matched \"${state.searchQuery}\". Try asking the AI Assistant!",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(state.searchResults, key = { "${it.targetType}_${it.id}" }) { result ->
                    ElevatedCard(
                        onClick = {
                            when (result.targetType) {
                                SearchTargetType.LOCATION -> onNavigate(Route.LocationDetail(result.id))
                                SearchTargetType.DEPARTMENT -> onNavigate(Route.DepartmentDetail(result.id))
                                SearchTargetType.EVENT -> onNavigate(Route.EventDetail(result.id))
                                SearchTargetType.ANNOUNCEMENT -> onNavigate(Route.Announcements)
                                SearchTargetType.ACADEMIC -> onNavigate(Route.AcademicCompanion)
                                SearchTargetType.FAQ -> onNavigate(Route.AiAssistant)
                                SearchTargetType.SERVICE -> when (result.id) {
                                    "support" -> onNavigate(Route.SupportCenter)
                                    "marketplace" -> onNavigate(Route.Marketplace)
                                    "lost_found" -> onNavigate(Route.LostAndFound)
                                    "clubs" -> onNavigate(Route.Clubs)
                                    "food" -> onNavigate(Route.FoodGuide)
                                    "careers" -> onNavigate(Route.CareerHub)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(result.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    result.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            CampusBadge(text = result.category)
                        }
                    }
                }
            }
        } else if (state.isLoading) {
            item { LoadingSkeletonList(itemCount = 4) }
        } else {
            // Campus Hero Banner & Virtual Tour CTA
            item {
                val primaryColor = state.university?.let { Color(it.brandPrimaryHex) }
                    ?: MaterialTheme.colorScheme.primary
                val secondaryColor = state.university?.let { Color(it.brandSecondaryHex) }
                    ?: MaterialTheme.colorScheme.secondary

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(primaryColor, secondaryColor)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = state.university?.shortName ?: "Campus",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.university?.name ?: "Smart Campus Companion",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = state.university?.description.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate(Route.CampusDiscovery) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = primaryColor
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Campus Tour")
                            }
                            FilledTonalButton(
                                onClick = { onNavigate(Route.AiAssistant) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ask AI")
                            }
                        }
                    }
                }
            }

            // Quick Actions Carousel
            item {
                val quickActions = listOf(
                    Triple("Explore Map", Icons.Default.Explore) { onNavigate(Route.Explore) },
                    Triple("AI Assistant", Icons.Default.AutoAwesome) { onNavigate(Route.AiAssistant) },
                    Triple("Academics", Icons.AutoMirrored.Filled.MenuBook) { onNavigate(Route.AcademicCompanion) },
                    Triple("Notice Board", Icons.Default.Campaign) { onNavigate(Route.Announcements) },
                    Triple("Emergency SOS", Icons.Default.Emergency) {
                        val phone = state.university?.emergencyPhone ?: "112"
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                    }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(quickActions) { (label, icon, action) ->
                        ElevatedCard(
                            onClick = action,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(104.dp)
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (label == "Emergency SOS") {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Onboarding Progress Ring Card
            item {
                ElevatedCard(
                    onClick = { onNavigate(Route.OnboardingChecklist) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(64.dp)
                        ) {
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            val ringColor = MaterialTheme.colorScheme.primary
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${(animatedProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Student Onboarding Progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.completedOnboardingCount} of ${state.onboardingTasks.size} steps completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap to open Admission, First Day & Week 1 guides",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Upcoming Events
            item {
                SectionHeader(
                    title = "Upcoming Campus Events",
                    actionText = "See all",
                    onActionClick = { onNavigate(Route.Events) }
                )
            }
            item {
                val dateFmt = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.upcomingEvents, key = { it.eventId }) { event ->
                        OutlinedCard(
                            onClick = { onNavigate(Route.EventDetail(event.eventId)) },
                            modifier = Modifier.width(248.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                CampusBadge(text = event.category)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${dateFmt.format(Date(event.startTimeMillis))} • ${event.venue}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Important Announcements
            item {
                SectionHeader(
                    title = "Important Announcements",
                    actionText = "Notice Board",
                    onActionClick = { onNavigate(Route.Announcements) }
                )
            }
            items(state.announcements.take(2), key = { it.announcementId }) { notice ->
                ElevatedCard(
                    onClick = { onNavigate(Route.Announcements) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CampusBadge(text = notice.category)
                            Text(
                                text = notice.publishedBy,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(notice.title, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = notice.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Academic Reminders
            if (state.academicReminders.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Academic Schedule & Tasks",
                        actionText = "Open",
                        onActionClick = { onNavigate(Route.AcademicCompanion) }
                    )
                }
                items(state.academicReminders.take(2), key = { it.itemId }) { item ->
                    OutlinedCard(
                        onClick = { onNavigate(Route.AcademicCompanion) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${item.subjectName} • ${item.startTime.ifBlank { item.itemType }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Recently Viewed Locations
            if (state.recentLocations.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Recently Viewed Locations",
                        actionText = "Explore",
                        onActionClick = { onNavigate(Route.Explore) }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.recentLocations, key = { it.locationId }) { loc ->
                            AssistChip(
                                onClick = { onNavigate(Route.LocationDetail(loc.locationId)) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(loc.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
            }

            // Student Services Grid
            item {
                SectionHeader(title = "Campus Services & Communities")
                Spacer(modifier = Modifier.height(8.dp))
                val services = buildList {
                    add(ServiceTile("Support & SOS", Icons.AutoMirrored.Filled.HelpCenter, Route.SupportCenter))
                    add(ServiceTile("Marketplace", Icons.Default.Storefront, Route.Marketplace))
                    add(ServiceTile("Lost & Found", Icons.Default.LocationOn, Route.LostAndFound))
                    add(ServiceTile("Clubs", Icons.Default.Groups, Route.Clubs))
                    add(ServiceTile("Food Guide", Icons.Default.Restaurant, Route.FoodGuide))
                    add(ServiceTile("Career Hub", Icons.Default.Work, Route.CareerHub))
                    add(ServiceTile("Onboarding", Icons.Default.CheckCircle, Route.OnboardingChecklist))
                    if (state.canOpenAdmin) {
                        add(ServiceTile("Admin Console", Icons.Default.AdminPanelSettings, Route.AdminDashboard))
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    services.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { tile ->
                                ElevatedCard(
                                    onClick = { onNavigate(tile.route) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.title,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = tile.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ServiceTile(
    val title: String,
    val icon: ImageVector,
    val route: Route
)
