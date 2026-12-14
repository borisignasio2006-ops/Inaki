# Reglas de ofuscación y conservación para R8 / ProGuard

# Mantener firmas genéricas y anotaciones para Retrofit, Gson y Room
-keepattributes Signature
-keepattributes *Annotation*

# Conservar DTOs y clases deserializadas por reflexión con Gson o JSON de Gemini (OpenRouteService, IA)
-keep class com.example.inaki.data.remote.** { *; }
-keepclassmembers class com.example.inaki.data.remote.** { *; }

# Conservar los enums del dominio utilizados en la deserialización e interpretación de búsquedas
-keep class com.example.inaki.dominio.enums.** { *; }
-keepclassmembers class com.example.inaki.dominio.enums.** { *; }
