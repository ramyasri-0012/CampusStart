package com.android.demo.campusstart.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable data object Splash : Route
    @Serializable data object Welcome : Route
    @Serializable data object Auth : Route
    @Serializable data object UniversitySelection : Route
    @Serializable data object Onboarding : Route

    // 5 Primary Bottom Navigation Destinations
    @Serializable data object Home : Route
    @Serializable data object Explore : Route
    @Serializable data object Events : Route
    @Serializable data object AiAssistant : Route
    @Serializable data object Profile : Route

    // Detailed & Secondary Screens
    @Serializable data object CampusDiscovery : Route
    @Serializable data class LocationDetail(val locationId: String) : Route
    @Serializable data class DepartmentDetail(val departmentId: String) : Route
    @Serializable data class EventDetail(val eventId: String) : Route
    @Serializable data object Announcements : Route
    @Serializable data object OnboardingChecklist : Route
    @Serializable data object AcademicCompanion : Route
    @Serializable data object SupportCenter : Route
    @Serializable data object Marketplace : Route
    @Serializable data object LostAndFound : Route
    @Serializable data object Clubs : Route
    @Serializable data object FoodGuide : Route
    @Serializable data object CareerHub : Route
    @Serializable data object Settings : Route
    @Serializable data object AiChatHistory : Route
    @Serializable data object AdminDashboard : Route
}
