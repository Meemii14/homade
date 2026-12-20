package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Booking
import com.example.data.model.ChatMessage
import com.example.data.model.Listing
import com.example.data.model.MessageThread

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val university: String,
    val shortCampus: String,
    val city: String,
    val nearestGate: String,
    val distanceToGate: String,
    val pricePerNight: Int,
    val rating: Double,
    val reviewCount: Int,
    val hostName: String,
    val hostRoleLabel: String,
    val hostFaculty: String,
    val hostCohort: String,
    val hostBio: String,
    val hostMicroCopy: String,
    val hostVerified: Boolean,
    val vibeTagsCsv: String,
    val powerOutletRating: Int,
    val hasWifi: Boolean,
    val wifiSpeedLabel: String,
    val vibeCheck: String,
    val hasBackupInverter: Boolean,
    val photoRefsCsv: String,
    val isFeatured: Boolean,
    val isWishlisted: Boolean,
    val isUserCreated: Boolean,
    val createdAt: Long,
) {
    fun toModel(): Listing = Listing(
        id = id,
        title = title,
        university = university,
        shortCampus = shortCampus,
        city = city,
        nearestGate = nearestGate,
        distanceToGate = distanceToGate,
        pricePerNight = pricePerNight,
        rating = rating,
        reviewCount = reviewCount,
        hostName = hostName,
        hostRoleLabel = hostRoleLabel,
        hostFaculty = hostFaculty,
        hostCohort = hostCohort,
        hostBio = hostBio,
        hostMicroCopy = hostMicroCopy,
        hostVerified = hostVerified,
        vibeTags = vibeTagsCsv.split("|").filter { it.isNotBlank() },
        powerOutletRating = powerOutletRating.coerceIn(1, 5),
        hasWifi = hasWifi,
        wifiSpeedLabel = wifiSpeedLabel,
        vibeCheck = vibeCheck,
        hasBackupInverter = hasBackupInverter,
        photoRefs = photoRefsCsv.split("|").filter { it.isNotBlank() },
        isFeatured = isFeatured,
        isWishlisted = isWishlisted,
        isUserCreated = isUserCreated,
        createdAt = createdAt,
    )
}

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val listingId: String,
    val listingTitle: String,
    val campusLabel: String,
    val hostName: String,
    val hostFaculty: String,
    val photoRef: String,
    val checkInMillis: Long,
    val checkOutMillis: Long,
    val nights: Int,
    val pricePerNight: Int,
    val totalAmount: Int,
    val status: String,
    val isPast: Boolean,
    val threadId: String,
    val createdAt: Long,
) {
    fun toModel(): Booking = Booking(
        id = id,
        listingId = listingId,
        listingTitle = listingTitle,
        campusLabel = campusLabel,
        hostName = hostName,
        hostFaculty = hostFaculty,
        photoRef = photoRef,
        checkInMillis = checkInMillis,
        checkOutMillis = checkOutMillis,
        nights = nights,
        pricePerNight = pricePerNight,
        totalAmount = totalAmount,
        status = status,
        isPast = isPast,
        threadId = threadId,
        createdAt = createdAt,
    )
}

@Entity(tableName = "message_threads")
data class MessageThreadEntity(
    @PrimaryKey val id: String,
    val listingId: String,
    val listingTitle: String,
    val hostName: String,
    val hostBadge: String,
    val campusLabel: String,
    val photoRef: String,
    val lastMessage: String,
    val lastTimestamp: Long,
    val unreadCount: Int,
) {
    fun toModel(): MessageThread = MessageThread(
        id = id,
        listingId = listingId,
        listingTitle = listingTitle,
        hostName = hostName,
        hostBadge = hostBadge,
        campusLabel = campusLabel,
        photoRef = photoRef,
        lastMessage = lastMessage,
        lastTimestamp = lastTimestamp,
        unreadCount = unreadCount,
    )
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: String,
    val senderIsMe: Boolean,
    val senderName: String,
    val text: String,
    val timestamp: Long,
) {
    fun toModel(): ChatMessage = ChatMessage(
        id = id,
        threadId = threadId,
        senderIsMe = senderIsMe,
        senderName = senderName,
        text = text,
        timestamp = timestamp,
    )
}
