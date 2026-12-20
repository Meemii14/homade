package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Listing
import com.example.data.model.PhotoCatalog
import com.example.data.model.VibeTagOptions
import com.example.data.model.formatNaira
import com.example.ui.components.HomadePhoto
import com.example.ui.components.PowerOutletRating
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
import com.example.ui.theme.ScholarGoldDeep
import com.example.ui.theme.ScholarGoldSoft
import com.example.ui.theme.ScholarGoldWarm
import com.example.ui.theme.SecondaryText

@Composable
fun HostDashboardScreen(
    uiState: HomadeUiState,
    onBack: () -> Unit,
    onToggleHostMode: (Boolean) -> Unit,
    onListingClick: (Listing) -> Unit,
    onPublishListing: (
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
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateWizard by remember { mutableStateOf(false) }

    BackHandler(enabled = showCreateWizard) {
        showCreateWizard = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (showCreateWizard) showCreateWizard = false else onBack() },
                        modifier = Modifier.testTag("host_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = PrimaryText,
                        )
                    }
                    Text(
                        text = if (showCreateWizard) "List Your Space" else "Host Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PrimaryText,
                    )
                }

                // Mode chip
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (uiState.userProfile.isHostMode) CampusMintSoft else ElevatedCharcoal,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.userProfile.isHostMode) CampusMint else CharcoalBorder,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleHostMode(!uiState.userProfile.isHostMode) }
                        .testTag("host_mode_chip_toggle"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Text(
                            text = if (uiState.userProfile.isHostMode) "Host Mode" else "Guest Mode",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.userProfile.isHostMode) CampusMintLight else SecondaryText,
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = showCreateWizard,
                label = "hostWizardTransition",
                modifier = Modifier.weight(1f),
            ) { isWizard ->
                if (isWizard) {
                    CreateListingWizard(
                        defaultFaculty = uiState.userProfile.faculty,
                        defaultCohort = uiState.userProfile.cohort,
                        defaultUniversity = uiState.userProfile.university,
                        onCancel = { showCreateWizard = false },
                        onPublish = { title, uni, city, gate, price, faculty, cohort, power, wifi, tags, photo, bio ->
                            onPublishListing(title, uni, city, gate, price, faculty, cohort, power, wifi, tags, photo, bio)
                            onToggleHostMode(true)
                            showCreateWizard = false
                        },
                    )
                } else {
                    HostOverviewContent(
                        uiState = uiState,
                        onToggleHostMode = onToggleHostMode,
                        onStartCreate = { showCreateWizard = true },
                        onListingClick = onListingClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun HostOverviewContent(
    uiState: HomadeUiState,
    onToggleHostMode: (Boolean) -> Unit,
    onStartCreate: () -> Unit,
    onListingClick: (Listing) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 8.dp,
            bottom = 48.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Host/Guest toggle card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ElevatedCharcoal,
                border = BorderStroke(1.dp, CampusMint.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (uiState.userProfile.isHostMode) "Accepting student & alum guests" else "Switch to Host Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText,
                        )
                        Text(
                            text = "Pay it forward when you have an extra bunk or study room.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = uiState.userProfile.isHostMode,
                        onCheckedChange = onToggleHostMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MidnightBackground,
                            checkedTrackColor = CampusMintLight,
                            uncheckedThumbColor = SecondaryText,
                            uncheckedTrackColor = ElevatedSurface,
                        ),
                        modifier = Modifier.testTag("host_mode_switch"),
                    )
                }
            }
        }

        // Summary stats row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCard(
                    icon = Icons.Rounded.Payments,
                    accent = ScholarGold,
                    label = "Total Earnings",
                    value = formatNaira(uiState.hostTotalEarnings),
                    modifier = Modifier.weight(1.25f),
                )
                StatCard(
                    icon = Icons.Rounded.Groups,
                    accent = CampusMintLight,
                    label = "Upcoming Guests",
                    value = uiState.hostUpcomingGuests.toString(),
                    modifier = Modifier.weight(0.9f),
                )
                StatCard(
                    icon = Icons.Rounded.HomeWork,
                    accent = CampusMintLight,
                    label = "Active",
                    value = uiState.hostListings.size.toString(),
                    modifier = Modifier.weight(0.75f),
                )
            }
        }

        // Primary CTA: List Your Extra Bunk / Room
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(CampusMint, CampusMintLight))
                    )
                    .clickable(onClick = onStartCreate)
                    .testTag("create_listing_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MidnightBackground,
                    )
                    Text(
                        text = "List Your Extra Bunk / Room",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MidnightBackground,
                    )
                }
            }
        }

        // Active listings header
        item {
            Text(
                text = "Your Active Homages",
                style = MaterialTheme.typography.headlineSmall,
                color = PrimaryText,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        items(uiState.hostListings, key = { it.id }) { listing ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onListingClick(listing) },
                shape = RoundedCornerShape(20.dp),
                color = ElevatedCharcoal,
                border = BorderStroke(1.dp, CharcoalBorder),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HomadePhoto(
                        photoRef = listing.photoRefs.firstOrNull().orEmpty(),
                        contentDescription = listing.title,
                        modifier = Modifier
                            .size(74.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = listing.shortCampus,
                                style = MaterialTheme.typography.labelSmall,
                                color = CampusMintLight,
                            )
                            if (listing.isUserCreated) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ScholarGoldSoft,
                                ) {
                                    Text(
                                        text = "NEW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ScholarGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = listing.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "${formatNaira(listing.pricePerNight)}/night",
                                style = MaterialTheme.typography.labelLarge,
                                color = ScholarGold,
                            )
                            PowerOutletRating(rating = listing.powerOutletRating, iconSize = 13.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    accent: Color,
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
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateListingWizard(
    defaultFaculty: String,
    defaultCohort: String,
    defaultUniversity: String,
    onCancel: () -> Unit,
    onPublish: (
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
    ) -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var university by remember { mutableStateOf(defaultUniversity) }
    var city by remember { mutableStateOf("Lagos") }
    var nearestGate by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("14000") }
    var faculty by remember { mutableStateOf(defaultFaculty) }
    var cohort by remember { mutableStateOf(defaultCohort) }
    var powerRating by remember { mutableIntStateOf(4) }
    var hasWifi by remember { mutableStateOf(true) }
    var selectedTags by remember { mutableStateOf(setOf("#QuietStudy", "#WalkingDistance")) }
    var selectedPhotoRef by remember { mutableStateOf(PhotoCatalog.BUNK) }
    var bioNote by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoRef = uri.toString()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CampusMintLight,
        unfocusedBorderColor = CharcoalBorder,
        focusedTextColor = PrimaryText,
        unfocusedTextColor = PrimaryText,
        focusedLabelColor = CampusMintLight,
        unfocusedLabelColor = SecondaryText,
        focusedContainerColor = ElevatedCharcoal,
        unfocusedContainerColor = ElevatedCharcoal,
        cursorColor = ScholarGold,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        // Step progress pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("1. Space", "2. Vibe & Host", "3. Photo").forEachIndexed { idx, label ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (idx <= step) ScholarGold else CharcoalBorder)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == step) ScholarGold else SecondaryText,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (step) {
                0 -> {
                    item {
                        Text(
                            text = "Tell returning students about your space",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PrimaryText,
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it; errorMsg = null },
                            label = { Text("Listing title (e.g., Cozy Study Bunk - UNILAG)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("wizard_title_input"),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = university,
                            onValueChange = { university = it; errorMsg = null },
                            label = { Text("University / Campus") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Price / night (₦)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = nearestGate,
                            onValueChange = { nearestGate = it; errorMsg = null },
                            label = { Text("Nearest Gate / Landmark") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("wizard_gate_input"),
                        )
                    }
                }

                1 -> {
                    item {
                        Text(
                            text = "Host heritage & study setup",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PrimaryText,
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = faculty,
                            onValueChange = { faculty = it },
                            label = { Text("Faculty / Department") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = cohort,
                            onValueChange = { cohort = it },
                            label = { Text("Grad Year or Level (e.g., Mech Eng, '19)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = ElevatedCharcoal,
                            border = BorderStroke(1.dp, CharcoalBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Power Outlet Proximity (1–5 ⚡)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryText,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    (1..5).forEach { bolt ->
                                        val active = bolt <= powerRating
                                        IconButton(
                                            onClick = { powerRating = bolt },
                                            modifier = Modifier.testTag("power_bolt_$bolt"),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(if (active) ScholarGoldSoft else ElevatedSurface),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bolt,
                                                    contentDescription = "Set power rating $bolt",
                                                    tint = if (active) ScholarGold else SecondaryText,
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Wifi,
                                            contentDescription = null,
                                            tint = CampusMintLight,
                                        )
                                        Text(
                                            text = "Wi-Fi available",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PrimaryText,
                                        )
                                    }
                                    Switch(
                                        checked = hasWifi,
                                        onCheckedChange = { hasWifi = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = MidnightBackground,
                                            checkedTrackColor = CampusMintLight,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Vibe Tags",
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            VibeTagOptions.ALL.forEach { tag ->
                                val picked = tag in selectedTags
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedTags = if (picked) selectedTags - tag else selectedTags + tag
                                        },
                                    shape = RoundedCornerShape(50),
                                    color = if (picked) CampusMintSoft else ElevatedCharcoal,
                                    border = BorderStroke(1.dp, if (picked) CampusMint else CharcoalBorder),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (picked) CampusMintLight else SecondaryText,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Text(
                            text = "Add a photo & quick host note",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PrimaryText,
                        )
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("wizard_pick_photo_area"),
                        ) {
                            HomadePhoto(
                                photoRef = selectedPhotoRef,
                                contentDescription = "Listing photo preview",
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp),
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC0D0D0D),
                                border = BorderStroke(1.dp, ScholarGold.copy(alpha = 0.6f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = stringResource(R.string.cd_add_photo),
                                        tint = ScholarGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Upload from Gallery",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ScholarGold,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Or pick a curated preview style:",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(PhotoCatalog.ALL_KEYS) { key ->
                                val selected = selectedPhotoRef == key
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable { selectedPhotoRef = key },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                    ) {
                                        HomadePhoto(
                                            photoRef = key,
                                            contentDescription = PhotoCatalog.labelFor(key),
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = ScholarGold,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(18.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = PhotoCatalog.labelFor(key),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) ScholarGold else SecondaryText,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = bioNote,
                            onValueChange = { bioNote = it },
                            label = { Text("Welcome note for guests (optional)") },
                            minLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (errorMsg != null) {
                item {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        // Bottom wizard controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { if (step > 0) step -= 1 else onCancel() },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CharcoalBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
            ) {
                Text(
                    text = if (step == 0) "Cancel" else "Back",
                    color = PrimaryText,
                )
            }

            Button(
                onClick = {
                    when (step) {
                        0 -> {
                            if (title.isBlank()) {
                                errorMsg = "Please enter a short title for your bunk or room."
                            } else if (nearestGate.isBlank()) {
                                errorMsg = "Add the nearest campus gate or landmark."
                            } else {
                                errorMsg = null
                                step = 1
                            }
                        }
                        1 -> step = 2
                        2 -> {
                            val price = priceText.toIntOrNull() ?: 12000
                            onPublish(
                                title,
                                university,
                                city,
                                nearestGate,
                                price,
                                faculty,
                                cohort,
                                powerRating,
                                hasWifi,
                                selectedTags.toList(),
                                selectedPhotoRef,
                                bioNote,
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (step == 2) ScholarGold else CampusMint,
                    contentColor = MidnightBackground,
                ),
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("wizard_next_or_publish_button"),
            ) {
                Text(
                    text = if (step == 2) "Publish Homage" else "Continue",
                    fontWeight = FontWeight.Bold,
                    color = if (step == 2) MidnightBackground else Color.White,
                )
            }
        }
    }
}
