package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Listing
import com.example.data.model.formatNaira
import com.example.data.model.initialsFor
import com.example.ui.components.HomadeAvatar
import com.example.ui.components.HomadePhoto
import com.example.ui.components.PowerOutletRating
import com.example.ui.components.RatingBadge
import com.example.ui.components.VerifiedUniversityBadge
import com.example.ui.components.VibeTagPill
import com.example.ui.theme.CampusMint
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CampusMintSoft
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.ScholarGoldDeep
import com.example.ui.theme.ScholarGoldSoft
import com.example.ui.theme.ScholarGoldWarm
import com.example.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    listing: Listing,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onConfirmBooking: (checkInMillis: Long, checkOutMillis: Long, nights: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dayMs = TimeUnit.DAYS.toMillis(1)
    var checkInMillis by remember { mutableLongStateOf(System.currentTimeMillis() + 2 * dayMs) }
    var nights by remember { mutableIntStateOf(2) }
    val checkOutMillis = checkInMillis + nights * dayMs
    val totalAmount = nights * listing.pricePerNight
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("EEE, MMM d", Locale.US) }
    val photos = remember(listing.photoRefs) {
        listing.photoRefs.ifEmpty { listOf("res:lagoon") }
    }
    val pagerState = rememberPagerState(pageCount = { photos.size })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(bottom = 132.dp),
        ) {
            // Swipeable photo gallery
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        HomadePhoto(
                            photoRef = photos[page],
                            contentDescription = "${listing.title} photo ${page + 1}",
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    // Top & bottom scrims
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0x990D0D0D),
                                        0.28f to Color.Transparent,
                                        0.68f to Color.Transparent,
                                        1.0f to MidnightBackground,
                                    )
                                )
                            )
                    )

                    // Top controls safely padded below status bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xB30D0D0D)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = Color.White,
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleWishlist,
                            modifier = Modifier.testTag("detail_wishlist_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xB30D0D0D)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (listing.isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_wishlist_toggle),
                                    tint = if (listing.isWishlisted) ScholarGold else Color.White,
                                )
                            }
                        }
                    }

                    // Page indicator pills
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(photos.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (active) 22.dp else 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) ScholarGold else Color(0x88FFFFFF))
                            )
                        }
                    }
                }
            }

            // Title, campus, rating, vibe pills
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = CampusMintLight,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${listing.university} · ${listing.city}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CampusMintLight,
                            )
                        }
                        RatingBadge(rating = listing.rating)
                    }

                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = PrimaryText,
                    )

                    Text(
                        text = "Near ${listing.nearestGate} · ${listing.reviewCount} alumni & student reviews",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listing.vibeTags.forEach { tag ->
                            VibeTagPill(tag = tag, highlighted = true)
                        }
                    }
                }
            }

            // Host profile card with alum micro-copy
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, CharcoalBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            HomadeAvatar(
                                initials = initialsFor(listing.hostName),
                                size = 54.dp,
                                accentColor = ScholarGold,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = listing.hostName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PrimaryText,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = ScholarGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "${listing.hostRoleLabel} · ${listing.hostCohort}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                    )
                                }
                                Text(
                                    text = "Faculty of ${listing.hostFaculty}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CampusMintLight,
                                )
                            }
                        }

                        if (listing.hostVerified) {
                            VerifiedUniversityBadge(label = "Verified ${listing.shortCampus} Identity")
                        }

                        // Highlighted nostalgic alum micro-copy quote
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ScholarGoldSoft,
                            border = BorderStroke(1.dp, ScholarGold.copy(alpha = 0.25f)),
                        ) {
                            Text(
                                text = "“${listing.hostMicroCopy}”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText,
                                modifier = Modifier.padding(14.dp),
                            )
                        }

                        Text(
                            text = listing.hostBio,
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                }
            }

            // Metrics Grid (2x2)
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Study & Comfort Metrics",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PrimaryText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            color = ElevatedCharcoal,
                            border = BorderStroke(1.dp, CharcoalBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = ScholarGold,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Power Outlets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText,
                                )
                                PowerOutletRating(
                                    rating = listing.powerOutletRating,
                                    iconSize = 15.dp,
                                    showLabel = true,
                                )
                            }
                        }

                        MetricCard(
                            icon = Icons.Rounded.Wifi,
                            iconTint = CampusMintLight,
                            label = "Wi-Fi",
                            value = if (listing.hasWifi) listing.wifiSpeedLabel else "Bring hotspot",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MetricCard(
                            icon = Icons.Rounded.DirectionsWalk,
                            iconTint = CampusMintLight,
                            label = "To Campus Gate",
                            value = listing.distanceToGate,
                            modifier = Modifier.weight(1f),
                        )
                        MetricCard(
                            icon = Icons.Rounded.SelfImprovement,
                            iconTint = ScholarGold,
                            label = "Vibe Check",
                            value = listing.vibeCheck,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Date Picker & Live Nightly Calculation
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, CharcoalBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "Plan Your Return Home",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PrimaryText,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showDatePicker = true }
                                    .testTag("pick_checkin_button"),
                                shape = RoundedCornerShape(16.dp),
                                color = ElevatedSurface,
                                border = BorderStroke(1.dp, CharcoalBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = CampusMintLight,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "CHECK-IN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SecondaryText,
                                        )
                                    }
                                    Text(
                                        text = dateFormatter.format(Date(checkInMillis)),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText,
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = ElevatedSurface,
                                border = BorderStroke(1.dp, CharcoalBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = "CHECK-OUT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SecondaryText,
                                    )
                                    Text(
                                        text = dateFormatter.format(Date(checkOutMillis)),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText,
                                    )
                                }
                            }
                        }

                        // Nights stepper with 48dp touch targets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Length of stay",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                IconButton(
                                    onClick = { if (nights > 1) nights -= 1 },
                                    enabled = nights > 1,
                                    modifier = Modifier.testTag("decrement_nights_button"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(ElevatedSurface),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease nights",
                                            tint = if (nights > 1) PrimaryText else SecondaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "$nights ${if (nights == 1) "night" else "nights"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ScholarGold,
                                )
                                IconButton(
                                    onClick = { if (nights < 14) nights += 1 },
                                    modifier = Modifier.testTag("increment_nights_button"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(ElevatedSurface),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase nights",
                                            tint = PrimaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${formatNaira(listing.pricePerNight)} × $nights nights",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText,
                            )
                            Text(
                                text = formatNaira(totalAmount),
                                style = MaterialTheme.typography.titleLarge,
                                color = PrimaryText,
                            )
                        }
                        Text(
                            text = "Zero hidden student platform fees — 100% goes to your host's homage.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CampusMintLight,
                        )
                    }
                }
            }
        }

        // Sticky Bottom Booking Bar with Scholar Gold gradient CTA
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = ElevatedCharcoal,
            border = BorderStroke(1.dp, CharcoalBorder),
            shadowElevation = 16.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = formatNaira(totalAmount),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ScholarGold,
                    )
                    Text(
                        text = "$nights ${if (nights == 1) "night" else "nights"} · ${dateFormatter.format(Date(checkInMillis))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Scholar Gold gradient pill CTA
                Box(
                    modifier = Modifier
                        .height(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(ScholarGold, ScholarGoldWarm, ScholarGoldDeep)
                            )
                        )
                        .clickable {
                            onConfirmBooking(checkInMillis, checkOutMillis, nights)
                        }
                        .padding(horizontal = 26.dp)
                        .testTag("return_home_cta"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.return_home_cta),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MidnightBackground,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = checkInMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { picked ->
                            checkInMillis = picked
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = ScholarGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = SecondaryText)
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, CharcoalBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = PrimaryText,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
