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
import com.example.appdueno.ui.viewmodel.AddressViewModel
import com.example.appdueno.ui.viewmodel.PetViewModel
import com.example.appdueno.ui.viewmodel.WalkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWalkScreen(
    walkViewModel: WalkViewModel,
    petViewModel: PetViewModel,
    addressViewModel: AddressViewModel,
    walkerId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToAddAddress: () -> Unit
) {
    var selectedPetId by remember { mutableIntStateOf(0) }
    var selectedAddressId by remember { mutableIntStateOf(0) }
    var scheduledDate by remember { mutableStateOf("") }
    var scheduledTime by remember { mutableStateOf("") }
    var durationMinutes by remember { mutableStateOf("60") }
    var notes by remember { mutableStateOf("") }

    val walkUiState by walkViewModel.uiState.collectAsStateWithLifecycle()
    val petUiState by petViewModel.uiState.collectAsStateWithLifecycle()
    val addressUiState by addressViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        petViewModel.loadPets()
        addressViewModel.loadAddresses()
    }

    // Recargar direcciones cuando el usuario regrese
    LaunchedEffect(addressUiState.success) {
        if (addressUiState.success) {
            addressViewModel.loadAddresses()
        }
    }

    LaunchedEffect(walkUiState.success) {
        if (walkUiState.success) {
            walkViewModel.clearSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitar Paseo") },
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
            // Selector de mascota
            if (petUiState.pets.isNotEmpty()) {
                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = petUiState.pets.find { it.id == selectedPetId }?.name ?: "Selecciona una mascota",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mascota") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .padding(bottom = 16.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        petUiState.pets.forEach { pet ->
                            DropdownMenuItem(
                                text = { Text(pet.name ?: "") },
                                onClick = {
                                    selectedPetId = pet.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Selector de dirección
            if (addressUiState.addresses.isNotEmpty()) {
                var expandedAddress by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandedAddress,
                    onExpandedChange = { expandedAddress = !expandedAddress }
                ) {
                    OutlinedTextField(
                        value = addressUiState.addresses.find { it.id == selectedAddressId }?.address ?: "Selecciona una dirección",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Dirección de recogida") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAddress) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .padding(bottom = 16.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedAddress,
                        onDismissRequest = { expandedAddress = false }
                    ) {
                        addressUiState.addresses.forEach { address ->
                            DropdownMenuItem(
                                text = { Text(address.address ?: "Dirección sin nombre") },
                                onClick = {
                                    selectedAddressId = address.id
                                    expandedAddress = false
                                }
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "No tienes direcciones registradas.",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(
                        onClick = onNavigateToAddAddress,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Agregar Dirección")
                    }
                }
            }

            OutlinedTextField(
                value = scheduledDate,
                onValueChange = { scheduledDate = it },
                label = { Text("Fecha (YYYY-MM-DD)") },
                placeholder = { Text("2025-12-25") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !walkUiState.isLoading
            )

            OutlinedTextField(
                value = scheduledTime,
                onValueChange = { scheduledTime = it },
                label = { Text("Hora (HH:mm)") },
                placeholder = { Text("14:30") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !walkUiState.isLoading
            )

            OutlinedTextField(
                value = durationMinutes,
                onValueChange = { durationMinutes = it },
                label = { Text("Duración (minutos)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !walkUiState.isLoading
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notas adicionales") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                minLines = 3,
                maxLines = 5,
                enabled = !walkUiState.isLoading
            )

            if (walkUiState.error != null) {
                Text(
                    text = walkUiState.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = {
                    // Limpiar y formatear la fecha y hora correctamente
                    val cleanDate = scheduledDate.trim()
                    val cleanTime = scheduledTime.trim()

                    // Validar formato de fecha (YYYY-MM-DD)
                    val dateRegex = """^\d{4}-\d{2}-\d{2}$""".toRegex()
                    if (!cleanDate.matches(dateRegex)) {
                        walkViewModel.setError("Formato de fecha incorrecto. Use YYYY-MM-DD (ej: 2025-12-06)")
                        return@Button
                    }

                    // Validar formato de hora (HH:mm o HH:mm:ss)
                    val timeRegex = """^\d{1,2}:\d{2}(:\d{2})?$""".toRegex()
                    if (!cleanTime.matches(timeRegex)) {
                        walkViewModel.setError("Formato de hora incorrecto. Use HH:mm (ej: 14:30)")
                        return@Button
                    }

                    // Asegurar formato HH:mm:ss (agregar :00 si solo tiene HH:mm)
                    val formattedTime = if (cleanTime.count { it == ':' } == 1) {
                        "$cleanTime:00"
                    } else {
                        cleanTime
                    }

                    val scheduledAt = "$cleanDate $formattedTime"
                    val duration = durationMinutes.toIntOrNull() ?: 60

                    walkViewModel.createWalk(
                        walkerId = walkerId,
                        petId = selectedPetId,
                        scheduledAt = scheduledAt,
                        durationMinutes = duration,
                        userAddressId = selectedAddressId,
                        notes = notes.ifBlank { null }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !walkUiState.isLoading &&
                    selectedPetId > 0 &&
                    selectedAddressId > 0 &&
                    scheduledDate.isNotBlank() &&
                    scheduledTime.isNotBlank()
            ) {
                if (walkUiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Solicitar Paseo")
                }
            }
        }
    }
}
