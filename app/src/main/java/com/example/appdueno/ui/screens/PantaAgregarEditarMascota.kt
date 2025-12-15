package com.example.appdueno.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.example.appdueno.ui.viewmodel.PetViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPetScreen(
    petViewModel: PetViewModel,
    petId: Int?,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    // displayImageUri: lo que mostramos (puede ser https:// o content://)
    var displayImageUri by remember { mutableStateOf<Uri?>(null) }
    // uploadImageUri: solo URIs locales (content://) seleccionadas para upload
    var uploadImageUri by remember { mutableStateOf<Uri?>(null) }

    val uiState by petViewModel.uiState.collectAsStateWithLifecycle()
    val isEditing = petId != null && petId > 0
    val context = LocalContext.current

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        // cuando el usuario selecciona una imagen, guardamos ambas referencias
        displayImageUri = uri
        uploadImageUri = uri
    }

    LaunchedEffect(petId) {
        if (isEditing) {
            petViewModel.loadPets()
        }
    }

    LaunchedEffect(uiState.pets) {
        if (isEditing && uiState.pets.isNotEmpty()) {
            uiState.pets.find { it.id == petId }?.let { pet ->
                name = pet.name ?: ""
                type = pet.type ?: ""
                notes = pet.notes ?: ""
                // muestra la imagen actual (url de red), NO la marcamos como uploadImageUri
                displayImageUri = pet.photoUrl?.toUri()
                uploadImageUri = null
            }
        }
    }

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            petViewModel.clearSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar Mascota" else "Agregar Mascota") },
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
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                label = { Text("Tipo: (Perro o Gato)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notas") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                minLines = 3,
                maxLines = 5,
                enabled = !uiState.isLoading
            )

            // Selector de imagen
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (displayImageUri != null) {
                    val painter = rememberAsyncImagePainter(displayImageUri)
                    Image(
                        painter = painter,
                        contentDescription = "Imagen mascota",
                        modifier = Modifier
                            .fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    IconButton(onClick = { pickImageLauncher.launch("image/*") }) {
                        Icon(Icons.Default.Add, contentDescription = "Seleccionar imagen")
                    }
                }
            }

            // Debug: mostrar uploadImageUri (si seleccionó una imagen local para subir)
            uploadImageUri?.let { uri ->
                Text(text = "Upload URI: $uri", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.error != null) {
                Text(
                    text = uiState.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = {
                    if (name.isNotBlank() && type.isNotBlank()) {
                        // convertir uri a MultipartBody.Part si existe
                        val part = uploadImageUri?.let { uri ->
                            uriToMultipart(context, uri)
                        }

                        // LOG: depuración sobre la uri y el part
                        Log.i("AddEditPetScreen", "onSave click: uploadImageUri=$uploadImageUri partIsNull=${part==null}")

                        if (isEditing) {
                            petViewModel.updatePet(petId!!, name, type, notes.ifBlank { null }, part)
                        } else {
                            petViewModel.createPet(name, type, notes.ifBlank { null }, part)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && name.isNotBlank() && type.isNotBlank()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditing) "Actualizar" else "Guardar")
                }
            }
        }
    }
}

private fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part? {
    return try {
        // obtener mimeType y nombre de archivo
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/*"
        var fileName = "upload"
        contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) fileName = cursor.getString(idx)
            }
        }
        // crear temp file con extensión si existe
        val ext = mimeType.substringAfterLast('/', "jpg")
        val tempFile = File.createTempFile("upload", ".${ext}")
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            tempFile.outputStream().use { output ->
                inputStream.copyTo(output)
            }
        }
        // Logging de depuración
        Log.i("AddEditPetScreen", "uriToMultipart: mimeType=$mimeType fileName=$fileName tempPath=${tempFile.absolutePath} size=${tempFile.length()}")
        val requestFile = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
        MultipartBody.Part.createFormData("photo", fileName, requestFile)
    } catch (e: Exception) {
        Log.e("AddEditPetScreen", "Error preparando imagen para upload: ${e.message}", e)
        null
    }
}
