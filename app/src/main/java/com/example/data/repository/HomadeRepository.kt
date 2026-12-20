package com.example.data.repository

import com.example.data.local.BookingEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.HomadeDao
import com.example.data.local.ListingEntity
import com.example.data.local.MessageThreadEntity
import com.example.data.local.SeedData
import com.example.data.local.UserPreferencesStore
import com.example.data.model.Booking
import com.example.data.model.ChatMessage
import com.example.data.model.Listing
import com.example.data.model.MessageThread
import com.example.data.model.UserProfile
import com.example.data.model.formatNaira
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class HomadeRepository(
    private val dao: HomadeDao,
    private val prefs: UserPreferencesStore,
) {
    val listings: Flow<List<Listing>> = dao.observeListings().map { rows -> rows.map { it.toModel() } }
    val bookings: Flow<List<Booking>> = dao.observeBookings().map { rows -> rows.map { it.toModel() } }
    val threads: Flow<List<MessageThread>> = dao.observeThreads().map { rows -> rows.map { it.toModel() } }
    val messages: Flow<List<ChatMessage>> = dao.observeAllMessages().map { rows -> rows.map { it.toModel() } }
    val userProfile: Flow<UserProfile> = prefs.userProfile

    suspend fun ensureSeeded() {
        if (dao.countListings() == 0) {
            dao.insertListings(SeedData.listings)
            dao.insertBookings(SeedData.bookings)
            dao.insertThreads(SeedData.threads)
            dao.insertMessages(SeedData.messages)
        }
    }

    suspend fun toggleWishlist(listingId: String, currentlyWishlisted: Boolean) {
        dao.setWishlisted(listingId, !currentlyWishlisted)
    }

    suspend fun setHostMode(enabled: Boolean) {
        prefs.setHostMode(enabled)
    }

    suspend fun updateVerification(
        email: String,
        university: String,
        faculty: String,
        cohort: String,
        matricId: String,
        method: String,
    ) {
        prefs.updateVerification(email, university, faculty, cohort, matricId, method)
    }

    suspend fun updatePaymentLabel(label: String) {
        prefs.updatePaymentLabel(label)
    }

    suspend fun markThreadRead(threadId: String) {
        dao.markThreadRead(threadId)
    }

    suspend fun sendMessage(
        threadId: String,
        senderName: String,
        text: String,
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val ts = System.currentTimeMillis()
        dao.insertMessage(
            ChatMessageEntity(
                threadId = threadId,
                senderIsMe = true,
                senderName = senderName,
                text = clean,
                timestamp = ts,
            )
        )
        dao.updateThreadPreview(threadId, clean, ts, unread = 0)
    }

    suspend fun createBookingAndOpenThread(
        listing: Listing,
        guestName: String,
        checkInMillis: Long,
        checkOutMillis: Long,
        nights: Int,
    ): String {
        val now = System.currentTimeMillis()
        val safeNights = nights.coerceAtLeast(1)
        val total = safeNights * listing.pricePerNight
        val existingThread = dao.getThreadByListingId(listing.id)
        val threadId = existingThread?.id ?: "thread-${listing.id}"

        val bookingMsg = "Booked ${listing.title} for $safeNights ${if (safeNights == 1) "night" else "nights"} (${formatNaira(total)}). Looking forward to returning home!"
        if (existingThread == null) {
            dao.insertThread(
                MessageThreadEntity(
                    id = threadId,
                    listingId = listing.id,
                    listingTitle = listing.title,
                    hostName = listing.hostName,
                    hostBadge = listing.hostCohort,
                    campusLabel = listing.shortCampus,
                    photoRef = listing.photoRefs.firstOrNull().orEmpty(),
                    lastMessage = bookingMsg,
                    lastTimestamp = now,
                    unreadCount = 0,
                )
            )
        } else {
            dao.updateThreadPreview(threadId, bookingMsg, now, unread = 0)
        }

        dao.insertMessage(
            ChatMessageEntity(
                threadId = threadId,
                senderIsMe = true,
                senderName = guestName,
                text = bookingMsg,
                timestamp = now,
            )
        )
        dao.insertMessage(
            ChatMessageEntity(
                threadId = threadId,
                senderIsMe = false,
                senderName = listing.hostName,
                text = "Welcome back to ${listing.shortCampus}! Your spot near ${listing.nearestGate} is reserved. Ping me when you're on the way.",
                timestamp = now + 1000L,
            )
        )
        dao.updateThreadPreview(
            threadId = threadId,
            message = "Welcome back to ${listing.shortCampus}! Your spot near ${listing.nearestGate} is reserved.",
            timestamp = now + 1000L,
            unread = 0,
        )

        dao.insertBooking(
            BookingEntity(
                id = "bk-${UUID.randomUUID().toString().take(8)}",
                listingId = listing.id,
                listingTitle = listing.title,
                campusLabel = "${listing.shortCampus} · ${listing.city}",
                hostName = listing.hostName,
                hostFaculty = listing.hostCohort,
                photoRef = listing.photoRefs.firstOrNull().orEmpty(),
                checkInMillis = checkInMillis,
                checkOutMillis = checkOutMillis,
                nights = safeNights,
                pricePerNight = listing.pricePerNight,
                totalAmount = total,
                status = "Confirmed",
                isPast = false,
                threadId = threadId,
                createdAt = now,
            )
        )

        return threadId
    }

    suspend fun createHostListing(
        title: String,
        university: String,
        city: String,
        nearestGate: String,
        pricePerNight: Int,
        hostName: String,
        faculty: String,
        cohort: String,
        powerOutletRating: Int,
        hasWifi: Boolean,
        vibeTags: List<String>,
        photoRef: String,
        bioNote: String,
    ) {
        val shortCampus = when {
            university.contains("UNILAG", true) || university.contains("Lagos", true) -> "UNILAG"
            university.contains("Ibadan", true) || university.contains("UI", true) -> "UI Ibadan"
            university.contains("OAU", true) || university.contains("Awolowo", true) -> "OAU Ife"
            university.contains("LAUTECH", true) -> "LAUTECH"
            university.contains("Covenant", true) -> "Covenant"
            university.contains("ABU", true) || university.contains("Zaria", true) -> "ABU Zaria"
            else -> university.take(12).trim()
        }
        val firstName = hostName.substringBefore(" ").ifBlank { hostName }
        val listingId = "host-${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val tags = vibeTags.ifEmpty { listOf("#QuietStudy", "#WalkingDistance") }

        dao.insertListing(
            ListingEntity(
                id = listingId,
                title = title.trim(),
                university = university.trim(),
                shortCampus = shortCampus,
                city = city.trim().ifBlank { "Lagos" },
                nearestGate = nearestGate.trim(),
                distanceToGate = "5 min walk",
                pricePerNight = pricePerNight.coerceAtLeast(3000),
                rating = 5.0,
                reviewCount = 1,
                hostName = hostName.trim(),
                hostRoleLabel = "Alum Host",
                hostFaculty = faculty.trim(),
                hostCohort = cohort.trim(),
                hostBio = bioNote.trim().ifBlank {
                    "Proud $shortCampus alum happy to pay it forward with a calm, well-lit room and dependable power."
                },
                hostMicroCopy = "You're staying with $firstName ($cohort). They're hosting fellow $shortCampus alumni and students — don't forget to share your favorite campus memory!",
                hostVerified = true,
                vibeTagsCsv = tags.joinToString("|"),
                powerOutletRating = powerOutletRating.coerceIn(1, 5),
                hasWifi = hasWifi,
                wifiSpeedLabel = if (hasWifi) "Fiber · 75 Mbps" else "Mobile hotspot friendly",
                vibeCheck = "Quiet Study · Community First",
                hasBackupInverter = powerOutletRating >= 4,
                photoRefsCsv = "$photoRef|res:modern|res:bunk",
                isFeatured = true,
                isWishlisted = false,
                isUserCreated = true,
                createdAt = now,
            )
        )
    }
}
