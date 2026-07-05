package com.example.bookinglapanganfutsal.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bookinglapanganfutsal.BookingApplication
import com.example.bookinglapanganfutsal.ui.components.AppHeader
import com.example.bookinglapanganfutsal.ui.screens.BookingDetailScreen
import com.example.bookinglapanganfutsal.ui.screens.BookingFormScreen
import com.example.bookinglapanganfutsal.ui.screens.HistoryScreen
import com.example.bookinglapanganfutsal.ui.screens.HomeScreen
import com.example.bookinglapanganfutsal.ui.screens.LapanganDetailScreen
import com.example.bookinglapanganfutsal.ui.screens.ProfileScreen
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModel
import com.example.bookinglapanganfutsal.ui.viewmodel.BookingViewModelFactory
import com.example.bookinglapanganfutsal.ui.viewmodel.ProfileViewModel
import com.example.bookinglapanganfutsal.ui.viewmodel.ProfileViewModelFactory

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
)

@Composable
fun BookingNavGraph(
    application: BookingApplication,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val bookingViewModel: BookingViewModel = viewModel(
        factory = BookingViewModelFactory(application.bookingRepository)
    )
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(application.profileRepository)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomNavRoutes
    val showBack = currentRoute !in Routes.bottomNavRoutes

    val lapanganList by bookingViewModel.lapanganList.collectAsState()

    val headerTitle = when {
        currentRoute?.startsWith("lapangan_detail") == true -> {
            val id = navBackStackEntry?.arguments?.getInt("lapanganId") ?: 0
            lapanganList.find { it.id == id }?.namaLapangan ?: "Detail Lapangan"
        }
        else -> "TANJUNG SARI FUTSAL"
    }

    val bottomNavItems = listOf(
        BottomNavItem(Routes.HOME, "Home") {
            Icon(Icons.Default.Home, contentDescription = "Home")
        },
        BottomNavItem(Routes.ADD_BOOKING, "Booking") {
            Icon(Icons.Default.Add, contentDescription = "Tambah Booking")
        },
        BottomNavItem(Routes.HISTORY, "Riwayat") {
            Icon(Icons.Default.History, contentDescription = "Riwayat")
        },
        BottomNavItem(Routes.PROFILE, "Profil") {
            Icon(Icons.Default.Person, contentDescription = "Profil")
        }
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            AppHeader(
                title = headerTitle,
                showBack = showBack,
                onBack = { navController.navigateUp() }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = item.icon,
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    bookingViewModel = bookingViewModel,
                    onCourtClick = { id -> navController.navigate(Routes.lapanganDetail(id)) },
                    onBookingClick = { id -> navController.navigate(Routes.bookingDetail(id)) }
                )
            }

            composable(Routes.ADD_BOOKING) {
                BookingFormScreen(
                    bookingId = 0,
                    preselectedLapanganId = 0,
                    bookingViewModel = bookingViewModel,
                    onSaved = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HISTORY) {
                HistoryScreen(
                    bookingViewModel = bookingViewModel,
                    onBookingClick = { id -> navController.navigate(Routes.bookingDetail(id)) }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(profileViewModel = profileViewModel)
            }

            composable(
                route = Routes.BOOKING_DETAIL,
                arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
            ) { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
                BookingDetailScreen(
                    bookingId = bookingId,
                    bookingViewModel = bookingViewModel,
                    onEdit = { id -> navController.navigate(Routes.bookingEdit(id)) },
                    onDeleted = { navController.navigateUp() }
                )
            }

            composable(
                route = Routes.BOOKING_EDIT,
                arguments = listOf(navArgument("bookingId") { type = NavType.IntType })
            ) { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
                BookingFormScreen(
                    bookingId = bookingId,
                    preselectedLapanganId = 0,
                    bookingViewModel = bookingViewModel,
                    onSaved = { navController.navigateUp() },
                    onCancel = { navController.navigateUp() }
                )
            }

            composable(
                route = Routes.LAPANGAN_DETAIL,
                arguments = listOf(navArgument("lapanganId") { type = NavType.IntType })
            ) { backStackEntry ->
                val lapanganId = backStackEntry.arguments?.getInt("lapanganId") ?: 0
                LapanganDetailScreen(
                    lapanganId = lapanganId,
                    bookingViewModel = bookingViewModel,
                    onBookingClick = { id -> navController.navigate(Routes.bookingDetail(id)) }
                )
            }
        }
    }
}
