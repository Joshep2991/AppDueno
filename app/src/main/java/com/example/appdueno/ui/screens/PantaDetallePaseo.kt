package com.example.appdueno.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdueno.ui.viewmodel.WalkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkDetailScreen(
    walkViewModel: WalkViewModel,
    walkId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToPhotos: (Int) -> Unit,
    onNavigateToReview: (Int) -> Unit,
    onNavigateToRoute: (Int) -> Unit
) {
    val uiState by walkViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(walkId) {
        walkViewModel.loadWalkById(walkId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paseo") },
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
                uiState.selectedWalk != null -> {
                    val walk = uiState.selectedWalk!!

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Información del paseo
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Mascota: ${walk.pet?.name ?: "N/A"}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Paseador: ${walk.walker?.name ?: "N/A"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Fecha: ${walk.scheduledAt}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Duración: ${walk.durationMinutes} minutos",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Estado: ${walk.status}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                walk.notes?.let {
                                    Text(
                                        text = "Notas: ${it.orEmpty()}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                            }
                        }

                        // Botones de acción
                        val statusNorm = walk.status.lowercase().trim()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Botón Ver Recorrido - siempre visible si el paseo está aceptado, en progreso o finalizado
                            if (statusNorm in listOf("accepted", "in_progress", "aceptado", "en curso", "finished", "finalizado", "completed")) {
                                Button(
                                    onClick = { onNavigateToRoute(walk.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Place,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ver Recorrido en Mapa")
                                }
                            }

                            // Fila de botones secundarios
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (statusNorm in listOf("accepted", "in_progress", "aceptado", "en curso", "finished", "finalizado", "completed")) {
                                    OutlinedButton(
                                        onClick = { onNavigateToPhotos(walk.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Fotos")
                                    }
                                }

                                if (statusNorm in listOf("finished", "finalizado", "completed")) {
                                    Button(
                                        onClick = { onNavigateToReview(walk.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Review")
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No se pudo cargar la información del paseo",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
