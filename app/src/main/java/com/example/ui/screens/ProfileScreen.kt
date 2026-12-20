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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.initialsFor
import com.example.ui.components.HomadeAvatar
import com.example.ui.components.VerifiedUniversityBadge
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

private val PaymentOptions = listOf(
    "Paystack · Mastercard •••• 4821",
    "Flutterwave · Verve •••• 9012",
    "Bank Transfer · GTBank Instant",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: HomadeUiState,
    onToggleHostMode: (Boolean) -> Unit,
    onOpenHostDashboard: () -> Unit,
    onSubmitVerification: (email: String, university: String, faculty: String, cohort: String, matricId: String, method: String) -> Unit,
    onUpdatePayment: (String) -> Unit,
    bottomContentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.userProfile
    var showVerifySheet by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PrimaryText,
                )
            }

            // University Identity Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, CampusMint.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            HomadeAvatar(
                                initials = initialsFor(profile.fullName),
                                size = 64.dp,
                                accentColor = ScholarGold,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = profile.fullName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PrimaryText,
                                )
                                Text(
                                    text = profile.university,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText,
                                )
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CampusMintLight,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            VerifiedUniversityBadge(
                                label = if (profile.isVerified) "Verified · ${profile.verificationMethod}" else "Unverified",
                            )
                        }

                        // Faculty badge bar
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ScholarGoldSoft,
                            border = BorderStroke(1.dp, ScholarGold.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = ScholarGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = profile.faculty,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PrimaryText,
                                        )
                                        Text(
                                            text = "${profile.cohort} · ID: ${profile.matricOrAlumniId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ScholarGold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Verification flow trigger
            item {
                ProfileActionRow(
                    icon = Icons.Rounded.Badge,
                    iconTint = CampusMintLight,
                    title = "University Verification",
                    subtitle = "Update .edu.ng email, matriculation or alumni ID",
                    onClick = { showVerifySheet = true },
                    testTag = "profile_verify_row",
                )
            }

            // Host mode switch + Dashboard shortcut
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, CharcoalBorder),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HomeWork,
                                    contentDescription = null,
                                    tint = ScholarGold,
                                )
                                Column {
                                    Text(
                                        text = "Host Mode",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText,
                                    )
                                    Text(
                                        text = if (profile.isHostMode) "Listing & earning enabled" else "Browsing as a guest",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                    )
                                }
                            }
                            Switch(
                                checked = profile.isHostMode,
                                onCheckedChange = onToggleHostMode,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MidnightBackground,
                                    checkedTrackColor = CampusMintLight,
                                ),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .background(ElevatedSurface)
                                .clickable(onClick = onOpenHostDashboard)
                                .padding(horizontal = 16.dp)
                                .testTag("open_host_dashboard_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Open Host Dashboard & Create Listing",
                                style = MaterialTheme.typography.labelLarge,
                                color = CampusMintLight,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = CampusMintLight,
                            )
                        }
                    }
                }
            }

            // Saved Payment Method
            item {
                ProfileActionRow(
                    icon = Icons.Rounded.CreditCard,
                    iconTint = ScholarGold,
                    title = "Saved Payment Method",
                    subtitle = profile.paymentLabel,
                    onClick = { showPaymentSheet = true },
                    testTag = "profile_payment_row",
                )
            }
        }
    }

    if (showVerifySheet) {
        var method by remember { mutableStateOf(profile.verificationMethod) }
        var email by remember { mutableStateOf(profile.email) }
        var university by remember { mutableStateOf(profile.university) }
        var faculty by remember { mutableStateOf(profile.faculty) }
        var cohort by remember { mutableStateOf(profile.cohort) }
        var matricId by remember { mutableStateOf(profile.matricOrAlumniId) }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CampusMintLight,
            unfocusedBorderColor = CharcoalBorder,
            focusedTextColor = PrimaryText,
            unfocusedTextColor = PrimaryText,
            focusedLabelColor = CampusMintLight,
            unfocusedLabelColor = SecondaryText,
            focusedContainerColor = ElevatedSurface,
            unfocusedContainerColor = ElevatedSurface,
        )

        ModalBottomSheet(
            onDismissRequest = { showVerifySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ElevatedCharcoal,
            contentColor = PrimaryText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = CampusMintLight,
                    )
                    Text(
                        text = "Verify Alma Mater",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PrimaryText,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(".edu.ng Alumni Email", "Matriculation ID").forEach { option ->
                        val active = method == option
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) CampusMintSoft else ElevatedSurface,
                            border = BorderStroke(1.dp, if (active) CampusMint else CharcoalBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { method = option },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) CampusMintLight else SecondaryText,
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(".edu.ng Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = university,
                    onValueChange = { university = it },
                    label = { Text("University") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = faculty,
                        onValueChange = { faculty = it },
                        label = { Text("Faculty") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = cohort,
                        onValueChange = { cohort = it },
                        label = { Text("Class / Level") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = matricId,
                    onValueChange = { matricId = it },
                    label = { Text("Matriculation / Alumni ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        onSubmitVerification(email, university, faculty, cohort, matricId, method)
                        showVerifySheet = false
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScholarGold,
                        contentColor = MidnightBackground,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_verification_button"),
                ) {
                    Text("Confirm Verification", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPaymentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            containerColor = ElevatedCharcoal,
            contentColor = PrimaryText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Saved Payment Method",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PrimaryText,
                )
                PaymentOptions.forEach { option ->
                    val selected = profile.paymentLabel == option
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdatePayment(option)
                                showPaymentSheet = false
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) CampusMintSoft else ElevatedSurface,
                        border = BorderStroke(1.dp, if (selected) CampusMint else CharcoalBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) CampusMintLight else PrimaryText,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = CampusMintLight,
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
private fun ProfileActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, CharcoalBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = SecondaryText,
            )
        }
    }
}
