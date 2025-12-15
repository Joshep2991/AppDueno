package com.example.appdueno.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.appdueno.ui.viewmodel.WalkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkPhotosScreen(
    walkViewModel: WalkViewModel,
    walkId: Int,
    onNavigateBack: () -> Unit
) {
    val uiState by walkViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(walkId) {
        android.util.Log.d("WalkPhotosScreen", "Loading photos for walk $walkId")
        walkViewModel.loadWalkPhotos(walkId)
    }

    LaunchedEffect(uiState.walkPhotos) {
        android.util.Log.d("WalkPhotosScreen", "UI received ${uiState.walkPhotos.size} photos")
        uiState.walkPhotos.forEach { photo ->
            android.util.Log.d("WalkPhotosScreen", "Photo ${photo.id}: URL='${photo.photoUrl}'")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fotos del Paseo") },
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
                    android.util.Log.d("WalkPhotosScreen", "Loading...")
                }
                uiState.walkPhotos.isEmpty() -> {
                    Text(
                        text = "No hay fotos disponibles",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    android.util.Log.d("WalkPhotosScreen", "No photos to display")
                }
                else -> {
                    android.util.Log.d("WalkPhotosScreen", "Displaying ${uiState.walkPhotos.size} photos in grid")
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.walkPhotos) { photo ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                            ) {
                                val imageUrl = photo.photoUrl?.takeIf { it != "null" && it.isNotBlank() }

                                if (imageUrl == null) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Sin foto", style = MaterialTheme.typography.bodySmall)
                                            Text("ID: ${photo.id}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    android.util.Log.w("WalkPhotosScreen", "Photo ${photo.id} has no valid URL")
                                } else {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Foto del paseo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        onError = { error ->
                                            android.util.Log.e("WalkPhotosScreen", "Error loading image $imageUrl: ${error.result.throwable.message}")
                                        },
                                        onSuccess = {
                                            android.util.Log.d("WalkPhotosScreen", "Successfully loaded: $imageUrl")
                                        }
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
