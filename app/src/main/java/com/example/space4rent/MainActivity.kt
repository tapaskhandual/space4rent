package com.example.space4rent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.space4rent.model.BookingStatus
import com.example.space4rent.model.UserRole
import com.example.space4rent.ui.screens.*
import com.example.space4rent.ui.theme.Space4rentTheme
import com.example.space4rent.ui.viewmodel.AuthViewModel
import com.example.space4rent.ui.viewmodel.SpaceUiState
import com.example.space4rent.ui.viewmodel.SpaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Space4rentTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Space4RentApp()
                }
            }
        }
    }
}

@Composable
fun Space4RentApp(
    spaceViewModel: SpaceViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val spaceUiState = spaceViewModel.spaceUiState
    val currentUser = authViewModel.currentUser

    NavHost(
        navController = navController,
        startDestination = if (currentUser == null) "auth" else "role_selection"
    ) {
        composable("auth") {
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = {
                    navController.navigate("role_selection") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        
        composable("role_selection") {
            RoleSelectionScreen(onRoleSelected = { role ->
                if (role == UserRole.OWNER) {
                    navController.navigate("owner_dashboard")
                } else {
                    navController.navigate("renter_dashboard")
                }
            })
        }
        
        composable("owner_dashboard") {
            when (spaceUiState) {
                is SpaceUiState.Loading -> LoadingScreen()
                is SpaceUiState.Error -> ErrorScreen()
                is SpaceUiState.Success -> {
                    OwnerDashboardScreen(
                        spaces = spaceUiState.spaces.filter { it.ownerId == currentUser?.id },
                        bookings = spaceUiState.bookings.filter { it.ownerId == currentUser?.id },
                        onAddSpaceClick = { navController.navigate("add_space") },
                        onAcceptBooking = { id -> spaceViewModel.updateBookingStatus(id, BookingStatus.ACCEPTED) },
                        onRejectBooking = { id -> spaceViewModel.updateBookingStatus(id, BookingStatus.REJECTED) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        
        composable("renter_dashboard") {
            when (spaceUiState) {
                is SpaceUiState.Loading -> LoadingScreen()
                is SpaceUiState.Error -> ErrorScreen()
                is SpaceUiState.Success -> {
                    RenterDashboardScreen(
                        spaces = spaceUiState.spaces,
                        onSpaceClick = { space ->
                            navController.navigate("space_detail/${space.id}")
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        
        composable("add_space") {
            AddSpaceScreen(
                onSpaceAdded = { newSpace ->
                    val spaceWithUser = newSpace.copy(ownerId = currentUser?.id ?: "unknown")
                    spaceViewModel.addSpace(spaceWithUser) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = "space_detail/{spaceId}",
            arguments = listOf(navArgument("spaceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val spaceId = backStackEntry.arguments?.getString("spaceId")
            if (spaceUiState is SpaceUiState.Success) {
                val space = spaceUiState.spaces.find { it.id == spaceId }
                if (space != null) {
                    SpaceDetailScreen(
                        space = space,
                        onBack = { navController.popBackStack() },
                        onBookClick = { booking ->
                            val bookingWithUser = booking.copy(renterId = currentUser?.id ?: "unknown")
                            spaceViewModel.createBooking(bookingWithUser) {
                                navController.popBackStack()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "An error occurred. Please check your connection.")
    }
}
