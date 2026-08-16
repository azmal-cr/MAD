package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.AppDatabase
import com.example.data.repository.EventRepository
import com.example.ui.components.BookingBottomSheet
import com.example.ui.components.LocationSelectorDialog
import com.example.ui.components.TopNavBar
import com.example.ui.screens.DigitalPassDetailDialog
import com.example.ui.screens.MyBookingsScreen
import com.example.ui.screens.OrganizerDashboardScreen
import com.example.ui.screens.UserFeedScreen
import com.example.ui.theme.AmberVibe
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.ElectricIndigoLight
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import com.example.ui.viewmodel.EventHubViewModel
import com.example.ui.viewmodel.EventHubViewModelFactory
import com.example.ui.viewmodel.UserRole
import com.example.ui.viewmodel.UserTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventHubApp() {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = EventRepository(database.eventDao(), database.bookingDao())
    val viewModel: EventHubViewModel = viewModel(
        factory = EventHubViewModelFactory(repository)
    )

    // State collections
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val userTab by viewModel.userTab.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isLocationDialogVisible by viewModel.isLocationDialogVisible.collectAsStateWithLifecycle()

    val filteredEvents by viewModel.filteredEvents.collectAsStateWithLifecycle()
    val allEvents by viewModel.allEvents.collectAsStateWithLifecycle()
    val allBookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val analytics by viewModel.organizerAnalytics.collectAsStateWithLifecycle()
    val createEventState by viewModel.createEventState.collectAsStateWithLifecycle()
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()
    val selectedPassDetail by viewModel.selectedPassDetail.collectAsStateWithLifecycle()

    val bookingSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Slate950,
        topBar = {
            TopNavBar(
                selectedCity = selectedCity,
                currentRole = currentRole,
                onCityClick = { viewModel.toggleLocationDialog(true) },
                onRoleChange = { viewModel.switchRole(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Slate950)
        ) {
            when (currentRole) {
                UserRole.USER -> {
                    when (userTab) {
                        UserTab.LIVE_FEED -> {
                            UserFeedScreen(
                                events = filteredEvents,
                                userTab = userTab,
                                bookingsCount = allBookings.size,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                onTabChange = { viewModel.switchUserTab(it) },
                                onSearchChange = { viewModel.updateSearchQuery(it) },
                                onCategorySelect = { viewModel.selectCategory(it) },
                                onBookNowClick = { viewModel.startBooking(it) },
                                onSwitchToOrganizer = {
                                    viewModel.switchRole(UserRole.ORGANIZER)
                                    viewModel.toggleCreateForm(true)
                                }
                            )
                        }

                        UserTab.MY_BOOKINGS -> {
                            ColumnWrapperWithSubTabs(
                                userTab = userTab,
                                bookingsCount = allBookings.size,
                                onTabChange = { viewModel.switchUserTab(it) }
                            ) {
                                MyBookingsScreen(
                                    bookings = allBookings,
                                    onSelectPass = { viewModel.openPassDetail(it) },
                                    onBrowseEvents = { viewModel.switchUserTab(UserTab.LIVE_FEED) }
                                )
                            }
                        }
                    }
                }

                UserRole.ORGANIZER -> {
                    OrganizerDashboardScreen(
                        analytics = analytics,
                        events = allEvents,
                        createEventState = createEventState,
                        onToggleForm = { viewModel.toggleCreateForm(it) },
                        onUpdateField = { title, category, dateTime, venue, city, totalCapacity, price, imageUrl, vibe, description, matchScore ->
                            viewModel.updateCreateEventField(
                                title = title,
                                category = category,
                                dateTime = dateTime,
                                venue = venue,
                                city = city,
                                totalCapacity = totalCapacity,
                                price = price,
                                imageUrl = imageUrl,
                                vibe = vibe,
                                description = description,
                                matchScore = matchScore
                            )
                        },
                        onPublishEvent = { viewModel.publishEvent() },
                        onDeleteEvent = { viewModel.deleteEvent(it) }
                    )
                }
            }
        }
    }

    // Dialogs & Sheets
    if (isLocationDialogVisible) {
        LocationSelectorDialog(
            currentCity = selectedCity,
            onCitySelected = { viewModel.selectCity(it) },
            onDismiss = { viewModel.toggleLocationDialog(false) }
        )
    }

    if (bookingState.event != null) {
        BookingBottomSheet(
            state = bookingState,
            onQuantityChange = { viewModel.updateBookingQuantity(it) },
            onTierChange = { viewModel.updateBookingTier(it) },
            onUpiIdChange = { viewModel.updateUpiId(it) },
            onProceedToPayment = { viewModel.proceedToPayment() },
            onBackToSeats = { viewModel.backToSeatSelection() },
            onVerifyAndPay = { viewModel.processUpiPayment() },
            onDismiss = { viewModel.dismissBooking() },
            onViewTicket = {
                val completed = bookingState.completedBooking
                viewModel.dismissBooking()
                viewModel.switchRole(UserRole.USER)
                viewModel.switchUserTab(UserTab.MY_BOOKINGS)
                if (completed != null) {
                    viewModel.openPassDetail(completed)
                }
            },
            sheetState = bookingSheetState
        )
    }

    selectedPassDetail?.let { pass ->
        DigitalPassDetailDialog(
            booking = pass,
            onDismiss = { viewModel.openPassDetail(null) }
        )
    }
}

@Composable
private fun ColumnWrapperWithSubTabs(
    userTab: UserTab,
    bookingsCount: Int,
    onTabChange: (UserTab) -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Slate950)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isFeed = userTab == UserTab.LIVE_FEED
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isFeed) ElectricIndigo.copy(alpha = 0.2f) else Slate900)
                    .border(
                        1.dp,
                        if (isFeed) ElectricIndigo else Slate800,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onTabChange(UserTab.LIVE_FEED) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = null,
                        tint = if (isFeed) AmberVibe else Slate400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Live Events",
                        color = if (isFeed) Color.White else Slate400,
                        fontSize = 13.sp,
                        fontWeight = if (isFeed) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            val isBookings = userTab == UserTab.MY_BOOKINGS
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isBookings) ElectricIndigo.copy(alpha = 0.2f) else Slate900)
                    .border(
                        1.dp,
                        if (isBookings) ElectricIndigo else Slate800,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onTabChange(UserTab.MY_BOOKINGS) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = if (isBookings) ElectricIndigoLight else Slate400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "My Bookings ($bookingsCount)",
                        color = if (isBookings) Color.White else Slate400,
                        fontSize = 13.sp,
                        fontWeight = if (isBookings) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
        content()
    }
}
