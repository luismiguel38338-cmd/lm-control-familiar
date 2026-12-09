package com.lmproduce.lmfamilycontrol.dpc

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

/** Nivel de supervisión real que Android concede a esta app en este equipo. */
enum class SupervisionStatus {
    /** Ni Device Owner ni Profile Owner: NO se puede bloquear ninguna app. */
    NOT_PROVISIONED,

    /** Propietario del perfil (perfil de trabajo / perfil supervisado). */
    PROFILE_OWNER,

    /** Propietario del dispositivo: control total del equipo supervisado. */
    DEVICE_OWNER
}

/**
 * Punto único para consultar — y en la Fase 3, aplicar — la supervisión.
 *
 * Honestidad técnica (sin atajos):
 * - Bloquear o limitar apps de terceros en Android SOLO es posible con
 *   DevicePolicyManager cuando la app es Device Owner o Profile Owner.
 * - NO se usa el servicio de accesibilidad para bloquear apps: eso sería un
 *   abuso de una API pensada para personas con discapacidad y Google Play
 *   lo prohíbe para este fin.
 * - Mientras el estado sea [SupervisionStatus.NOT_PROVISIONED], cualquier
 *   pantalla de bloqueos debe mostrar "requiere activación de supervisión".
 */
object SupervisionManager {

    fun adminComponent(context: Context): ComponentName =
        ComponentName(context, LmDeviceAdminReceiver::class.java)

    fun status(context: Context): SupervisionStatus {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return when {
            dpm.isDeviceOwnerApp(context.packageName) -> SupervisionStatus.DEVICE_OWNER
            dpm.isProfileOwnerApp(context.packageName) -> SupervisionStatus.PROFILE_OWNER
            // Ojo: que el administrador de dispositivo esté "activo"
            // (isAdminActive) NO alcanza para bloquear apps de terceros.
            // Sin Device/Profile Owner, el estado honesto es NOT_PROVISIONED.
            else -> SupervisionStatus.NOT_PROVISIONED
        }
    }

    fun isSupervisionActive(context: Context): Boolean =
        status(context) != SupervisionStatus.NOT_PROVISIONED

    // FASE 3 (cuando el dispositivo esté aprovisionado de verdad):
    // - Bloquear una app:  dpm.setApplicationHidden(component, packageName, true)
    // - Suspender una app: dpm.setPackagesSuspended(component, arrayOf(pkg), true)
    // - Límite de uso:     dpm + AppOps/UsageStats del propio DPC, según el
    //   nivel de aprovisionamiento; si Android no lo permite en ese equipo,
    //   la regla se guarda pero se marca "no aplicada" en la interfaz.
    // Nada de esto se llama en la Fase 1.
}
