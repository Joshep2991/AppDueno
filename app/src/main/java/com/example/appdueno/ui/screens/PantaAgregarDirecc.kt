package com.example.appdueno.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdueno.ui.viewmodel.AddressViewModel
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAddressScreen(
    addressViewModel: AddressViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var label by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lng by remember { mutableStateOf("") }
    var isLoadingLocation by remember { mutableStateOf(false) }

    val uiState by addressViewModel.uiState.collectAsStateWithLifecycle()

    // Launcher para solicitar permiso de ubicación
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permiso otorgado, obtener ubicación
            obtenerUbicacion(context) { latitude, longitude ->
                lat = latitude
                lng = longitude
                isLoadingLocation = false
            }
        } else {
            isLoadingLocation = false
        }
    }

    // Función para obtener ubicación
    fun solicitarUbicacion() {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Ya tiene permiso, obtener ubicación
                isLoadingLocation = true
                obtenerUbicacion(context) { latitude, longitude ->
                    lat = latitude
                    lng = longitude
                    isLoadingLocation = false
                }
            }
            else -> {
                // Solicitar permiso
                isLoadingLocation = true
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    // Navegar atrás cuando se cree exitosamente
    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            addressViewModel.clearSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Dirección") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Etiqueta (ej: Casa, Trabajo)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !uiState.isLoading,
                minLines = 2
            )

            // Botón para obtener ubicación automáticamente
            OutlinedButton(
                onClick = { solicitarUbicacion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !uiState.isLoading && !isLoadingLocation
            ) {
                if (isLoadingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Obteniendo ubicación...")
                } else {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Ubicación",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Usar Mi Ubicación")
                }
            }

            OutlinedTextField(
                value = lat,
                onValueChange = { lat = it },
                label = { Text("Latitud") },
                placeholder = { Text("-17.7670910") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !uiState.isLoading && !isLoadingLocation
            )

            OutlinedTextField(
                value = lng,
                onValueChange = { lng = it },
                label = { Text("Longitud") },
                placeholder = { Text("-63.1850691") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                enabled = !uiState.isLoading && !isLoadingLocation
            )

            if (uiState.error != null) {
                Text(
                    text = uiState.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = {
                    if (label.isNotBlank() && address.isNotBlank() &&
                        lat.isNotBlank() && lng.isNotBlank()) {
                        addressViewModel.createAddress(label, address, lat, lng)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading &&
                    label.isNotBlank() &&
                    address.isNotBlank() &&
                    lat.isNotBlank() &&
                    lng.isNotBlank()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar Dirección")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Consejo: Usa el botón 'Usar Mi Ubicación' o ingresa las coordenadas manualmente",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun obtenerUbicacion(
    context: android.content.Context,
    onLocationObtained: (String, String) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    try {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    android.util.Log.d("AddAddressScreen", "Ubicación obtenida: ${location.latitude}, ${location.longitude}")
                    onLocationObtained(
                        location.latitude.toString(),
                        location.longitude.toString()
                    )
                } else {
                    android.util.Log.e("AddAddressScreen", "Ubicación es null")
                    // Intentar con requestLocationUpdates si lastLocation es null
                    android.widget.Toast.makeText(
                        context,
                        "No se pudo obtener la ubicación. Intenta activar el GPS.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("AddAddressScreen", "Error obteniendo ubicación: ${exception.message}")
                android.widget.Toast.makeText(
                    context,
                    "Error obteniendo ubicación: ${exception.message}",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
    } catch (e: SecurityException) {
        android.util.Log.e("AddAddressScreen", "Excepción de seguridad: ${e.message}")
        android.widget.Toast.makeText(
            context,
            "Se necesita permiso de ubicación",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }
}

