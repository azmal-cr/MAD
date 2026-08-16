package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BookingEntity
import com.example.data.model.EventEntity
import com.example.data.repository.EventRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class UserRole {
    USER,
    ORGANIZER
}

enum class UserTab {
    LIVE_FEED,
    MY_BOOKINGS
}

enum class BookingStep {
    SELECT_SEATS,
    UPI_PAYMENT,
    PROCESSING,
    SUCCESS_TICKET
}

data class CreateEventState(
    val title: String = "",
    val category: String = "Tech Symposium",
    val dateTime: String = "Aug 24, 2026 • 06:30 PM",
    val venue: String = "IIT Madras Research Park",
    val city: String = "Chennai, TN",
    val totalCapacity: String = "200",
    val price: String = "499",
    val imageUrl: String = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800&auto=format&fit=crop&q=80",
    val vibe: String = "🔥 High Energy",
    val description: String = "Join industry leaders and innovators for an immersive evening of breakthroughs, live demos, and networking.",
    val matchScore: Int = 96,
    val isFormOpen: Boolean = false,
    val isSubmitting: Boolean = false,
    val formError: String? = null
)

data class BookingFlowState(
    val event: EventEntity? = null,
    val step: BookingStep = BookingStep.SELECT_SEATS,
    val quantity: Int = 1,
    val tier: String = "Standard Pass",
    val upiId: String = "user@okaxis",
    val isVerifyingUpi: Boolean = false,
    val errorMessage: String? = null,
    val completedBooking: BookingEntity? = null
)

class EventHubViewModel(
    private val repository: EventRepository
) : ViewModel() {

    // Roles & Navigation State
    private val _currentRole = MutableStateFlow(UserRole.USER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _userTab = MutableStateFlow(UserTab.LIVE_FEED)
    val userTab: StateFlow<UserTab> = _userTab.asStateFlow()

    private val _selectedCity = MutableStateFlow("Chennai, TN")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLocationDialogVisible = MutableStateFlow(false)
    val isLocationDialogVisible: StateFlow<Boolean> = _isLocationDialogVisible.asStateFlow()

    // Database Streams
    val allEvents: StateFlow<List<EventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Events Feed
    val filteredEvents: StateFlow<List<EventEntity>> = combine(
        allEvents,
        _selectedCategory,
        _searchQuery,
        _selectedCity
    ) { events, category, query, city ->
        events.filter { event ->
            val matchesCategory = (category == "All" || event.category.contains(category, ignoreCase = true))
            val matchesQuery = query.isBlank() || 
                event.title.contains(query, ignoreCase = true) || 
                event.venue.contains(query, ignoreCase = true) ||
                event.vibe.contains(query, ignoreCase = true)
            // Show all or filter by selected city if desired
            val matchesCity = city.isBlank() || event.city.contains(city.split(",")[0], ignoreCase = true) || city == "All Cities"
            matchesCategory && matchesQuery && matchesCity
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Organizer Live Analytics
    val organizerAnalytics: StateFlow<OrganizerAnalytics> = allEvents.combine(allBookings) { events, bookings ->
        val totalSold = events.sumOf { it.soldCount }
        val totalCapacity = events.sumOf { it.totalCapacity }
        val remaining = (totalCapacity - totalSold).coerceAtLeast(0)
        val totalRevenue = events.sumOf { it.soldCount * it.price }
        OrganizerAnalytics(
            totalTicketsSold = totalSold,
            remainingCapacity = remaining,
            totalRevenue = totalRevenue,
            activeEventsCount = events.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OrganizerAnalytics())

    // Organizer Event Creation Form State
    private val _createEventState = MutableStateFlow(CreateEventState())
    val createEventState: StateFlow<CreateEventState> = _createEventState.asStateFlow()

    // Booking Flow State
    private val _bookingState = MutableStateFlow(BookingFlowState())
    val bookingState: StateFlow<BookingFlowState> = _bookingState.asStateFlow()

    // Selected Pass for Fullscreen inspection
    private val _selectedPassDetail = MutableStateFlow<BookingEntity?>(null)
    val selectedPassDetail: StateFlow<BookingEntity?> = _selectedPassDetail.asStateFlow()

    fun switchRole(role: UserRole) {
        _currentRole.value = role
    }

    fun switchUserTab(tab: UserTab) {
        _userTab.value = tab
    }

    fun selectCity(city: String) {
        _selectedCity.value = city
        _isLocationDialogVisible.value = false
    }

    fun toggleLocationDialog(visible: Boolean) {
        _isLocationDialogVisible.value = visible
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Organizer Form Controls ---
    fun toggleCreateForm(open: Boolean) {
        _createEventState.update { it.copy(isFormOpen = open, formError = null) }
    }

    fun updateCreateEventField(
        title: String? = null,
        category: String? = null,
        dateTime: String? = null,
        venue: String? = null,
        city: String? = null,
        totalCapacity: String? = null,
        price: String? = null,
        imageUrl: String? = null,
        vibe: String? = null,
        description: String? = null,
        matchScore: Int? = null
    ) {
        _createEventState.update { current ->
            current.copy(
                title = title ?: current.title,
                category = category ?: current.category,
                dateTime = dateTime ?: current.dateTime,
                venue = venue ?: current.venue,
                city = city ?: current.city,
                totalCapacity = totalCapacity ?: current.totalCapacity,
                price = price ?: current.price,
                imageUrl = imageUrl ?: current.imageUrl,
                vibe = vibe ?: current.vibe,
                description = description ?: current.description,
                matchScore = matchScore ?: current.matchScore,
                formError = null
            )
        }
    }

    fun publishEvent() {
        val state = _createEventState.value
        if (state.title.isBlank()) {
            _createEventState.update { it.copy(formError = "Please enter an event title") }
            return
        }
        val capacity = state.totalCapacity.toIntOrNull()
        if (capacity == null || capacity <= 0) {
            _createEventState.update { it.copy(formError = "Total capacity must be greater than 0") }
            return
        }
        val price = state.price.toIntOrNull()
        if (price == null || price < 0) {
            _createEventState.update { it.copy(formError = "Price must be 0 or higher") }
            return
        }

        viewModelScope.launch {
            _createEventState.update { it.copy(isSubmitting = true) }
            val newEvent = EventEntity(
                title = state.title.trim(),
                category = state.category,
                dateTime = state.dateTime.trim(),
                venue = state.venue.trim(),
                city = state.city.trim(),
                totalCapacity = capacity,
                soldCount = 0,
                price = price,
                imageUrl = state.imageUrl.trim().ifEmpty { "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800" },
                vibe = state.vibe,
                matchScore = (85..99).random(),
                description = state.description.trim()
            )
            repository.createEvent(newEvent)
            _createEventState.update {
                CreateEventState(
                    city = _selectedCity.value,
                    isFormOpen = false,
                    isSubmitting = false
                )
            }
        }
    }

    fun deleteEvent(eventId: Long) {
        viewModelScope.launch {
            repository.deleteEvent(eventId)
        }
    }

    // --- Interactive Booking & UPI Flow ---
    fun startBooking(event: EventEntity) {
        if (event.isSoldOut) return
        _bookingState.value = BookingFlowState(
            event = event,
            step = BookingStep.SELECT_SEATS,
            quantity = 1,
            tier = "Standard Pass",
            upiId = "user@okaxis",
            errorMessage = null,
            completedBooking = null
        )
    }

    fun updateBookingQuantity(qty: Int) {
        val currentEvent = _bookingState.value.event ?: return
        val clamped = qty.coerceIn(1, currentEvent.remainingCapacity.coerceAtMost(10))
        _bookingState.update { it.copy(quantity = clamped) }
    }

    fun updateBookingTier(tier: String) {
        _bookingState.update { it.copy(tier = tier) }
    }

    fun updateUpiId(upi: String) {
        _bookingState.update { it.copy(upiId = upi, errorMessage = null) }
    }

    fun proceedToPayment() {
        _bookingState.update { it.copy(step = BookingStep.UPI_PAYMENT, errorMessage = null) }
    }

    fun backToSeatSelection() {
        _bookingState.update { it.copy(step = BookingStep.SELECT_SEATS, errorMessage = null) }
    }

    fun dismissBooking() {
        _bookingState.value = BookingFlowState()
    }

    fun processUpiPayment() {
        val current = _bookingState.value
        val event = current.event ?: return

        if (current.upiId.isBlank() || !current.upiId.contains("@")) {
            _bookingState.update { it.copy(errorMessage = "Please enter a valid UPI ID (e.g. name@okaxis)") }
            return
        }

        viewModelScope.launch {
            _bookingState.update { it.copy(step = BookingStep.PROCESSING, isVerifyingUpi = true, errorMessage = null) }
            // Realistic payment authorization simulation
            delay(1400)

            val result = repository.bookTickets(
                event = event,
                quantity = current.quantity,
                upiId = current.upiId,
                tier = current.tier
            )

            result.fold(
                onSuccess = { booking ->
                    _bookingState.update {
                        it.copy(
                            step = BookingStep.SUCCESS_TICKET,
                            isVerifyingUpi = false,
                            completedBooking = booking
                        )
                    }
                },
                onFailure = { err ->
                    _bookingState.update {
                        it.copy(
                            step = BookingStep.UPI_PAYMENT,
                            isVerifyingUpi = false,
                            errorMessage = err.message ?: "Payment Failed. Capacity might have changed."
                        )
                    }
                }
            )
        }
    }

    fun openPassDetail(booking: BookingEntity?) {
        _selectedPassDetail.value = booking
    }
}

data class OrganizerAnalytics(
    val totalTicketsSold: Int = 0,
    val remainingCapacity: Int = 0,
    val totalRevenue: Int = 0,
    val activeEventsCount: Int = 0
)

class EventHubViewModelFactory(
    private val repository: EventRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EventHubViewModel::class.java)) {
            return EventHubViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
