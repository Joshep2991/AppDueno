package com.example.appdueno.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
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
import com.example.appdueno.data.model.Walk
import com.example.appdueno.ui.viewmodel.WalkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalksScreen(
    walkViewModel: WalkViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToWalkDetail: (Int) -> Unit,
    onNavigateToNearbyWalkers: () -> Unit
) {
    val uiState by walkViewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        walkViewModel.loadWalks()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paseos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToNearbyWalkers) {
                Icon(Icons.Default.Add, "Nuevo paseo")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Actuales") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Historial") }
                )
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    val walks = if (selectedTab == 0) uiState.currentWalks else uiState.historyWalks

                    if (walks.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selectedTab == 0) "No hay paseos actuales" else "No hay historial de paseos",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(walks) { walk ->
                                WalkItem(
                                    walk = walk,
                                    onClick = { onNavigateToWalkDetail(walk.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalkItem(
    walk: Walk,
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
            if (walk.pet?.photoUrl.isNullOrBlank()) {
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
                    model = walk.pet?.photoUrl,
                    contentDescription = walk.pet?.name ?: "",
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
                    text = walk.pet?.name ?: "Mascota",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Paseador: ${walk.walker?.name ?: "N/A"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = walk.scheduledAt ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${walk.durationMinutes} minutos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StatusChip(status = walk.status)
        }
    }
}

@Composable
fun StatusChip(status: String) {
    // Traducir estados de inglés a español
    val statusText = when (status.lowercase()) {
        "pending" -> "Pendiente"
        "accepted" -> "Aceptado"
        "in_progress" -> "En curso"
        "completed", "finished" -> "Finalizado"
        "rejected" -> "Rechazado"
        else -> status
    }

    val color = when (status.lowercase()) {
        "pending" -> MaterialTheme.colorScheme.tertiary
        "accepted" -> MaterialTheme.colorScheme.primary
        "in_progress" -> MaterialTheme.colorScheme.secondary
        "completed", "finished" -> MaterialTheme.colorScheme.surfaceVariant
        "rejected" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = statusText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}
