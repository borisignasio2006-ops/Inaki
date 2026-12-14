# Guía de Respuestas para Formularios de Google Play Console - Inaki

Este documento recopila las respuestas recomendadas para rellenar los diferentes cuestionarios obligatorios en Google Play Console durante el proceso de publicación de la app **Inaki**.

---

## 1. Declaración sobre Anuncios (Ads)
* **Pregunta:** ¿Tu app contiene anuncios?
* **Respuesta recomendada:** **No**
* *Justificación:* Inaki es una plataforma inmobiliaria basada en suscripciones de anunciantes y planes (Gratis, Básico, Profesional) gestionados mediante pasarelas de pago y planes internos, sin redes de anuncios publicitarios de terceros (como AdMob).

## 2. Público Objetivo (Target Audience)
* **Pregunta:** Selecciona los grupos de edad objetivo para tu app.
* **Respuesta recomendada:** **18 años o más** (o 13+ según legislación local, pero 18+ es el estándar recomendado para transacciones inmobiliarias, contratos de alquiler, venta y anticrético).
* **Justificación:** La aplicación trata sobre contratos de bienes raíces (alquileres, compraventas y anticréticos), los cuales requieren capacidad legal para contratar. La app no está dirigida específicamente a niños menores de 18 años.

## 3. Clasificación de Contenido IARC (Cuestionario de Edad)
Durante el cuestionario de clasificación de contenido IARC, responde de la siguiente manera según las características reales de Inaki:
* **¿Contiene violencia?** No.
* **¿Contiene contenido sexual o desnudez?** No.
* **¿Contiene lenguaje ofensivo o blasfemias?** No (moderado por el sistema de reportes).
* **¿Contiene sustancias controladas, alcohol o tabaco?** No.
* **¿Permite a los usuarios interactuar o intercambiar contenido con otros usuarios (UGC)?** **Sí** (permite enviar consultas, mensajería básica o publicar anuncios inmobiliarios).
* **¿Comparte la ubicación física del usuario con otros usuarios?** **No** (solo muestra la ubicación aproximada o exacta del inmueble publicado, no la posición GPS en tiempo real del usuario).
* **Resultado estimado:** Apto para **PEGI 3 / ESRB Everyone** (o PEGI 12 si la política de UGC de la región lo requiere por permitir transacciones/anuncios entre particulares). Se recomienda seguir las indicaciones automáticas del cuestionario de IARC.

## 4. Acceso a la App (App Access)
* **Pregunta:** ¿Todas las funciones de tu app están disponibles sin restricciones (sin credenciales de inicio de sesión, suscripciones, etc.)?
* **Respuesta recomendada:** **No, algunas funciones requieren restricciones.**
* **Justificación:** La app requiere autenticación (cuenta de usuario mediante Firebase Auth) para acceder a funciones clave como publicar anuncios, guardar favoritos, enviar consultas y gestionar el perfil.
* **Instrucciones para el revisor:** Proporcionar las credenciales de prueba indicadas en el archivo `docs/play/acceso-revisor.md`.
