package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.formatNaira
import com.example.ui.components.HomadePhoto
import com.example.ui.state.HomadeUiState
import com.example.ui.theme.CampusMint
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CampusMintSoft
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.ScholarGoldSoft
import com.example.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyHomesScreen(
    uiState: HomadeUiState,
    onOpenThread: (String) -> Unit,
    onOpenListing: (String) -> Unit,
    bottomContentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val filtered = remember(uiState.bookings, selectedTab) {
        if (selectedTab == 0) uiState.bookings.filter { !it.isPast }
        else uiState.bookings.filter { it.isPast }
    }
    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.US) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = bottomContentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "My Homes",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PrimaryText,
                    )
                    Text(
                        text = "Every return to campus, saved in one place",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                    )
                }
            }

            // Segmented tabs: Upcoming / Past Stays
            item {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    ) {
                        listOf("Upcoming", "Past Stays").forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedTab = idx }
                                    .testTag("my_homes_tab_$idx"),
                                shape = RoundedCornerShape(50),
                                color = if (active) CampusMint else ElevatedCharcoal,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) androidx.compose.ui.graphics.Color.White else SecondaryText,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = ElevatedCharcoal,
                        border = BorderStroke(1.dp, CharcoalBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = CampusMintLight,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = if (selectedTab == 0) "No upcoming trips yet" else "No past stays recorded",
                                style = MaterialTheme.typography.titleLarge,
                                color = PrimaryText,
                            )
                            Text(
                                text = "Explore verified alumni & student rooms across Nigeria.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText,
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { booking ->
                    BookingCard(
                        booking = booking,
                        dateRange = "${dateFmt.format(Date(booking.checkInMillis))} – ${dateFmt.format(Date(booking.checkOutMillis))}",
                        onMessageHost = { onOpenThread(booking.threadId) },
                        onOpenListing = { onOpenListing(booking.listingId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    dateRange: String,
    onMessageHost: () -> Unit,
    onOpenListing: () -> Unit,
) {
    val statusColor = when (booking.status) {
        "Confirmed" -> ScholarGold
        "Completed" -> CampusMintLight
        else -> SecondaryText
    }
    val statusBg = when (booking.status) {
        "Confirmed" -> ScholarGoldSoft
        "Completed" -> CampusMintSoft
        else -> ElevatedSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenListing)
            .testTag("booking_card_${booking.id}"),
        shape = RoundedCornerShape(24.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, CharcoalBorder),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomadePhoto(
                    photoRef = booking.photoRef,
                    contentDescription = booking.listingTitle,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = statusBg,
                        ) {
                            Text(
                                text = booking.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Text(
                            text = formatNaira(booking.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ScholarGold,
                        )
                    }
                    Text(
                        text = booking.listingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = ScholarGold,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${booking.hostName} (${booking.hostFaculty})",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = CampusMintLight,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "$dateRange · ${booking.nights} ${if (booking.nights == 1) "night" else "nights"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CampusMintLight,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElevatedSurface)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = booking.campusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText,
                )
                TextButton(
                    onClick = onMessageHost,
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        tint = CampusMintLight,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Message Host",
                        style = MaterialTheme.typography.labelMedium,
                        color = CampusMintLight,
                    )
                }
            }
        }
    }
}
