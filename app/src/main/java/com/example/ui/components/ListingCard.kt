package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Listing
import com.example.data.model.formatNaira
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.ScholarGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingCard(
    listing: Listing,
    onClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    modifier: Modifier = Modifier,
    compactCarousel: Boolean = false,
) {
    val heartScale by animateFloatAsState(
        targetValue = if (listing.isWishlisted) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heartScale",
    )
    val heartTint by animateColorAsState(
        targetValue = if (listing.isWishlisted) ScholarGold else Color.White,
        label = "heartTint",
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("listing_card_${listing.id}"),
        shape = RoundedCornerShape(24.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, CharcoalBorder),
    ) {
        Column {
            // Full-bleed image header with rating & heart button overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compactCarousel) 186.dp else 210.dp),
            ) {
                HomadePhoto(
                    photoRef = listing.photoRefs.firstOrNull().orEmpty(),
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize(),
                )

                // Soft bottom scrim for crisp transition into charcoal metadata footer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0x550D0D0D),
                                    0.35f to Color.Transparent,
                                    0.72f to Color(0x220D0D0D),
                                    1.0f to Color(0xD91E1E1E),
                                )
                            )
                        )
                )

                // Top-left Campus & Star rating pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xC20D0D0D),
                        border = BorderStroke(1.dp, CharcoalBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = CampusMintLight,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = listing.shortCampus,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                    RatingBadge(rating = listing.rating, compact = true)
                }

                // Top-right 48dp accessible wishlist toggle
                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .testTag("wishlist_toggle_${listing.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x990D0D0D)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (listing.isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_wishlist_toggle),
                            tint = heartTint,
                            modifier = Modifier
                                .size(20.dp)
                                .scale(heartScale),
                        )
                    }
                }
            }

            // Metadata footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (compactCarousel) {
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }

                HostLineBadge(
                    roleLabel = listing.hostRoleLabel,
                    hostFirstName = listing.hostName.substringBefore(" "),
                    cohort = listing.hostCohort,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listing.vibeTags.take(if (compactCarousel) 2 else 3).forEach { tag ->
                        VibeTagPill(tag = tag)
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Power Outlets",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        PowerOutletRating(
                            rating = listing.powerOutletRating,
                            iconSize = 15.dp,
                        )
                    }

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatNaira(listing.pricePerNight),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ScholarGold,
                        )
                        Text(
                            text = " / night",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
