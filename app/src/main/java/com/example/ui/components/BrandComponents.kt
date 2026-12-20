package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PhotoCatalog
import com.example.ui.theme.CampusMint
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CampusMintSoft
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.WarmCream
import java.util.Locale

@Composable
fun HomadeLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
) {
    val description = stringResource(R.string.cd_brand_logo)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Gold/Cream rounded house base
        val housePath = Path().apply {
            moveTo(w * 0.20f, h * 0.62f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.80f, h * 0.62f)
            lineTo(w * 0.80f, h * 0.90f)
            quadraticTo(w * 0.80f, h * 0.95f, w * 0.74f, h * 0.95f)
            lineTo(w * 0.26f, h * 0.95f)
            quadraticTo(w * 0.20f, h * 0.95f, w * 0.20f, h * 0.90f)
            close()
        }
        drawPath(housePath, color = WarmCream)

        // Subtle arched gold-tinted doorway cut
        drawRoundRect(
            color = MidnightBackground,
            topLeft = Offset(w * 0.42f, h * 0.70f),
            size = Size(w * 0.16f, h * 0.25f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )

        // Gold warm accent band under cap
        drawRoundRect(
            color = ScholarGold,
            topLeft = Offset(w * 0.30f, h * 0.35f),
            size = Size(w * 0.40f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )

        // Minimalist Campus Mint graduation cap diamond stacked on top
        val capPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.92f, h * 0.27f)
            lineTo(w * 0.50f, h * 0.45f)
            lineTo(w * 0.08f, h * 0.27f)
            close()
        }
        drawPath(capPath, color = CampusMint)

        // Tassel
        drawLine(
            color = CampusMintLight,
            start = Offset(w * 0.84f, h * 0.27f),
            end = Offset(w * 0.84f, h * 0.49f),
            strokeWidth = w * 0.045f,
        )
        drawCircle(
            color = ScholarGold,
            radius = w * 0.048f,
            center = Offset(w * 0.84f, h * 0.50f),
        )
    }
}

@Composable
fun HomadeWordmark(
    modifier: Modifier = Modifier,
    logoSize: Dp = 30.dp,
    fontSizeSp: Int = 24,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        HomadeLogoMark(size = logoSize)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "homade",
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            letterSpacing = (-0.8).sp,
            color = CampusMintLight,
        )
    }
}

@Composable
fun RatingBadge(
    rating: Double,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xB30D0D0D),
        border = BorderStroke(1.dp, CharcoalBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = ScholarGold,
                modifier = Modifier.size(if (compact) 13.dp else 15.dp),
            )
            Text(
                text = String.format(Locale.US, "%.1f", rating),
                style = MaterialTheme.typography.labelMedium,
                color = ScholarGold,
            )
        }
    }
}

@Composable
fun PowerOutletRating(
    rating: Int,
    modifier: Modifier = Modifier,
    iconSize: Dp = 15.dp,
    showLabel: Boolean = false,
) {
    val safeRating = rating.coerceIn(1, 5)
    Row(
        modifier = modifier.semantics {
            contentDescription = "Power outlet proximity $safeRating out of 5"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        repeat(5) { idx ->
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = if (idx < safeRating) ScholarGold else Color(0xFF424242),
                modifier = Modifier.size(iconSize),
            )
        }
        if (showLabel) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$safeRating/5",
                style = MaterialTheme.typography.labelSmall,
                color = ScholarGold,
            )
        }
    }
}

@Composable
fun VibeTagPill(
    tag: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (highlighted) CampusMintSoft else ElevatedSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) CampusMint.copy(alpha = 0.45f) else CharcoalBorder,
        ),
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) CampusMintLight else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun VerifiedUniversityBadge(
    label: String = "Verified Alum",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = CampusMintSoft,
        border = BorderStroke(1.dp, CampusMint.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = stringResource(R.string.cd_verified_badge),
                tint = CampusMintLight,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CampusMintLight,
            )
        }
    }
}

@Composable
fun HostLineBadge(
    roleLabel: String,
    hostFirstName: String,
    cohort: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(ScholarGold.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = ScholarGold,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = "$roleLabel: $hostFirstName ($cohort)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
    }
}

@Composable
fun HomadeAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    accentColor: Color = CampusMint,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = 0.22f))
            .border(1.5.dp, accentColor.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            color = if (accentColor == ScholarGold) ScholarGold else CampusMintLight,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun HomadePhoto(
    photoRef: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (PhotoCatalog.isBundledRes(photoRef)) {
        Image(
            painter = painterResource(id = PhotoCatalog.toDrawableRes(photoRef)),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        AsyncImage(
            model = photoRef,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}
