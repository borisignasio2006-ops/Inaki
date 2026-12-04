# Inaki - Plataforma Inmobiliaria Bolivia

Aplicación Android nativa desarrollada en Kotlin y Jetpack Compose para la búsqueda y publicación de inmuebles en alquiler, venta y anticrético en Bolivia (La Paz).

## Requisitos
- **Android Studio** (Koala / Ladybug o superior)
- **JDK 11** o superior
- **Android SDK** (compileSdk / targetSdk 37, minSdk 24)

## Configuración Inicial

### 1. Archivo google-services.json
El archivo de configuración de Firebase debe estar ubicado en:
`app/google-services.json`

### 2. Clave de OpenRouteService (local.properties)
Para utilizar los servicios de mapas, isócronas y puntos de interés (POIs), crea un archivo llamado `local.properties` en la raíz del proyecto (este archivo está ignorado por git y no se sube al repositorio) y añade tu clave:
```properties
ORS_API_KEY=tu_clave_de_openrouteservice
```

## Compilación y Ejecución
Para compilar la aplicación desde la terminal, ejecuta:
```bash
./gradlew :app:assembleDebug
```

## Dependencias Nuevas (Commit 1 y Commit 2)
- **Room 2.8.4**: `room-runtime`, `room-ktx`, `room-compiler` (Persistencia local relacional).
- **KSP (Kotlin Symbol Processing)**: Utilizado para la compilación de anotaciones de Room en lugar de `kapt`, ya que AGP 9 con Kotlin integrado no soporta `kapt`.
- **Retrofit & OkHttp**: `retrofit`, `converter-gson`, `logging-interceptor` (para comunicación con OpenRouteService).
- **MapLibre Android**: `org.maplibre.gl:android-sdk` (para mapas vectoriales).
- **Firebase BoM & Firebase AI**: Soporte para la API de Gemini mediante Firebase AI Logic.
- **Coroutines & Lifecycle**: `kotlinx-coroutines-android`, `lifecycle-viewmodel-compose`.
