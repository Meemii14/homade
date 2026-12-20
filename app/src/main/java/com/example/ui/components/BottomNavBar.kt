package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CampusMint
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CampusMintSoft
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.SecondaryText

enum class HomadeTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val hasGradCapOverlay: Boolean = false,
) {
    EXPLORE("explore", R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore),
    MESSAGES("messages", R.string.nav_messages, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    MY_HOMES("my_homes", R.string.nav_my_homes, Icons.Rounded.Home, Icons.Outlined.Home, hasGradCapOverlay = true),
    WISHLIST("wishlist", R.string.nav_wishlist, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    PROFILE("profile", R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.PersonOutline),
}

@Composable
fun HostCtaBanner(
    onHostClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, CampusMint.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF172721), ElevatedCharcoal)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HOST STUDENTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CampusMintLight,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Pay it forward and earn.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onHostClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusMint,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("host_banner_cta"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.host_cta),
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 0.6.sp,
                )
            }
        }
    }
}

@Composable
fun HomadeBottomNavBar(
    currentRoute: String?,
    unreadMessages: Int,
    onSelectTab: (HomadeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, CharcoalBorder),
        shadowElevation = 12.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomadeTab.entries.forEach { tab ->
                val isSelected = currentRoute == tab.route
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("nav_tab_${tab.route}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) CampusMintSoft else Color.Transparent)
                                .padding(horizontal = 14.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            TabIconWithBadge(
                                tab = tab,
                                selected = isSelected,
                                unreadMessages = unreadMessages,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = if (isSelected) CampusMintLight else SecondaryText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomadeNavigationRail(
    currentRoute: String?,
    unreadMessages: Int,
    onSelectTab: (HomadeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationRail(
        modifier = modifier,
        containerColor = ElevatedCharcoal,
        contentColor = CampusMintLight,
        header = {
            Box(modifier = Modifier.padding(top = 12.dp, bottom = 16.dp)) {
                HomadeLogoMark(size = 34.dp)
            }
        },
    ) {
        HomadeTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        unreadMessages = unreadMessages,
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = CampusMintLight,
                    selectedTextColor = CampusMintLight,
                    indicatorColor = CampusMintSoft,
                    unselectedIconColor = SecondaryText,
                    unselectedTextColor = SecondaryText,
                ),
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: HomadeTab,
    selected: Boolean,
    unreadMessages: Int,
) {
    Box(contentAlignment = Alignment.Center) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = stringResource(tab.labelRes),
            tint = if (selected) CampusMintLight else SecondaryText,
            modifier = Modifier.size(22.dp),
        )
        if (tab.hasGradCapOverlay) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = if (selected) ScholarGold else SecondaryText,
                modifier = Modifier
                    .size(11.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-3).dp),
            )
        }
        if (tab == HomadeTab.MESSAGES && unreadMessages > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-3).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(ScholarGold),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = unreadMessages.coerceAtMost(9).toString(),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = MidnightBackground,
                )
            }
        }
    }
}
