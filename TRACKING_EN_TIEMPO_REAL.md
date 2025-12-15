# Tracking en Tiempo Real - Documentación

## Funcionalidad Implementada

Se ha implementado la funcionalidad de tracking en tiempo real del recorrido del paseador durante un paseo activo.

### ¿Cómo funciona?

1. **Polling Automático**: Cuando entras a los detalles de un paseo que está en estado "accepted" o "in_progress", la app automáticamente comienza a actualizar la información cada 60 segundos.

2. **Actualización del Recorrido**: Cada minuto, la app hace un GET a `/walks/{id}` para obtener los nuevos puntos del recorrido que el paseador ha enviado.

3. **Visualización en Mapa**: El mapa muestra:
   - Una línea azul (Polyline) que conecta todos los puntos del recorrido
   - Un marcador "Inicio" en el primer punto
   - Un marcador "Posición actual" en el último punto
   - Número total de puntos del recorrido
   - Indicador visual cuando se está actualizando

### Estados que activan el tracking

El polling automático se activa cuando el paseo está en uno de estos estados:
- `accepted` / `aceptado`
- `in_progress` / `en curso`

El polling se detiene automáticamente cuando:
- El paseo cambia a estado "finished" / "finalizado"
- Sales de la pantalla de detalles del paseo
- La app se cierra o se destruye el ViewModel

### Componentes modificados

#### 1. WalkViewModel.kt
- **Nuevo campo en UiState**: `isPolling: Boolean` - indica si el polling está activo
- **Nuevo método**: `startPollingWalk(walkId: Int)` - inicia el polling automático
- **Nuevo método**: `stopPollingWalk()` - detiene el polling
- **Override**: `onCleared()` - limpia el polling cuando se destruye el ViewModel

#### 2. WalkDetailScreen.kt
- **LaunchedEffect**: Detecta cambios en el estado del paseo y activa/desactiva el polling
- **DisposableEffect**: Limpia el polling al salir de la pantalla
- **UI mejorada**: 
  - Muestra número de puntos del recorrido
  - Indicador visual "📍 Actualizando ubicación cada minuto"
  - Badge flotante en el mapa mostrando "Actualizando..."

### Logs para debugging

Se agregaron logs detallados para facilitar el debugging:

```bash
# Para ver los logs del tracking en tiempo real:
adb logcat -s WalkViewModel WalkDetailScreen WalkRepository
```

Los logs incluyen:
- Cuándo se inicia/detiene el polling
- Actualización de puntos del recorrido (ej: "Route updated: 5 -> 8 points")
- Cambios de estado del paseo
- Errores en las peticiones (sin interrumpir la experiencia del usuario)

### Ejemplo de flujo

1. Usuario entra a "Mis Paseos" → selecciona un paseo "En curso"
2. Se abre WalkDetailScreen
3. Se carga la información inicial del paseo
4. Se detecta que está "in_progress" → se inicia polling
5. Cada 60 segundos:
   - Se hace GET a `/walks/{id}`
   - Se actualiza el `selectedWalk` en el estado
   - El mapa se redibuja automáticamente con los nuevos puntos
   - Se muestra el número actualizado de puntos
6. Cuando el paseador finaliza el paseo:
   - El estado cambia a "finished"
   - El polling se detiene automáticamente
   - El mapa queda con el recorrido completo

### Consideraciones de Rendimiento

- **Intervalo de 60 segundos**: Balance entre actualización frecuente y consumo de batería/datos
- **Coroutines**: Todo el polling se ejecuta en background threads (Dispatchers.IO)
- **Cancelación automática**: El polling se cancela cuando ya no es necesario
- **Sin bloqueo de UI**: Los errores en las actualizaciones no interrumpen la experiencia del usuario

### Mejoras futuras sugeridas

1. **Intervalo configurable**: Permitir al usuario elegir cada cuánto actualizar (30s, 60s, 120s)
2. **Notificaciones**: Notificar cuando el paseador inicia/finaliza el paseo
3. **Animación del marcador**: Animar la transición del marcador entre puntos
4. **Estimación de tiempo**: Mostrar tiempo estimado de llegada basado en la velocidad promedio
5. **Modo ahorro de batería**: Reducir frecuencia de actualización cuando la batería está baja

### Testing

Para probar la funcionalidad:

1. Inicia sesión en la app
2. Ve a "Mis Paseos"
3. Selecciona un paseo que esté en estado "Aceptado" o "En curso"
4. Observa el mapa y el indicador de actualización
5. El paseador debe estar enviando su ubicación al backend
6. Cada minuto verás actualizarse el número de puntos y la línea del recorrido

**Nota**: Para que funcione correctamente, el backend debe estar guardando los puntos del recorrido cuando el paseador (app del paseador) envía su ubicación.

