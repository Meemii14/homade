package com.example.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.HomadeBottomNavBar
import com.example.ui.components.HomadeNavigationRail
import com.example.ui.components.HomadeTab
import com.example.ui.components.HostCtaBanner
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HostDashboardScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MyHomesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.state.HomadeViewModel
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ScholarGold

private const val ROUTE_DETAIL = "detail/{listingId}"
private const val ROUTE_HOST = "host"

@Composable
fun HomadeApp(
    viewModel: HomadeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        val message = uiState.toastMessage
        if (message != null) {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
            viewModel.consumeToast()
        }
    }

    val isMainTab = HomadeTab.entries.any { it.route == currentRoute }
    val showHostBanner = currentRoute == HomadeTab.EXPLORE.route

    fun navigateToTab(tab: HomadeTab) {
        if (tab != HomadeTab.MESSAGES) {
            viewModel.openThread(null)
        }
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBackground)
    ) {
        val useNavRail = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isMainTab) {
                HomadeNavigationRail(
                    currentRoute = currentRoute,
                    unreadMessages = uiState.unreadMessageCount,
                    onSelectTab = ::navigateToTab,
                    modifier = Modifier.fillMaxHeight(),
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MidnightBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = ElevatedSurface,
                            contentColor = PrimaryText,
                            actionColor = ScholarGold,
                            shape = RoundedCornerShape(16.dp),
                        )
                    }
                },
                bottomBar = {
                    if (isMainTab && !useNavRail) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MidnightBackground.copy(alpha = 0.0f)),
                        ) {
                            if (showHostBanner) {
                                HostCtaBanner(
                                    onHostClick = { navController.navigate(ROUTE_HOST) },
                                )
                            }
                            HomadeBottomNavBar(
                                currentRoute = currentRoute,
                                unreadMessages = uiState.unreadMessageCount,
                                onSelectTab = ::navigateToTab,
                            )
                        }
                    } else if (showHostBanner && useNavRail) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            HostCtaBanner(
                                onHostClick = { navController.navigate(ROUTE_HOST) },
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = CampusMintLight)
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = HomadeTab.EXPLORE.route,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(HomadeTab.EXPLORE.route) {
                            ExploreScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectFaculty = viewModel::selectFaculty,
                                onSelectCampus = viewModel::selectCampusChip,
                                onClearFilters = viewModel::clearFilters,
                                onToggleWishlist = viewModel::toggleWishlist,
                                onListingClick = { listing ->
                                    navController.navigate("detail/${listing.id}")
                                },
                                bottomContentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                            )
                        }

                        composable(HomadeTab.MESSAGES.route) {
                            MessagesScreen(
                                uiState = uiState,
                                onOpenThread = viewModel::openThread,
                                onSendMessage = viewModel::sendMessage,
                                bottomContentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                            )
                        }

                        composable(HomadeTab.MY_HOMES.route) {
                            MyHomesScreen(
                                uiState = uiState,
                                onOpenThread = { threadId ->
                                    viewModel.openThread(threadId)
                                    navigateToTab(HomadeTab.MESSAGES)
                                },
                                onOpenListing = { listingId ->
                                    navController.navigate("detail/$listingId")
                                },
                                bottomContentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                            )
                        }

                        composable(HomadeTab.WISHLIST.route) {
                            WishlistScreen(
                                uiState = uiState,
                                onToggleWishlist = viewModel::toggleWishlist,
                                onListingClick = { listing ->
                                    navController.navigate("detail/${listing.id}")
                                },
                                onExploreClick = { navigateToTab(HomadeTab.EXPLORE) },
                                bottomContentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                            )
                        }

                        composable(HomadeTab.PROFILE.route) {
                            ProfileScreen(
                                uiState = uiState,
                                onToggleHostMode = viewModel::setHostMode,
                                onOpenHostDashboard = { navController.navigate(ROUTE_HOST) },
                                onSubmitVerification = viewModel::submitVerification,
                                onUpdatePayment = viewModel::updatePaymentMethod,
                                bottomContentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL,
                            arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
                        ) { entry ->
                            val listingId = entry.arguments?.getString("listingId").orEmpty()
                            val listing = uiState.listings.find { it.id == listingId }
                            if (listing != null) {
                                ListingDetailScreen(
                                    listing = listing,
                                    onBack = { navController.popBackStack() },
                                    onToggleWishlist = { viewModel.toggleWishlist(listing) },
                                    onConfirmBooking = { checkIn, checkOut, nights ->
                                        viewModel.confirmBooking(
                                            listing = listing,
                                            checkInMillis = checkIn,
                                            checkOutMillis = checkOut,
                                            nights = nights,
                                        ) {
                                            navController.popBackStack()
                                            navigateToTab(HomadeTab.MESSAGES)
                                        }
                                    },
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Listing not found", color = PrimaryText)
                                }
                            }
                        }

                        composable(ROUTE_HOST) {
                            HostDashboardScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleHostMode = viewModel::setHostMode,
                                onListingClick = { listing ->
                                    navController.navigate("detail/${listing.id}")
                                },
                                onPublishListing = { title, uni, city, gate, price, faculty, cohort, power, wifi, tags, photo, bio ->
                                    viewModel.publishListing(
                                        title = title,
                                        university = uni,
                                        city = city,
                                        nearestGate = gate,
                                        pricePerNight = price,
                                        faculty = faculty,
                                        cohort = cohort,
                                        powerOutletRating = power,
                                        hasWifi = wifi,
                                        vibeTags = tags,
                                        photoRef = photo,
                                        bioNote = bio,
                                        onPublished = {},
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
