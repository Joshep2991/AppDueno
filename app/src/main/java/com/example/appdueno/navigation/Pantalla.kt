package com.example.appdueno.navigation

sealed class Pantalla(val route: String) {
    object Login : Pantalla("login")
    object Register : Pantalla("register")
    object Home : Pantalla("home")
    object Profile : Pantalla("profile")
    object MyPets : Pantalla("my_pets")
    object AddEditPet : Pantalla("add_edit_pet/{petId}") {
        fun createRoute(petId: Int? = null) = if (petId != null) "add_edit_pet/$petId" else "add_edit_pet/0"
    }
    object Walks : Pantalla("walks")
    object WalkDetail : Pantalla("walk_detail/{walkId}") {
        fun createRoute(walkId: Int) = "walk_detail/$walkId"
    }
    object NearbyWalkers : Pantalla("nearby_walkers")
    object WalkerDetail : Pantalla("walker_detail/{walkerId}") {
        fun createRoute(walkerId: Int) = "walker_detail/$walkerId"
    }
    object CreateWalk : Pantalla("create_walk/{walkerId}") {
        fun createRoute(walkerId: Int) = "create_walk/$walkerId"
    }
    object WalkPhotos : Pantalla("walk_photos/{walkId}") {
        fun createRoute(walkId: Int) = "walk_photos/$walkId"
    }
    object ReviewWalk : Pantalla("review_walk/{walkId}") {
        fun createRoute(walkId: Int) = "review_walk/$walkId"
    }
    object WalkRoute : Pantalla("walk_route/{walkId}") {
        fun createRoute(walkId: Int) = "walk_route/$walkId"
    }
    object AddAddress : Pantalla("add_address")
}

