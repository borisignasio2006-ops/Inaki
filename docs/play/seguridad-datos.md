# Formulario "Seguridad de los datos" de Google Play Console - Inaki

Esta guía detalla las respuestas correctas para completar el formulario de **Seguridad de los datos** en Google Play Console, basándose en la implementación real del código fuente de la aplicación.

| Pregunta del Formulario | Respuesta para Inaki | Justificación / Archivo de Código de Referencia |
| :--- | :--- | :--- |
| **1. ¿La app recopila o comparte algún tipo de datos de usuario?** | **Sí** | La app recopila datos de cuenta, perfil, anuncios y preferencias. |
| **2. ¿Los datos se cifran en tránsito?** | **Sí** | Todas las comunicaciones con Firebase Auth, Vertex AI y OpenRouteService se realizan sobre HTTPS/TLS (`AutenticacionFirebase.kt`, `OrsRepositorio.kt`, `BuscadorIARepositorio.kt`). |
| **3. ¿Ofreces a los usuarios un mecanismo para solicitar la eliminación de sus datos?** | **Sí** | Implementado en la UI de perfil y gestionado mediante transacción local Room + baja en Firebase (`PerfilScreen.kt`, `SesionViewModel.kt`, `UsuarioDao.kt`). |
| **4. Datos de ubicación (Ubicación aproximada o exacta)** | **Recopila** (Opcional para el usuario al publicar anuncios o calcular isócronas) | Coordenadas de latitud y longitud de inmuebles y consultas de isócronas (`OrsRepositorio.kt`, `InmuebleEntity.kt`). |
| **5. Información personal (Nombre, Correo electrónico, Teléfono)** | **Recopila** (Obligatorio para el registro y gestión de cuenta) | Nombre, correo y teléfono del usuario (`UsuarioEntity.kt`, `AutenticacionFirebase.kt`). |
| **6. Fotos y videos (Fotos de inmuebles, evidencias de verificación)** | **Recopila** (Opcional según uso) | Fotos de propiedades cargadas en anuncios y comprobantes de identidad para verificación (`FotoEntity.kt`, `VerificacionEntity.kt`). |
| **7. Actividad en la app (Historial de búsqueda, favoritos, alertas)** | **Recopila** | Búsquedas guardadas, inmuebles favoritos y alertas configuradas (`HistorialBusquedaEntity.kt`, `FavoritoEntity.kt`, `AlertaBusquedaEntity.kt`). |
| **8. Mensajes / Consultas (Mensajes entre usuarios o con anunciantes)** | **Recopila** | Consultas inmobiliarias enviadas y recibidas (`ConsultaEntity.kt`). |
| **9. ¿Se comparten estos datos con terceros?** | **Sí** | - **Firebase Authentication:** Correo/contraseña para autenticación.<br>- **Google Vertex AI (Gemini):** Consultas de texto para búsqueda IA.<br>- **OpenRouteService:** Coordenadas para cálculo de rutas/isócronas y POIs. |
| **10. Finalidad de los datos** | Funcionalidad de la app, gestión de cuenta, personalización y comunicación. | - |
