package com.example.appdueno.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdueno.ui.viewmodel.WalkViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkRouteScreen(
    walkViewModel: WalkViewModel,
    walkId: Int,
    onNavigateBack: () -> Unit
) {
    val uiState by walkViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(walkId) {
        android.util.Log.d("WalkRouteScreen", "Loading walk $walkId for route display")
        walkViewModel.loadWalkById(walkId)
    }

    // Iniciar polling si el paseo está en progreso
    LaunchedEffect(uiState.selectedWalk?.status) {
        val walk = uiState.selectedWalk
        if (walk != null) {
            val status = walk.status.lowercase().trim()
            if (status in listOf("accepted", "in_progress", "aceptado", "en curso")) {
                android.util.Log.d("WalkRouteScreen", "Walk is in progress, starting polling")
                walkViewModel.startPollingWalk(walkId)
            }
        }
    }

    // Detener polling al salir
    DisposableEffect(Unit) {
        onDispose {
            android.util.Log.d("WalkRouteScreen", "Screen disposed, stopping polling")
            walkViewModel.stopPollingWalk()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recorrido del Paseo") },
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
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.selectedWalk == null -> {
                    Text(
                        text = "No se pudo cargar el paseo",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    val walk = uiState.selectedWalk!!
                    val hasRoute = !walk.locations.isNullOrEmpty()

                    if (!hasRoute) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "📍 Aún no hay recorrido disponible",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "El recorrido se mostrará cuando el paseador inicie el paseo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        // Parsear puntos de la ruta desde locations
                        val points = walk.locations.mapNotNull {
                            try {
                                val lat = it.lat.toDouble()
                                val lng = it.lng.toDouble()
                                LatLng(lat, lng)
                            } catch (e: Exception) {
                                android.util.Log.e("WalkRouteScreen", "Error parsing location: ${e.message}")
                                null
                            }
                        }

                        if (points.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "⚠️ Error al cargar el recorrido",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Los datos del recorrido no son válidos",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Mapa con el recorrido
                                val cameraPositionState = rememberCameraPositionState {
                                    position = CameraPosition.fromLatLngZoom(points.first(), 15f)
                                }

                                GoogleMap(
                                    modifier = Modifier.fillMaxSize(),
                                    cameraPositionState = cameraPositionState
                                ) {
                                    // Línea del recorrido
                                    Polyline(
                                        points = points,
                                        color = androidx.compose.ui.graphics.Color(0xFF2196F3),
                                        width = 10f
                                    )

                                    // Marcador de inicio (verde)
                                    Marker(
                                        state = MarkerState(position = points.first()),
                                        title = "Inicio del paseo",
                                        snippet = walk.startedAt ?: "Hora de inicio"
                                    )

                                    // Marcador de posición actual/final (rojo)
                                    Marker(
                                        state = MarkerState(position = points.last()),
                                        title = if (walk.status.lowercase().trim() in listOf("finished", "finalizado", "completed"))
                                            "Final del paseo"
                                        else
                                            "Posición actual",
                                        snippet = walk.endedAt ?: "Última actualización"
                                    )
                                }

                                // Card de información flotante
                                Card(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Puntos del recorrido",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${points.size}",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            // Indicador de actualización en tiempo real
                                            val statusNorm = walk.status.lowercase().trim()
                                            if (statusNorm in listOf("in_progress", "accepted", "aceptado", "en curso")) {
                                                Column(
                                                    horizontalAlignment = Alignment.End
                                                ) {
                                                    if (uiState.isPolling) {
                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(16.dp),
                                                                strokeWidth = 2.dp
                                                            )
                                                            Text(
                                                                text = "Actualizando...",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = "📍 En vivo",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "✓ Finalizado",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Información adicional
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            if (walk.startedAt != null) {
                                                Column {
                                                    Text(
                                                        text = "Inicio",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = walk.startedAt,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }

                                            if (walk.endedAt != null) {
                                                Column(
                                                    horizontalAlignment = Alignment.End
                                                ) {
                                                    Text(
                                                        text = "Fin",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = walk.endedAt,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Indicador de estado en la parte superior
                                val statusNorm = walk.status.lowercase().trim()
                                if (statusNorm in listOf("in_progress", "accepted", "aceptado", "en curso")) {
                                    Card(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    ) {
                                        Text(
                                            text = "Actualización cada 1 min",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

