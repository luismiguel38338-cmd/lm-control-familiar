package com.lmproduce.lmfamilycontrol.auth

import android.content.Context

/**
 * Detección honesta de la configuración de Firebase.
 *
 * El plugin de Google Services genera el recurso `google_app_id` a partir de
 * app/google-services.json. Si ese archivo todavía no existe (Fase 1), el
 * recurso no está y la app lo sabe: el botón de "Iniciar sesión con Google"
 * se muestra deshabilitado con su nota, en vez de fallar o fingir que entra.
 *
 * Pasos para activarlo (ver README.md):
 * 1. Registrar la app Android en la consola de Firebase con el paquete
 *    com.lmproduce.lmfamilycontrol y el SHA-1 de la llave de firma.
 * 2. Descargar google-services.json y colocarlo en app/.
 * 3. Aplicar el plugin com.google.gms.google-services en app/build.gradle.kts.
 */
object FirebaseConfig {

    fun isConfigured(context: Context): Boolean {
        val resId = context.resources.getIdentifier(
            "google_app_id",
            "string",
            context.packageName
        )
        return resId != 0
    }
}
