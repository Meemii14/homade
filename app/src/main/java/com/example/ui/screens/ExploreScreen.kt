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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FacultyFilters
import com.example.data.model.Listing
import com.example.ui.components.HomadeWordmark
import com.example.ui.components.ListingCard
import com.example.ui.state.HomadeUiState
import com.example.ui.theme.CampusMint
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CampusMintSoft
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.ScholarGoldSoft
import com.example.ui.theme.SecondaryText

private val CampusQuickChips = listOf("All", "UNILAG", "UI", "OAU", "LAUTECH", "Covenant", "ABU")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    uiState: HomadeUiState,
    onSearchChange: (String) -> Unit,
    onSelectFaculty: (String) -> Unit,
    onSelectCampus: (String) -> Unit,
    onClearFilters: () -> Unit,
    onToggleWishlist: (Listing) -> Unit,
    onListingClick: (Listing) -> Unit,
    bottomContentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    var showFacultySheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Subtle atmospheric nocturnal mint/gold radial glow behind hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF13221C),
                            Color(0xFF12100A),
                            MidnightBackground,
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = bottomContentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Centered homade header logo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HomadeWordmark(logoSize = 30.dp, fontSizeSp = 25)
                }
            }

            // Hero copy
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ScholarGoldSoft,
                        border = BorderStroke(1.dp, ScholarGold.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = "NIGERIAN CAMPUS STAYS · HOME + HOMAGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ScholarGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    Text(
                        text = stringResource(R.string.hero_headline),
                        style = MaterialTheme.typography.displayLarge,
                        color = PrimaryText,
                    )

                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                    )
                }
            }

            // Rounded pill Search Bar + Faculty Filter button
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        color = ElevatedCharcoal,
                        border = BorderStroke(1.dp, CharcoalBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = CampusMintLight,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (uiState.searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.search_placeholder),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = onSearchChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = PrimaryText),
                                    cursorBrush = SolidColor(ScholarGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp)
                                        .testTag("explore_search_input"),
                                )
                            }

                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("clear_search_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = SecondaryText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            // Faculty quick filter trigger
                            IconButton(
                                onClick = { showFacultySheet = true },
                                modifier = Modifier.testTag("faculty_filter_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (uiState.selectedFaculty != "All Faculties") ScholarGold
                                            else CampusMintSoft
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = stringResource(R.string.cd_filter_faculty),
                                        tint = if (uiState.selectedFaculty != "All Faculties") MidnightBackground
                                        else CampusMintLight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Active faculty badge if filtered
                    if (uiState.selectedFaculty != "All Faculties") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ScholarGoldSoft,
                                border = BorderStroke(1.dp, ScholarGold.copy(alpha = 0.5f)),
                                modifier = Modifier.clickable { showFacultySheet = true },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Faculty: ${uiState.selectedFaculty}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ScholarGold,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Reset faculty filter",
                                        tint = ScholarGold,
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clickable { onSelectFaculty("All Faculties") },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Campus quick filter chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(CampusQuickChips) { campus ->
                        val selected = uiState.selectedCampusChip == campus
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectCampus(campus) }
                                .testTag("campus_chip_$campus"),
                            shape = RoundedCornerShape(50),
                            color = if (selected) CampusMint else ElevatedCharcoal,
                            border = BorderStroke(
                                1.dp,
                                if (selected) CampusMintLight.copy(alpha = 0.5f) else CharcoalBorder,
                            ),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Text(
                                    text = campus,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else SecondaryText,
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.filteredListings.isEmpty()) {
                item {
                    EmptySearchCard(
                        onReset = onClearFilters,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            } else {
                // Featured Homages horizontal carousel
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Featured Homages",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PrimaryText,
                                )
                                Text(
                                    text = "Handpicked stays with verified alumni hosts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText,
                                )
                            }
                            Text(
                                text = "${uiState.featuredListings.size} curated",
                                style = MaterialTheme.typography.labelMedium,
                                color = ScholarGold,
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(uiState.featuredListings, key = { "feat_${it.id}" }) { listing ->
                                ListingCard(
                                    listing = listing,
                                    onClick = { onListingClick(listing) },
                                    onToggleWishlist = { onToggleWishlist(listing) },
                                    compactCarousel = true,
                                    modifier = Modifier.width(292.dp),
                                )
                            }
                        }
                    }
                }

                // All Campus Stays vertical feed
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Explore All Campuses",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PrimaryText,
                        )
                        Text(
                            text = "${uiState.filteredListings.size} homes",
                            style = MaterialTheme.typography.labelMedium,
                            color = CampusMintLight,
                        )
                    }
                }

                items(uiState.filteredListings, key = { it.id }) { listing ->
                    ListingCard(
                        listing = listing,
                        onClick = { onListingClick(listing) },
                        onToggleWishlist = { onToggleWishlist(listing) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }

    if (showFacultySheet) {
        ModalBottomSheet(
            onDismissRequest = { showFacultySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ElevatedCharcoal,
            contentColor = PrimaryText,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Filter by Faculty / Department",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PrimaryText,
                )
                Text(
                    text = "Stay with alumni or students from your academic tribe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
                Spacer(modifier = Modifier.height(6.dp))

                FacultyFilters.ALL.forEach { faculty ->
                    val selected = uiState.selectedFaculty == faculty
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectFaculty(faculty)
                                showFacultySheet = false
                            }
                            .testTag("faculty_option_$faculty"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) CampusMintSoft else ElevatedSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) CampusMint.copy(alpha = 0.6f) else CharcoalBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = faculty,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) CampusMintLight else PrimaryText,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = CampusMintLight,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchCard(
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, CharcoalBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CampusMintSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = CampusMintLight,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = "No homages match that filter",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Try searching another university like UNILAG, UI, OAU, LAUTECH, or clear your faculty filter.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText,
                textAlign = TextAlign.Center,
            )
            TextButton(
                onClick = onReset,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("reset_filters_button"),
            ) {
                Text(
                    text = "Reset all filters",
                    style = MaterialTheme.typography.labelLarge,
                    color = ScholarGold,
                )
            }
        }
    }
}
