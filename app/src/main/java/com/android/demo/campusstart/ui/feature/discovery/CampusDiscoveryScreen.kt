package com.android.demo.campusstart.ui.feature.discovery

import com.android.demo.campusstart.data.seed.LpuDemoSeed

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.android.demo.campusstart.navigation.Route
import com.android.demo.campusstart.ui.components.CampusBadge
import com.android.demo.campusstart.ui.components.EmptyStateView
import com.android.demo.campusstart.ui.components.LoadingSkeletonList
import com.android.demo.campusstart.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusDiscoveryScreen(
    viewModel: CampusDiscoveryViewModel,
    onBack: () -> Unit,
    onNavigate: (Route) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Campus Discovery & Virtual Tour", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            LoadingSkeletonList(
                itemCount = 4,
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
            )
            return@Scaffold
        }

        val uni = state.university
        if (uni == null) {
            EmptyStateView(
                title = "No university selected",
                description = "Choose a university to explore its campus tour, history, and departments.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // Video Introduction Section (Media3 ExoPlayer when authorized video URL exists)
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "University Introduction Video",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        if (uni.introVideoUrl.isNotBlank()) {
                            CampusVideoPlayer(
                                videoUrl = uni.introVideoUrl,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Authorized Campus Video Pending",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "This demo university does not include external video media to avoid unverified third-party footage. Administrators can attach an authorized university MP4 URL in the Admin Console.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Virtual Tour Stops & Campus Facilities Carousel
            item {
                SectionHeader(
                    title = "Virtual Tour & Campus Facilities",
                    actionText = "Open Map",
                    onActionClick = { onNavigate(Route.Explore) }
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.locations, key = { it.locationId }) { loc ->
                        ElevatedCard(
                            onClick = { onNavigate(Route.LocationDetail(loc.locationId)) },
                            modifier = Modifier.width(260.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                val firstImage = loc.imageUrlsCsv.split(",")
                                    .firstOrNull { it.isNotBlank() }
                                if (firstImage != null) {
                                    AsyncImage(
                                        model = firstImage.trim(),
                                        contentDescription = loc.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                                CampusBadge(text = loc.category)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = loc.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = loc.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3
                                )
                                if (loc.openingHours.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Hours: ${loc.openingHours}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // History, Vision & Mission
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "History, Vision & Mission",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text("Overview & History", fontWeight = FontWeight.SemiBold)
                        Text(uni.history, style = MaterialTheme.typography.bodyMedium)

                        Text("Vision", fontWeight = FontWeight.SemiBold)
                        Text(uni.vision, style = MaterialTheme.typography.bodyMedium)

                        Text("Mission", fontWeight = FontWeight.SemiBold)
                        Text(uni.mission, style = MaterialTheme.typography.bodyMedium)

                        val links = buildList {
                            if (uni.website.isNotBlank()) add("Visit University Website" to uni.website)
                            if (uni.portalUrl.isNotBlank() && uni.universityId == LpuDemoSeed.ID) {
                                add("Open LPU UMS" to uni.portalUrl)
                                add("Take the LPU Campus Tour" to LpuDemoSeed.TOUR_URL)
                            }
                        }
                        for ((label, url) in links) {
                            Button(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            ) {
                                Icon(
                                    Icons.Default.OpenInBrowser,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(label)
                            }
                        }
                    }
                }
            }

            // Academic Departments
            item {
                SectionHeader(title = "Academic Departments")
            }
            items(state.departments, key = { it.departmentId }) { dept ->
                OutlinedCard(
                    onClick = { onNavigate(Route.DepartmentDetail(dept.departmentId)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dept.name, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${dept.code} • ${dept.buildingName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusVideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val player = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
            playWhenReady = false
        }
    }

    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
            }
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentDetailScreen(
    departmentId: String,
    viewModel: CampusDiscoveryViewModel,
    onBack: () -> Unit,
    onExploreMap: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dept = state.departments.firstOrNull { it.departmentId == departmentId }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(dept?.code ?: "Department", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (dept == null) {
            EmptyStateView(
                title = "Department not found",
                description = "This department may belong to another university.",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampusBadge(text = dept.code)
            Text(
                text = dept.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(dept.description, style = MaterialTheme.typography.bodyLarge)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Apartment, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Building: ${dept.buildingName}")
                    }
                    if (dept.hodName.isNotBlank()) {
                        Text("Head of Department: ${dept.hodName}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (dept.contactEmail.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(dept.contactEmail)
                        }
                    }
                }
            }

            Text("Programs & Courses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            dept.coursesCsv.split(",").filter { it.isNotBlank() }.forEach { course ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = course.trim(),
                        modifier = Modifier.padding(14.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onExploreMap, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Locate on Map")
                }
                if (dept.contactEmail.isNotBlank()) {
                    Button(
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${dept.contactEmail}"))
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Email Dept")
                    }
                }
            }
        }
    }
}
