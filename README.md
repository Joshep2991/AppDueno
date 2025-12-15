# App Dueño de Mascotas

Aplicación móvil Android para dueños de mascotas desarrollada con Jetpack Compose, ViewModels, Navigation y Retrofit.

## Características

- 🔐 **Autenticación**: Login y registro de usuarios
- 🐕 **Gestión de Mascotas**: Agregar, editar, eliminar y visualizar mascotas
- 🚶 **Paseos**: Solicitar, monitorear y calificar paseos
- 📍 **Ubicación**: Ver paseadores cercanos usando GPS
- 🗺️ **Mapas**: Seguimiento en tiempo real del recorrido del paseador
- 📸 **Fotos**: Ver fotos del paseo tomadas por el paseador
- ⭐ **Reviews**: Calificar y comentar sobre la experiencia del paseo

## Tecnologías Utilizadas

- **Jetpack Compose**: UI moderna y declarativa
- **ViewModel**: Gestión de estado y lógica de negocio
- **Navigation Component**: Navegación entre pantallas
- **Retrofit**: Cliente HTTP para consumir APIs REST
- **Coil**: Carga de imágenes
- **Google Maps Compose**: Visualización de mapas
- **DataStore**: Almacenamiento local de preferencias
- **Coroutines**: Programación asíncrona
- **Material 3**: Diseño moderno de Material Design

## Configuración

### 1. URL de la API

Edita el archivo `RetrofitClient.kt` y actualiza la URL base de tu API:

```kotlin
private const val BASE_URL = "https://tu-api-url.com/api/"
```

### 2. Google Maps API Key

Para usar Google Maps, necesitas una API Key:

1. Ve a [Google Cloud Console](https://console.cloud.google.com/)
2. Crea un nuevo proyecto o selecciona uno existente
3. Habilita "Maps SDK for Android"
4. Crea una API Key
5. Edita `AndroidManifest.xml` y reemplaza `YOUR_GOOGLE_MAPS_API_KEY_HERE` con tu API Key

### 3. Permisos

La aplicación requiere los siguientes permisos (ya configurados):
- `INTERNET`: Para comunicarse con la API
- `ACCESS_FINE_LOCATION`: Para obtener la ubicación precisa
- `ACCESS_COARSE_LOCATION`: Para obtener la ubicación aproximada

## Estructura del Proyecto

```
app/src/main/java/com/example/appdueno/
├── data/
│   ├── api/
│   │   ├── ApiService.kt           # Definición de endpoints
│   │   └── RetrofitClient.kt       # Configuración de Retrofit
│   ├── model/                      # Modelos de datos
│   ├── preferences/
│   │   └── PreferencesManager.kt   # Gestión de preferencias
│   └── repository/                 # Repositorios para acceso a datos
├── navigation/
│   ├── Screen.kt                   # Definición de rutas
│   └── AppNavigation.kt            # Configuración de navegación
├── ui/
│   ├── screens/                    # Pantallas de la aplicación
│   ├── theme/                      # Tema de la aplicación
│   └── viewmodel/                  # ViewModels
└── MainActivity.kt                 # Actividad principal
```

## Pantallas de la Aplicación

### Autenticación
- **Login**: Inicio de sesión con email y contraseña
- **Register**: Registro de nuevos usuarios

### Principal
- **Home**: Pantalla de inicio con acceso a mascotas y paseos
- **My Pets**: Lista de mascotas del usuario
- **Add/Edit Pet**: Formulario para agregar o editar mascotas

### Paseos
- **Walks**: Lista de paseos actuales e historial
- **Walk Detail**: Detalle del paseo con mapa de recorrido
- **Nearby Walkers**: Lista de paseadores cercanos disponibles
- **Walker Detail**: Información detallada del paseador
- **Create Walk**: Formulario para solicitar un nuevo paseo
- **Walk Photos**: Galería de fotos del paseo
- **Review Walk**: Formulario para calificar el paseo

## Endpoints de la API

La aplicación consume los siguientes endpoints:

### Autenticación
- `POST /auth/clientlogin` - Iniciar sesión
- `POST /auth/clientregister` - Registrar usuario
- `GET /me` - Obtener usuario actual

### Mascotas
- `GET /pets` - Listar mascotas
- `POST /pets` - Crear mascota
- `PUT /pets/{id}` - Actualizar mascota
- `DELETE /pets/{id}` - Eliminar mascota
- `POST /pets/{id}/photo` - Subir foto de mascota

### Paseadores
- `POST /walkers/nearby` - Obtener paseadores cercanos
- `GET /walkers/{id}` - Obtener información del paseador

### Paseos
- `GET /walks` - Listar paseos
- `GET /walks/{id}` - Obtener detalle del paseo
- `POST /walks` - Crear paseo
- `GET /walks/{id}/photos` - Obtener fotos del paseo
- `POST /walks/{id}/review` - Enviar calificación del paseo

## Estados de Paseos

Los paseos pasan por los siguientes estados:

1. **Pendiente**: Paseo solicitado, esperando aceptación del paseador
2. **Aceptado**: Paseador ha aceptado el paseo
3. **Rechazado**: Paseador ha rechazado el paseo
4. **En curso**: Paseo está en progreso
5. **Finalizado**: Paseo completado

## Compilación

```bash
# Compilar en modo debug
./gradlew assembleDebug

# Compilar en modo release
./gradlew assembleRelease

# Instalar en dispositivo
./gradlew installDebug
```

## Requisitos

- Android Studio Hedgehog o superior
- SDK mínimo: Android 11 (API 30)
- SDK objetivo: Android 14 (API 36)
- Kotlin 2.0.21
- Gradle 8.13.1

## Notas Importantes

1. **Token de Autenticación**: El token se guarda localmente usando DataStore y se envía automáticamente en todas las peticiones mediante un interceptor de OkHttp.

2. **Ubicación**: Para obtener paseadores cercanos, la app solicita permisos de ubicación en tiempo de ejecución.

3. **Mapas**: El mapa muestra el recorrido del paseador mediante una polyline y marcadores para el inicio y posición actual.

4. **Imágenes**: Las fotos de mascotas y paseadores se cargan usando Coil con soporte para cache y placeholders.

## Autor

Desarrollado para el proyecto final de Desarrollo de Aplicaciones Móviles I

