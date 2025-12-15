# Actualización: Uso de `locations` en lugar de `route`

## 🔄 Cambios Realizados

Se ha actualizado la aplicación para usar el campo correcto `locations` del endpoint `/walks/{id}` de la API real, en lugar del campo `route` que se usaba anteriormente.

## 📋 Estructura de la API

### Endpoint: `GET /walks/{id}`

**Response incluye:**
```json
{
    "id": 13,
    "status": "finished",
    "locations": [
        {
            "id": 104,
            "walk_id": 13,
            "lat": "-17.7690539",
            "lng": "-63.1860299",
            "recorded_at": "2025-12-10 15:43:51"
        }
    ],
    "photos": [...],
    "review": null,
    "address": {...},
    "pet": {...},
    "walker": {...}
}
```

## 🛠️ Archivos Modificados

### 1. `Walk.kt` - Modelo de Datos

**Cambios:**
- ✅ Agregado campo `locations: List<WalkLocation>?`
- ✅ Agregado campo `photos: List<WalkPhoto>?` (ya incluido en la respuesta)
- ✅ Agregado campo `review: WalkReview?`
- ✅ Agregado campo `address: Address?`
- ✅ Creado modelo `WalkLocation` con campos: `id`, `walk_id`, `lat`, `lng`, `recorded_at`
- ✅ Creado modelo `WalkReview` con campos: `id`, `walk_id`, `rating`, `comment`
- ✅ Deprecado `RoutePoint` (mantenido por compatibilidad)

**Antes:**
```kotlin
data class Walk(
    ...
    val route: List<RoutePoint>?
)

data class RoutePoint(
    val latitude: String,
    val longitude: String,
    val recordedAt: String
)
```

**Ahora:**
```kotlin
data class Walk(
    ...
    val locations: List<WalkLocation>?,
    val photos: List<WalkPhoto>?,
    val review: WalkReview?,
    val address: Address?
)

data class WalkLocation(
    val id: Int,
    val walkId: Int,
    val lat: String,
    val lng: String,
    val recordedAt: String
)
```

### 2. `WalkRouteScreen.kt` - Pantalla del Mapa

**Cambios:**
- ✅ Actualizado para leer `walk.locations` en lugar de `walk.route`
- ✅ Cambio en el mapeo: `it.lat` y `it.lng` en lugar de `it.latitude` y `it.longitude`

**Antes:**
```kotlin
val hasRoute = !walk.route.isNullOrEmpty()
val points = walk.route.mapNotNull {
    try {
        val lat = it.latitude.toDouble()
        val lng = it.longitude.toDouble()
        LatLng(lat, lng)
    } catch (e: Exception) {
        null
    }
}
```

**Ahora:**
```kotlin
val hasRoute = !walk.locations.isNullOrEmpty()
val points = walk.locations.mapNotNull {
    try {
        val lat = it.lat.toDouble()
        val lng = it.lng.toDouble()
        LatLng(lat, lng)
    } catch (e: Exception) {
        null
    }
}
```

### 3. `WalkViewModel.kt` - ViewModel

**Cambios:**
- ✅ Actualizado el polling para contar `walk.locations.size` en lugar de `walk.route.size`

**Antes:**
```kotlin
val previousRouteSize = _uiState.value.selectedWalk?.route?.size ?: 0
val newRouteSize = walk.route?.size ?: 0
```

**Ahora:**
```kotlin
val previousRouteSize = _uiState.value.selectedWalk?.locations?.size ?: 0
val newRouteSize = walk.locations?.size ?: 0
```

## ✅ Funcionalidad

Todo sigue funcionando igual que antes, pero ahora usa los datos correctos de la API:

1. **Ver Recorrido en Mapa**
   - Lee el campo `locations` del paseo
   - Convierte cada ubicación (`lat`, `lng`) a coordenadas LatLng
   - Dibuja la línea del recorrido en el mapa

2. **Actualización en Tiempo Real**
   - El polling sigue funcionando cada 60 segundos
   - Detecta cuando hay nuevas ubicaciones en `locations`
   - Actualiza el mapa automáticamente

3. **Información Mostrada**
   - Número de puntos GPS (locations.size)
   - Hora de cada ubicación (`recorded_at`)
   - Marcadores de inicio y posición actual

## 🎯 Compatibilidad

**Campos de la API ahora soportados:**
- ✅ `locations` - Coordenadas del recorrido (lat, lng)
- ✅ `photos` - Fotos del paseo
- ✅ `review` - Review del cliente (si existe)
- ✅ `address` - Dirección del paseo

**Retrocompatibilidad:**
- ⚠️ `RoutePoint` marcado como @Deprecated pero mantenido
- ✅ Todo el código viejo que use `route` necesitará actualizarse

## 🧪 Testing

Para verificar que funciona correctamente:

1. Ejecuta la app
2. Ve a "Mis Paseos"
3. Selecciona un paseo (preferiblemente uno con estado "finished")
4. Presiona "Ver Recorrido en Mapa"
5. Verifica que:
   - Se muestra el mapa con la línea azul
   - Los puntos están correctamente ubicados
   - El contador muestra el número correcto de ubicaciones
   - Los marcadores de inicio y fin están en las posiciones correctas

**Logs para verificar:**
```powershell
adb logcat -s WalkRouteScreen WalkViewModel WalkRepository
```

Busca logs como:
- `"Loaded X locations for walk Y"`
- `"Route updated: 5 -> 8 points"`
- `"Parsing location: lat=-17.7690539, lng=-63.1860299"`

## 📊 Ejemplo de Datos

**API Response de `/walks/13`:**
- ID: 13
- Status: finished
- Locations: 1 punto GPS
  - ID: 104
  - Lat: "-17.7690539"
  - Lng: "-63.1860299"
  - Recorded at: "2025-12-10 15:43:51"

**En el Mapa:**
- Marcador inicio: Coordenada del primer punto en `locations`
- Marcador fin: Coordenada del último punto en `locations`
- Línea azul: Conecta todos los puntos de `locations`

## ⚡ Nota Importante

**Diferencias de campos:**
- ✅ API usa: `lat` y `lng` (nombres cortos)
- ❌ Código viejo usaba: `latitude` y `longitude` (nombres largos)

Esta actualización alinea completamente el modelo de datos con la API real, asegurando que el recorrido se muestre correctamente en el mapa.

