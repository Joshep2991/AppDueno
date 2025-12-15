package com.example.appdueno.ui.screens

import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.appdueno.ui.viewmodel.WalkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkerDetailScreen(
    walkerViewModel: WalkerViewModel,
    walkerId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToCreateWalk: (Int) -> Unit
) {
    val uiState by walkerViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(walkerId) {
        walkerViewModel.loadWalkerById(walkerId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paseador") },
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
                uiState.selectedWalker != null -> {
                    val walker = uiState.selectedWalker!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (walker.photoUrl.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Sin foto", modifier = Modifier.size(48.dp))
                            }
                        } else {
                            AsyncImage(
                                model = walker.photoUrl,
                                contentDescription = walker.name ?: "",
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = walker.name ?: "",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Mostrar rating desde extras.ratingSummary
                        walker.extras?.ratingSummary?.let { rating ->
                            Text(
                                text = "⭐ ${String.format("%.1f", rating)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Mostrar email si está disponible
                        walker.email?.let { email ->
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Costo por hora",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = walker.extras?.priceHour ?: "No especificado",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = { onNavigateToCreateWalk(walker.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Solicitar Paseo")
                        }
                    }
                }
                else -> {
                    Text(
                        text = "No se pudo cargar la información del paseador",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
