# Moderación y Contenido Generado por Usuarios (UGC) - Inaki

De acuerdo con las políticas de Google Play Store sobre contenido generado por usuarios (UGC - User Generated Content), las aplicaciones que permiten a los usuarios publicar contenido (como anuncios inmobiliarios, descripciones o consultas) deben implementar mecanismos estrictos de filtrado, reporte y moderación.

## 1. Mecanismos implementados en Inaki

La aplicación cuenta con las siguientes herramientas técnicas ya desarrolladas en el código fuente:

* **Sistema de Denuncias / Reportes (`Reporte.kt`, `ReporteDao.kt`, `ServicioReportes.kt`):**
  - Los usuarios pueden denunciar cualquier anuncio activo especificando un motivo formal (Fraude, Información falsa, Duplicado, Contenido inapropiado, Ya no disponible, Otro) y una descripción detallada.
  - Los reportes se almacenan en la base de datos local y se sincronizan para su revisión administrativa.

* **Panel de Moderación y Resolución Administrativa (`AdminModeracionScreen.kt`, `AdminReportesScreen.kt`, `ServicioModeracion.kt`):**
  - Los administradores de la plataforma disponen de un panel dedicado (`AdminViewModel`) para revisar los reportes recibidos y moderar los anuncios (pueden aprobarlos, rechazarlos o cerrarlos cambiando su estado a `Cerrado` o `Publicado`).

* **Verificación de Anunciantes (`Verificacion.kt`, `ServicioVerificacion.kt`):**
  - Los anunciantes pueden solicitar la verificación de su identidad subiendo evidencias, lo que reduce drásticamente el riesgo de cuentas falsas o estafas inmobiliarias.

---

## 2. Puntos críticos a revisar o completar (Recomendaciones para Google Play)

Aunque la arquitectura técnica incluye modelos de reporte y moderación, para cumplir al 100% con los estándares de Google Play Console se recomienda verificar lo siguiente antes del lanzamiento:

1. **Visibilidad del botón de reporte en la UI del detalle:**
   - Asegurarse de que en la pantalla de detalle de cada anuncio (`DetalleAnuncioScreen.kt`) el botón de "Reportar" sea fácilmente visible y accesible para cualquier usuario buscador sin requerir fricciones excesivas.
2. **Términos y Condiciones / Política de Conducta:**
   - Publicar en la web de soporte y enlazar desde la app las normas comunitarias que prohíben estrictamente la publicación de inmuebles fraudulentos, discriminatorios o engañosos.
3. **Compromiso de respuesta rápida (SLA):**
   - Google Play exige que los reportes de contenido abusivo u ofensivo sean atendidos y resueltos por el equipo de moderación en un plazo máximo de **24 horas**. Es necesario contar con personal dedicado a revisar la bandeja de reportes del administrador regularmente.
