package com.example.appdueno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.appdueno.data.api.RetrofitClient
import com.example.appdueno.navigation.AppNavigation
import com.example.appdueno.navigation.Pantalla
import com.example.appdueno.ui.theme.AppDuenoTheme
import com.example.appdueno.ui.viewmodel.AuthViewModel
import com.example.appdueno.ui.viewmodel.AddressViewModel
import com.example.appdueno.ui.viewmodel.PetViewModel
import com.example.appdueno.ui.viewmodel.WalkViewModel
import com.example.appdueno.ui.viewmodel.WalkerViewModel

class MainActivity : ComponentActivity() {

    private lateinit var authViewModel: AuthViewModel
    private lateinit var petViewModel: PetViewModel
    private lateinit var walkViewModel: WalkViewModel
    private lateinit var walkerViewModel: WalkerViewModel
    private lateinit var addressViewModel: AddressViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar RetrofitClient con el contexto
        RetrofitClient.initialize(this)

        // Inicializar ViewModels (los repositorios son objects singleton)
        authViewModel = AuthViewModel()
        petViewModel = PetViewModel()
        walkViewModel = WalkViewModel()
        walkerViewModel = WalkerViewModel()
        addressViewModel = AddressViewModel()

        enableEdgeToEdge()

        setContent {
            AppDuenoTheme {
                val navController = rememberNavController()
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()

                // Verificar el estado de autenticación al iniciar
                LaunchedEffect(Unit) {
                    authViewModel.checkAuthStatus()
                }

                // Determinar la pantalla inicial basándose en el estado de autenticación
                val startDestination = if (authState.isLoggedIn) {
                    Pantalla.Home.route
                } else {
                    Pantalla.Login.route
                }

                AppNavigation(
                    navController = navController,
                    authViewModel = authViewModel,
                    petViewModel = petViewModel,
                    walkViewModel = walkViewModel,
                    walkerViewModel = walkerViewModel,
                    addressViewModel = addressViewModel,
                    startDestination = startDestination
                )
            }
        }
    }
}