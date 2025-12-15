package com.example.appdueno.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.appdueno.data.model.Walker
import com.example.appdueno.ui.viewmodel.WalkerViewModel
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyWalkersScreen(
    walkerViewModel: WalkerViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToWalkerDetail: (Int) -> Unit
) {
    val uiState by walkerViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) {
            loadNearbyWalkers(context, walkerViewModel)
        }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            loadNearbyWalkers(context, walkerViewModel)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseadores Cercanos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                !hasLocationPermission -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Se necesita permiso de ubicación para ver paseadores cercanos")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }) {
                            Text("Otorgar permiso")
                        }
                    }
                }
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = {
                            loadNearbyWalkers(context, walkerViewModel)
                        }) {
                            Text("Reintentar")
                        }
                    }
                }
                uiState.walkers.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No hay paseadores disponibles cerca",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = {
                            loadNearbyWalkers(context, walkerViewModel)
                        }) {
                            Text("Buscar de nuevo")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.walkers) { walker ->
                            WalkerItem(
                                walker = walker,
                                onClick = { onNavigateToWalkerDetail(walker.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalkerItem(
    walker: Walker,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (walker.photoUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Sin foto", modifier = Modifier.size(32.dp))
                }
            } else {
                AsyncImage(
                    model = walker.photoUrl,
                    contentDescription = walker.name ?: "",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = walker.name,
                    style = MaterialTheme.typography.titleMedium
                )

                // Mostrar precio desde extras.priceHour
                walker.extras?.priceHour?.let { price ->
                    Text(
                        text = "Tarifa: $price",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Mostrar rating desde extras.ratingSummary
                walker.extras?.ratingSummary?.let { rating ->
                    Text(
                        text = "⭐ ${String.format("%.1f", rating)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun loadNearbyWalkers(context: android.content.Context, walkerViewModel: WalkerViewModel) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    try {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    android.util.Log.d("NearbyWalkersScreen", "Location found: ${location.latitude}, ${location.longitude}")
                    walkerViewModel.loadNearbyWalkers(
                        location.latitude.toString(),
                        location.longitude.toString()
                    )
                } else {
                    android.util.Log.e("NearbyWalkersScreen", "Location is null, using default coordinates")
                    // Si no hay ubicación, usar coordenadas por defecto (Santa Cruz, Bolivia)
                    walkerViewModel.loadNearbyWalkers("-17.7833", "-63.1821")
                }
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("NearbyWalkersScreen", "Failed to get location: ${exception.message}")
                // En caso de error, usar coordenadas por defecto
                walkerViewModel.loadNearbyWalkers("-17.7833", "-63.1821")
            }
    } catch (e: SecurityException) {
        android.util.Log.e("NearbyWalkersScreen", "Security exception: ${e.message}")
        // En caso de error de seguridad, usar coordenadas por defecto
        walkerViewModel.loadNearbyWalkers("-17.7833", "-63.1821")
    }
}
