package com.example.appdueno.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.appdueno.ui.screens.*
import com.example.appdueno.ui.viewmodel.AddressViewModel
import com.example.appdueno.ui.viewmodel.AuthViewModel
import com.example.appdueno.ui.viewmodel.PetViewModel
import com.example.appdueno.ui.viewmodel.WalkViewModel
import com.example.appdueno.ui.viewmodel.WalkerViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    petViewModel: PetViewModel,
    walkViewModel: WalkViewModel,
    walkerViewModel: WalkerViewModel,
    addressViewModel: AddressViewModel,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth
        composable(Pantalla.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Pantalla.Register.route)
                },
                onNavigateToHome = {
                    navController.navigate(Pantalla.Home.route) {
                        popUpTo(Pantalla.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Pantalla.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Pantalla.Home.route) {
                        popUpTo(Pantalla.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // Home
        composable(Pantalla.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                onNavigateToMyPets = {
                    navController.navigate(Pantalla.MyPets.route)
                },
                onNavigateToWalks = {
                    navController.navigate(Pantalla.Walks.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Pantalla.Profile.route)
                },
                onLogout = {
                    navController.navigate(Pantalla.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Profile
        composable(Pantalla.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Pets
        composable(Pantalla.MyPets.route) {
            MyPetsScreen(
                petViewModel = petViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddPet = {
                    navController.navigate(Pantalla.AddEditPet.createRoute())
                },
                onNavigateToEditPet = { petId ->
                    navController.navigate(Pantalla.AddEditPet.createRoute(petId))
                }
            )
        }

        composable(
            route = Pantalla.AddEditPet.route,
            arguments = listOf(navArgument("petId") { type = NavType.IntType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getInt("petId")
            AddEditPetScreen(
                petViewModel = petViewModel,
                petId = if (petId == 0) null else petId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Walks
        composable(Pantalla.Walks.route) {
            WalksScreen(
                walkViewModel = walkViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkDetail = { walkId ->
                    navController.navigate(Pantalla.WalkDetail.createRoute(walkId))
                },
                onNavigateToNearbyWalkers = {
                    navController.navigate(Pantalla.NearbyWalkers.route)
                }
            )
        }

        composable(
            route = Pantalla.WalkDetail.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkDetailScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPhotos = { id ->
                    navController.navigate(Pantalla.WalkPhotos.createRoute(id))
                },
                onNavigateToReview = { id ->
                    navController.navigate(Pantalla.ReviewWalk.createRoute(id))
                },
                onNavigateToRoute = { id ->
                    navController.navigate(Pantalla.WalkRoute.createRoute(id))
                }
            )
        }

        composable(
            route = Pantalla.WalkPhotos.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkPhotosScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Pantalla.ReviewWalk.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            ReviewWalkScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

         composable(
            route = Pantalla.WalkRoute.route,
            arguments = listOf(navArgument("walkId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkId = backStackEntry.arguments?.getInt("walkId") ?: 0
            WalkRouteScreen(
                walkViewModel = walkViewModel,
                walkId = walkId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Walkers
        composable(Pantalla.NearbyWalkers.route) {
            NearbyWalkersScreen(
                walkerViewModel = walkerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToWalkerDetail = { walkerId ->
                    navController.navigate(Pantalla.WalkerDetail.createRoute(walkerId))
                }
            )
        }

        composable(
            route = Pantalla.WalkerDetail.route,
            arguments = listOf(navArgument("walkerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkerId = backStackEntry.arguments?.getInt("walkerId") ?: 0
            WalkerDetailScreen(
                walkerViewModel = walkerViewModel,
                walkerId = walkerId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCreateWalk = { id ->
                    navController.navigate(Pantalla.CreateWalk.createRoute(id))
                }
            )
        }

        composable(
            route = Pantalla.CreateWalk.route,
            arguments = listOf(navArgument("walkerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val walkerId = backStackEntry.arguments?.getInt("walkerId") ?: 0
            CreateWalkScreen(
                walkViewModel = walkViewModel,
                petViewModel = petViewModel,
                addressViewModel = addressViewModel,
                walkerId = walkerId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddAddress = {
                    navController.navigate(Pantalla.AddAddress.route)
                }
            )
        }

        // Addresses
        composable(Pantalla.AddAddress.route) {
            AddAddressScreen(
                addressViewModel = addressViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

