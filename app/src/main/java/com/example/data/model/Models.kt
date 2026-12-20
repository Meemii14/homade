package com.example.data.model

import com.example.R
import java.text.NumberFormat
import java.util.Locale

data class Listing(
    val id: String,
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
    val hostRoleLabel: String, // e.g., "Alum Host" or "Student Host"
    val hostFaculty: String,
    val hostCohort: String, // e.g., "Mech Eng, '14" or "300L Eng"
    val hostBio: String,
    val hostMicroCopy: String,
    val hostVerified: Boolean,
    val vibeTags: List<String>,
    val powerOutletRating: Int, // 1..5
    val hasWifi: Boolean,
    val wifiSpeedLabel: String,
    val vibeCheck: String,
    val hasBackupInverter: Boolean,
    val photoRefs: List<String>, // "res:<key>" or content:// URI
    val isFeatured: Boolean,
    val isWishlisted: Boolean,
    val isUserCreated: Boolean,
    val createdAt: Long,
)

data class Booking(
    val id: String,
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
    val status: String, // "Confirmed", "Completed", "Pending"
    val isPast: Boolean,
    val threadId: String,
    val createdAt: Long,
)

data class MessageThread(
    val id: String,
    val listingId: String,
    val listingTitle: String,
    val hostName: String,
    val hostBadge: String,
    val campusLabel: String,
    val photoRef: String,
    val lastMessage: String,
    val lastTimestamp: Long,
    val unreadCount: Int,
)

data class ChatMessage(
    val id: Long,
    val threadId: String,
    val senderIsMe: Boolean,
    val senderName: String,
    val text: String,
    val timestamp: Long,
)

data class UserProfile(
    val fullName: String = "Tobi Adeyemi",
    val email: String = "tobi.adeyemi@alumni.unilag.edu.ng",
    val university: String = "University of Lagos (UNILAG)",
    val faculty: String = "Mechanical Engineering",
    val cohort: String = "Class of '19",
    val matricOrAlumniId: String = "140404028",
    val isVerified: Boolean = true,
    val verificationMethod: String = ".edu.ng Alumni Email",
    val isHostMode: Boolean = false,
    val paymentLabel: String = "Paystack · Mastercard •••• 4821",
)

object FacultyFilters {
    val ALL = listOf(
        "All Faculties",
        "Mechanical Engineering",
        "Computer Science",
        "Food Science",
        "Law",
        "Medicine",
        "Architecture",
        "Economics",
    )
}

object VibeTagOptions {
    val ALL = listOf(
        "#LagoonView",
        "#QuietStudy",
        "#WalkingDistance",
        "#24HrInverter",
        "#FastWifi",
        "#CoffeeReady",
        "#SocialLounge",
        "#ExamFriendly",
    )
}

object PhotoCatalog {
    const val LAGOON = "res:lagoon"
    const val IBADAN = "res:ibadan"
    const val IFE = "res:ife"
    const val MODERN = "res:modern"
    const val BUNK = "res:bunk"

    val ALL_KEYS = listOf(LAGOON, IBADAN, IFE, MODERN, BUNK)

    fun toDrawableRes(key: String): Int = when (key) {
        LAGOON -> R.drawable.img_room_lagoon_1797765821053
        IBADAN -> R.drawable.img_room_ibadan_1797765822059
        IFE -> R.drawable.img_room_ife_1797765822321
        MODERN -> R.drawable.img_room_modern_1797765821275
        BUNK -> R.drawable.img_room_bunk_1797765823214
        else -> R.drawable.img_room_lagoon_1797765821053
    }

    fun isBundledRes(ref: String): Boolean = ref.startsWith("res:")

    fun labelFor(key: String): String = when (key) {
        LAGOON -> "Lagoon Studio"
        IBADAN -> "Warm Loft"
        IFE -> "Wood Sanctuary"
        MODERN -> "Minimal Suite"
        BUNK -> "Study Bunk"
        else -> "Campus Room"
    }
}

fun formatNaira(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "₦${formatter.format(amount)}"
}

fun initialsFor(name: String): String {
    return name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "H" }
}
