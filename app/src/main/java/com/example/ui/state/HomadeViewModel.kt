package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.HomadeDatabase
import com.example.data.local.UserPreferencesStore
import com.example.data.model.Booking
import com.example.data.model.ChatMessage
import com.example.data.model.Listing
import com.example.data.model.MessageThread
import com.example.data.model.UserProfile
import com.example.data.repository.HomadeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomadeUiState(
    val isLoading: Boolean = true,
    val listings: List<Listing> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val threads: List<MessageThread> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val searchQuery: String = "",
    val selectedFaculty: String = "All Faculties",
    val selectedCampusChip: String = "All",
    val activeThreadId: String? = null,
    val toastMessage: String? = null,
) {
    val filteredListings: List<Listing>
        get() = listings.filter { listing ->
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                listing.university.contains(q, ignoreCase = true) ||
                listing.shortCampus.contains(q, ignoreCase = true) ||
                listing.city.contains(q, ignoreCase = true) ||
                listing.title.contains(q, ignoreCase = true) ||
                listing.hostFaculty.contains(q, ignoreCase = true) ||
                listing.nearestGate.contains(q, ignoreCase = true)
            val matchesFaculty = selectedFaculty == "All Faculties" ||
                listing.hostFaculty.equals(selectedFaculty, ignoreCase = true)
            val matchesCampus = selectedCampusChip == "All" ||
                listing.shortCampus.contains(selectedCampusChip, ignoreCase = true)
            matchesQuery && matchesFaculty && matchesCampus
        }

    val featuredListings: List<Listing>
        get() = filteredListings.filter { it.isFeatured }.ifEmpty { filteredListings.take(4) }

    val wishlistedListings: List<Listing>
        get() = listings.filter { it.isWishlisted }

    val unreadMessageCount: Int
        get() = threads.sumOf { it.unreadCount }

    val hostListings: List<Listing>
        get() = listings.filter { it.isUserCreated || it.id == "unilag-lagoon-bunk" }

    val hostTotalEarnings: Int
        get() = bookings.sumOf { it.totalAmount } + (listings.count { it.isUserCreated } * 15000)

    val hostUpcomingGuests: Int
        get() = bookings.count { !it.isPast } + 2
}

private data class FilterState(
    val searchQuery: String = "",
    val selectedFaculty: String = "All Faculties",
    val selectedCampusChip: String = "All",
    val activeThreadId: String? = null,
    val toastMessage: String? = null,
)

class HomadeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HomadeRepository
    private val filters = MutableStateFlow(FilterState())
    private val seeded = MutableStateFlow(false)

    init {
        val db = HomadeDatabase.getInstance(application)
        repository = HomadeRepository(
            dao = db.homadeDao(),
            prefs = UserPreferencesStore(application),
        )
        viewModelScope.launch {
            repository.ensureSeeded()
            seeded.value = true
        }
    }

    val uiState: StateFlow<HomadeUiState> = combine(
        repository.listings,
        repository.bookings,
        repository.threads,
        repository.messages,
        combine(repository.userProfile, filters, seeded) { profile, filter, isSeeded ->
            Triple(profile, filter, isSeeded)
        }
    ) { listings, bookings, threads, messages, (profile, filter, isSeeded) ->
        HomadeUiState(
            isLoading = !isSeeded && listings.isEmpty(),
            listings = listings,
            bookings = bookings,
            threads = threads,
            messages = messages,
            userProfile = profile,
            searchQuery = filter.searchQuery,
            selectedFaculty = filter.selectedFaculty,
            selectedCampusChip = filter.selectedCampusChip,
            activeThreadId = filter.activeThreadId,
            toastMessage = filter.toastMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomadeUiState(),
    )

    fun updateSearchQuery(query: String) {
        filters.value = filters.value.copy(searchQuery = query)
    }

    fun selectFaculty(faculty: String) {
        filters.value = filters.value.copy(selectedFaculty = faculty)
    }

    fun selectCampusChip(campus: String) {
        filters.value = filters.value.copy(selectedCampusChip = campus)
    }

    fun clearFilters() {
        filters.value = filters.value.copy(
            searchQuery = "",
            selectedFaculty = "All Faculties",
            selectedCampusChip = "All",
        )
    }

    fun toggleWishlist(listing: Listing) {
        viewModelScope.launch {
            repository.toggleWishlist(listing.id, listing.isWishlisted)
            val msg = if (listing.isWishlisted) {
                "Removed from Wishlist"
            } else {
                "Saved to Wishlist"
            }
            filters.value = filters.value.copy(toastMessage = msg)
        }
    }

    fun setHostMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHostMode(enabled)
        }
    }

    fun openThread(threadId: String?) {
        filters.value = filters.value.copy(activeThreadId = threadId)
        if (threadId != null) {
            viewModelScope.launch {
                repository.markThreadRead(threadId)
            }
        }
    }

    fun sendMessage(threadId: String, text: String) {
        val name = uiState.value.userProfile.fullName
        viewModelScope.launch {
            repository.sendMessage(threadId, name, text)
        }
    }

    fun confirmBooking(
        listing: Listing,
        checkInMillis: Long,
        checkOutMillis: Long,
        nights: Int,
        onBooked: (threadId: String) -> Unit,
    ) {
        val guestName = uiState.value.userProfile.fullName
        viewModelScope.launch {
            val threadId = repository.createBookingAndOpenThread(
                listing = listing,
                guestName = guestName,
                checkInMillis = checkInMillis,
                checkOutMillis = checkOutMillis,
                nights = nights,
            )
            filters.value = filters.value.copy(
                activeThreadId = threadId,
                toastMessage = "Home reserved! Say hi to ${listing.hostName.substringBefore(' ')}",
            )
            onBooked(threadId)
        }
    }

    fun publishListing(
        title: String,
        university: String,
        city: String,
        nearestGate: String,
        pricePerNight: Int,
        faculty: String,
        cohort: String,
        powerOutletRating: Int,
        hasWifi: Boolean,
        vibeTags: List<String>,
        photoRef: String,
        bioNote: String,
        onPublished: () -> Unit,
    ) {
        val hostName = uiState.value.userProfile.fullName
        viewModelScope.launch {
            repository.createHostListing(
                title = title,
                university = university,
                city = city,
                nearestGate = nearestGate,
                pricePerNight = pricePerNight,
                hostName = hostName,
                faculty = faculty,
                cohort = cohort,
                powerOutletRating = powerOutletRating,
                hasWifi = hasWifi,
                vibeTags = vibeTags,
                photoRef = photoRef,
                bioNote = bioNote,
            )
            filters.value = filters.value.copy(
                toastMessage = "Listing live! Fellow alumni can now stay with you.",
            )
            onPublished()
        }
    }

    fun submitVerification(
        email: String,
        university: String,
        faculty: String,
        cohort: String,
        matricId: String,
        method: String,
    ) {
        viewModelScope.launch {
            repository.updateVerification(
                email = email.trim(),
                university = university.trim(),
                faculty = faculty.trim(),
                cohort = cohort.trim(),
                matricId = matricId.trim(),
                method = method,
            )
            filters.value = filters.value.copy(
                toastMessage = "University identity verified!",
            )
        }
    }

    fun updatePaymentMethod(label: String) {
        viewModelScope.launch {
            repository.updatePaymentLabel(label)
            filters.value = filters.value.copy(
                toastMessage = "Saved payment method updated",
            )
        }
    }

    fun consumeToast() {
        filters.value = filters.value.copy(toastMessage = null)
    }

    fun findListingById(id: String): Listing? = uiState.value.listings.find { it.id == id }
}
