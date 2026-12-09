package com.lmproduce.lmfamilycontrol.data

/**
 * Modelo de datos de LM Control Familiar.
 *
 * Estos tipos reflejan las colecciones de Firestore descritas en
 * docs/arquitectura.md y cableadas en data/FamilyViewModel.kt (Fase 2):
 * users, families, pairingCodes y devices llevan datos REALES tras el
 * login. [DemoState] ya solo alimenta superficies previas al login.
 */

/** Rol de este dispositivo dentro de la familia. */
enum class Role {
    /** Teléfono del padre/madre/tutor: crea la familia y pone las reglas. */
    GUARDIAN,

    /** Teléfono/tablet supervisado: recibe reglas y solicitudes visibles. */
    SUPERVISED
}

/** users/{uid} */
data class UserProfile(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null
)

/** families/{familyId} */
data class Family(
    val familyId: String,
    val name: String,
    val ownerUid: String,
    val memberUids: List<String> = emptyList()
)

/** devices/{deviceId} — colección superior, con su familyId dentro. */
data class DeviceInfo(
    val deviceId: String,
    val role: Role,
    val label: String,
    val model: String,
    val androidVersion: String,
    val lastSeenMillis: Long = 0L,
    /** true solo si la app es Device Owner / Profile Owner en ese equipo. */
    val supervisionActive: Boolean = false
)

/** pairingCodes/{code} — código de 6 dígitos, caduca a los 10 minutos. */
data class PairingCode(
    val code: String,
    val familyId: String,
    val createdByUid: String,
    val expiresAtMillis: Long,
    val usedByDeviceId: String? = null
)

/** families/{familyId}/devices/{deviceId}/appInventory/{packageName} */
data class AppInventoryItem(
    val packageName: String,
    val label: String,
    val versionName: String? = null,
    val isSystemApp: Boolean = false
)

/** Cómo se aplica una regla a una aplicación. */
enum class RuleMode {
    ALLOWED,
    BLOCKED,

    /** Límite diario en minutos; 0 = sin límite configurado todavía. */
    DAILY_LIMIT
}

/** families/{familyId}/devices/{deviceId}/appRules/{packageName} */
data class AppRule(
    val packageName: String,
    val mode: RuleMode = RuleMode.ALLOWED,
    val dailyLimitMinutes: Int = 0,
    val updatedByUid: String = "",
    val updatedAtMillis: Long = 0L
)

/**
 * Estado de una solicitud de cámara. La cámara SOLO se abre en el
 * dispositivo supervisado, en pantalla completa y visible, después de que
 * la persona toque "Permitir". No existe estado "oculto" ni captura en
 * segundo plano. Ver docs/arquitectura.md.
 */
enum class CameraRequestState {
    /** El padre/madre creó la solicitud; aún no llega respuesta. */
    PENDING,

    /** El dispositivo supervisado la muestra en pantalla, esperando decisión. */
    SHOWN_ON_DEVICE,

    /** La persona en el dispositivo tocó "Permitir": puede abrirse la vista previa. */
    ALLOWED,

    /** La persona en el dispositivo tocó "No permitir". */
    DENIED,

    /** La vista previa está abierta y visible, con indicador permanente. */
    ACTIVE_VISIBLE,

    /** Terminó (se cerró la vista previa o caducó la solicitud). */
    FINISHED,
    EXPIRED
}

/** families/{familyId}/cameraRequests/{requestId} */
data class CameraRequest(
    val requestId: String,
    val familyId: String,
    val deviceId: String,
    val requestedByUid: String,
    val state: CameraRequestState = CameraRequestState.PENDING,
    val createdAtMillis: Long = 0L,
    val respondedAtMillis: Long? = null
)

/** families/{familyId}/auditLog/{entryId} — registro visible para la familia. */
data class AuditEntry(
    val entryId: String,
    val actorUid: String,
    val action: String,
    val detail: String,
    val atMillis: Long = 0L
)
