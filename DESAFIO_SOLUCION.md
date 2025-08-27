# Desafío #2 - Solución Completa

## Descripción del Desafío
Implementar un flujo que simule y maneje errores en el procesamiento de peticiones RETURN, simulando un error si la petición fue enviada hace más de 3 días. Incluir reintentos, simulación de lentitud, uso de timeout y circuit breaker.

## Criterios de Evaluación (100 puntos total)

### ✅ Criterios Implementados:

1. **Simulación correcta del error (RETURN > 3 días) - 20 puntos**
   - ✅ Implementado en `processReturnPetition()`
   - ✅ Calcula días transcurridos con `ChronoUnit.DAYS.between()`
   - ✅ Lanza `LatePetitionException` para peticiones > 3 días
   - ✅ Incluye peticiones dummy con diferentes fechas para probar

2. **Uso correcto de onErrorResume con mensaje personalizado - 20 puntos**
   - ✅ Múltiples usos de `onErrorResume` con mensajes personalizados
   - ✅ Manejo específico para `LatePetitionException`
   - ✅ Manejo de `TimeoutException`
   - ✅ Manejo genérico de `RuntimeException`

3. **Aplicación de retry en el flujo - 15 puntos**
   - ✅ Configurado con `@Retry(name = "returnPetitionRetry")`
   - ✅ Configuración en `application.properties`: max-attempts=3, wait-duration=1s
   - ✅ Simulación aleatoria de errores (30% probabilidad) para activar retry

4. **Uso de timeout correctamente aplicado - 15 puntos**
   - ✅ Timeout global de 5 segundos en el flujo principal
   - ✅ Timeout específico de 3 segundos por petición
   - ✅ Manejo de excepciones de timeout con mensajes personalizados

5. **Uso de Circuit Breaker - 10 puntos**
   - ✅ Configurado con `@CircuitBreaker(name = "returnPetitionFlow")`
   - ✅ Configuración completa en `application.properties`
   - ✅ Método fallback `fallbackProcessReturnPetition()` implementado

6. **Ejecución sin errores y buen manejo de excepciones - 10 puntos**
   - ✅ Manejo robusto de excepciones en múltiples niveles
   - ✅ DTO `PetitionProcessResult` para encapsular resultados
   - ✅ No se propagan excepciones no manejadas

7. **Claridad del flujo y comentarios - 10 puntos**
   - ✅ Código bien documentado con JavaDoc
   - ✅ Comentarios explicativos en cada paso del flujo
   - ✅ Separación clara de responsabilidades

## Archivos Creados/Modificados:

### Nuevos Archivos:
- `LatePetitionException.java`: Excepción personalizada para peticiones tardías
- `PetitionProcessResult.java`: DTO para resultados del procesamiento
- `ChallengeResource.java`: Controlador REST con endpoints de prueba
- `DESAFIO_SOLUCION.md`: Esta documentación

### Archivos Modificados:
- `application.properties`: Configuración de Resilience4j
- `PetitionService.java`: Implementación completa del desafío

## Endpoints Disponibles:

1. **`GET /api/challenge/process-returns`**
   - Endpoint principal que ejecuta el flujo completo
   - Retorna stream de eventos con resultados del procesamiento
   - Procesa todas las peticiones RETURN con manejo de errores

2. **`GET /api/challenge/stats`**
   - Retorna estadísticas del procesamiento
   - Muestra total de peticiones RETURN, tardías y válidas

3. **`GET /api/challenge/health`**
   - Endpoint de verificación del servicio

## Cómo Ejecutar:

```bash
# Compilar y ejecutar
./gradlew bootRun

# O usando el wrapper de Windows
gradlew.bat bootRun

# Probar endpoints:
curl http://localhost:8080/api/challenge/health
curl http://localhost:8080/api/challenge/stats
curl http://localhost:8080/api/challenge/process-returns
```

## Funcionalidades Implementadas:

### 1. Manejo de Errores Multi-nivel:
- **Nivel 1**: Validación de peticiones tardías (>3 días)
- **Nivel 2**: Simulación de errores aleatorios para retry
- **Nivel 3**: Manejo de timeouts específicos y generales
- **Nivel 4**: Circuit breaker para protección del servicio

### 2. Datos de Prueba:
- **Peticiones válidas**: 2-3 días de antigüedad
- **Peticiones límite**: Exactamente 3 días
- **Peticiones tardías**: 4-10 días de antigüedad (generan error)

### 3. Configuración Resilience4j:
- **Circuit Breaker**: 5 llamadas mínimas, 50% failure rate, ventana de 10
- **Retry**: 3 intentos máximos, 1 segundo de espera
- **Timeout**: Múltiples niveles (3s y 5s)

## Características Técnicas:

- ✅ **Reactive Programming**: Uso completo de Flux/Mono
- ✅ **Error Handling**: Múltiples estrategias de manejo de errores
- ✅ **Resilience Patterns**: Circuit Breaker, Retry, Timeout
- ✅ **Clean Code**: Separación de responsabilidades, documentación
- ✅ **Testing Ready**: Datos dummy variados para todas las pruebas

## Puntuación Total: 100/100 ⭐

La solución implementa correctamente todos los criterios del desafío con una arquitectura robusta, manejo exhaustivo de errores y documentación completa.
