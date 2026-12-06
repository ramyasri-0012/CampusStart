package com.android.demo.campusstart.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.android.demo.campusstart.ui.feature.academics.AcademicCompanionScreen
import com.android.demo.campusstart.ui.feature.admin.AdminDashboardScreen
import com.android.demo.campusstart.ui.feature.ai.AiAssistantScreen
import com.android.demo.campusstart.ui.feature.ai.AiAssistantViewModel
import com.android.demo.campusstart.ui.feature.ai.AiChatHistoryScreen
import com.android.demo.campusstart.ui.feature.auth.AuthScreen
import com.android.demo.campusstart.ui.feature.discovery.CampusDiscoveryScreen
import com.android.demo.campusstart.ui.feature.discovery.CampusDiscoveryViewModel
import com.android.demo.campusstart.ui.feature.discovery.DepartmentDetailScreen
import com.android.demo.campusstart.ui.feature.events.AnnouncementsScreen
import com.android.demo.campusstart.ui.feature.events.EventDetailScreen
import com.android.demo.campusstart.ui.feature.events.EventsAndAcademicsViewModel
import com.android.demo.campusstart.ui.feature.events.EventsScreen
import com.android.demo.campusstart.ui.feature.explore.CampusExplorerScreen
import com.android.demo.campusstart.ui.feature.explore.CampusExplorerViewModel
import com.android.demo.campusstart.ui.feature.explore.LocationDetailScreen
import com.android.demo.campusstart.ui.feature.home.HomeDashboardScreen
import com.android.demo.campusstart.ui.feature.home.HomeDashboardViewModel
import com.android.demo.campusstart.ui.feature.onboarding.OnboardingHubScreen
import com.android.demo.campusstart.ui.feature.profile.ProfileScreen
import com.android.demo.campusstart.ui.feature.profile.ProfileViewModel
import com.android.demo.campusstart.ui.feature.profile.SettingsScreen
import com.android.demo.campusstart.ui.feature.services.CareerHubScreen
import com.android.demo.campusstart.ui.feature.services.ClubsScreen
import com.android.demo.campusstart.ui.feature.services.FoodGuideScreen
import com.android.demo.campusstart.ui.feature.services.LostAndFoundScreen
import com.android.demo.campusstart.ui.feature.services.MarketplaceScreen
import com.android.demo.campusstart.ui.feature.services.StudentServicesViewModel
import com.android.demo.campusstart.ui.feature.services.SupportCenterScreen
import com.android.demo.campusstart.ui.feature.university.AuthAndUniversityViewModel
import com.android.demo.campusstart.ui.feature.university.UniversitySelectionScreen
import com.android.demo.campusstart.ui.screens.OnboardingScreen
import com.android.demo.campusstart.ui.screens.SplashScreen
import com.android.demo.campusstart.ui.screens.WelcomeScreen
import com.android.demo.campusstart.ui.viewmodel.CampusViewModel

private data class BottomNavItem(
    val route: Route,
    val label: String,
    val icon: ImageVector
)

@Composable
fun CampusStartNavigation() {
    val navController = rememberNavController()
    val campusViewModel: CampusViewModel = hiltViewModel()
    val authUniViewModel: AuthAndUniversityViewModel = hiltViewModel()
    val uiState by campusViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authUniViewModel.uiState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomItems = listOf(
        BottomNavItem(Route.Home, "Home", Icons.Default.Home),
        BottomNavItem(Route.Explore, "Explore", Icons.Default.Explore),
        BottomNavItem(Route.Events, "Events", Icons.Default.Event),
        BottomNavItem(Route.AiAssistant, "AI Help", Icons.Default.AutoAwesome),
        BottomNavItem(Route.Profile, "Profile", Icons.Default.Person)
    )

    val showBottomBar = currentDestination?.let { dest ->
        bottomItems.any { dest.hasRoute(it.route::class) }
    } == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        val selected = currentDestination?.hasRoute(item.route::class) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Splash,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Route.Splash> {
                SplashScreen(
                    isLoading = uiState.isLoading || authState.isLoading,
                    onSplashFinished = {
                        val nextRoute: Route = when {
                            uiState.studentProfile?.isOnboarded == true -> Route.Home
                            authState.session?.isAuthenticated == true -> Route.Welcome
                            else -> Route.Welcome
                        }
                        navController.navigate(nextRoute) {
                            popUpTo<Route.Splash> { inclusive = true }
                        }
                    }
                )
            }

            composable<Route.Welcome> {
                WelcomeScreen(
                    onGetStarted = {
                        navController.navigate(Route.Auth)
                    }
                )
            }

            composable<Route.Auth> {
                AuthScreen(
                    viewModel = authUniViewModel,
                    onAuthenticated = {
                        navController.navigate(Route.UniversitySelection) {
                            popUpTo<Route.Auth> { inclusive = true }
                        }
                    }
                )
            }

            composable<Route.UniversitySelection> {
                val canGoBack = navController.previousBackStackEntry != null &&
                    uiState.studentProfile?.isOnboarded == true
                UniversitySelectionScreen(
                    viewModel = authUniViewModel,
                    canNavigateBack = canGoBack,
                    onBack = { navController.popBackStack() },
                    onUniversitySelected = {
                        if (uiState.studentProfile?.isOnboarded == true) {
                            navController.navigate(Route.Home) {
                                popUpTo<Route.Home> { inclusive = true }
                            }
                        } else {
                            navController.navigate(Route.Onboarding)
                        }
                    }
                )
            }

            composable<Route.Onboarding> {
                OnboardingScreen(
                    viewModel = campusViewModel,
                    onComplete = {
                        navController.navigate(Route.Home) {
                            popUpTo<Route.Welcome> { inclusive = true }
                        }
                    }
                )
            }

            composable<Route.Home> {
                val homeVm: HomeDashboardViewModel = hiltViewModel()
                HomeDashboardScreen(
                    viewModel = homeVm,
                    onNavigate = { target -> navController.navigate(target) }
                )
            }

            composable<Route.Explore> {
                val exploreVm: CampusExplorerViewModel = hiltViewModel()
                CampusExplorerScreen(
                    viewModel = exploreVm,
                    onOpenLocationDetail = { locationId ->
                        navController.navigate(Route.LocationDetail(locationId))
                    }
                )
            }

            composable<Route.LocationDetail> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.LocationDetail>()
                val exploreVm: CampusExplorerViewModel = hiltViewModel()
                LocationDetailScreen(
                    locationId = args.locationId,
                    viewModel = exploreVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.CampusDiscovery> {
                val discoveryVm: CampusDiscoveryViewModel = hiltViewModel()
                CampusDiscoveryScreen(
                    viewModel = discoveryVm,
                    onBack = { navController.popBackStack() },
                    onNavigate = { target -> navController.navigate(target) }
                )
            }

            composable<Route.DepartmentDetail> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.DepartmentDetail>()
                val discoveryVm: CampusDiscoveryViewModel = hiltViewModel()
                DepartmentDetailScreen(
                    departmentId = args.departmentId,
                    viewModel = discoveryVm,
                    onBack = { navController.popBackStack() },
                    onExploreMap = { navController.navigate(Route.Explore) }
                )
            }

            composable<Route.Events> {
                val eventsVm: EventsAndAcademicsViewModel = hiltViewModel()
                EventsScreen(
                    viewModel = eventsVm,
                    onOpenEventDetail = { eventId ->
                        navController.navigate(Route.EventDetail(eventId))
                    },
                    onOpenAnnouncements = {
                        navController.navigate(Route.Announcements)
                    }
                )
            }

            composable<Route.EventDetail> { backStackEntry ->
                val args = backStackEntry.toRoute<Route.EventDetail>()
                val eventsVm: EventsAndAcademicsViewModel = hiltViewModel()
                EventDetailScreen(
                    eventId = args.eventId,
                    viewModel = eventsVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.Announcements> {
                val eventsVm: EventsAndAcademicsViewModel = hiltViewModel()
                AnnouncementsScreen(
                    viewModel = eventsVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.AcademicCompanion> {
                val eventsVm: EventsAndAcademicsViewModel = hiltViewModel()
                AcademicCompanionScreen(
                    viewModel = eventsVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.OnboardingChecklist> {
                OnboardingHubScreen(
                    viewModel = campusViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenMap = { task ->
                        campusViewModel.focusTaskOnMap(task)
                        navController.navigate(Route.Explore)
                    }
                )
            }

            composable<Route.AiAssistant> {
                val aiVm: AiAssistantViewModel = hiltViewModel()
                AiAssistantScreen(
                    viewModel = aiVm,
                    onOpenHistory = { navController.navigate(Route.AiChatHistory) }
                )
            }

            composable<Route.AiChatHistory> {
                val aiVm: AiAssistantViewModel = hiltViewModel()
                AiChatHistoryScreen(
                    viewModel = aiVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.SupportCenter> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                SupportCenterScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.Marketplace> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                MarketplaceScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.LostAndFound> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                LostAndFoundScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.Clubs> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                ClubsScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.FoodGuide> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                FoodGuideScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.CareerHub> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                CareerHubScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<Route.Profile> {
                val profileVm: ProfileViewModel = hiltViewModel()
                ProfileScreen(
                    viewModel = profileVm,
                    onNavigate = { target -> navController.navigate(target) }
                )
            }

            composable<Route.Settings> {
                val profileVm: ProfileViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = profileVm,
                    onBack = { navController.popBackStack() },
                    onSignedOut = {
                        navController.navigate(Route.Auth) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onOpenSupport = { navController.navigate(Route.SupportCenter) }
                )
            }

            composable<Route.AdminDashboard> {
                val servicesVm: StudentServicesViewModel = hiltViewModel()
                AdminDashboardScreen(
                    viewModel = servicesVm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
