package com.example.space4rent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.space4rent.model.UserRole
import com.example.space4rent.ui.screens.AddSpaceScreen
import com.example.space4rent.ui.screens.OwnerDashboardScreen
import com.example.space4rent.ui.screens.RenterDashboardScreen
import com.example.space4rent.ui.screens.RoleSelectionScreen
import com.example.space4rent.ui.screens.SpaceDetailScreen
import com.example.space4rent.ui.theme.Space4rentTheme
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
fun Space4RentApp(viewModel: SpaceViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState = viewModel.spaceUiState

    NavHost(navController = navController, startDestination = "role_selection") {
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
            when (uiState) {
                is SpaceUiState.Loading -> LoadingScreen()
                is SpaceUiState.Error -> ErrorScreen()
                is SpaceUiState.Success -> {
                    OwnerDashboardScreen(
                        spaces = uiState.spaces.filter { it.ownerId == "owner1" },
                        onAddSpaceClick = { navController.navigate("add_space") }
                    )
                }
            }
        }
        composable("renter_dashboard") {
            when (uiState) {
                is SpaceUiState.Loading -> LoadingScreen()
                is SpaceUiState.Error -> ErrorScreen()
                is SpaceUiState.Success -> {
                    RenterDashboardScreen(
                        spaces = uiState.spaces,
                        onSpaceClick = { space ->
                            navController.navigate("space_detail/${space.id}")
                        }
                    )
                }
            }
        }
        composable("add_space") {
            AddSpaceScreen(
                onSpaceAdded = { newSpace ->
                    viewModel.addSpace(newSpace) {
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
            if (uiState is SpaceUiState.Success) {
                val space = uiState.spaces.find { it.id == spaceId }
                if (space != null) {
                    SpaceDetailScreen(
                        space = space,
                        onBack = { navController.popBackStack() },
                        onBookClick = {
                            // TODO: Implement booking confirmation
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
