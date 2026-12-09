package com.lmproduce.lmfamilycontrol.camera

import com.lmproduce.lmfamilycontrol.data.CameraRequestState

/**
 * Máquina de estados de una solicitud de cámara (ver docs/arquitectura.md).
 *
 * Reglas que esta máquina hace cumplir por diseño:
 * - La cámara NUNCA pasa a activa sin el estado ALLOWED, que solo se alcanza
 *   cuando la persona en el dispositivo supervisado toca "Permitir" en la
 *   pantalla visible de consentimiento.
 * - ACTIVE_VISIBLE exige pantalla abierta e indicador permanente; al cerrar
 *   la vista previa se pasa a FINISHED. No existe transición a ningún estado
 *   "oculto": no hay captura en segundo plano ni transmisión remota en vivo.
 * - DENIED y EXPIRED son finales salvo FINISHED (cierre de registro).
 */
object CameraConsentMachine {

    private val transitions: Map<CameraRequestState, Set<CameraRequestState>> = mapOf(
        CameraRequestState.PENDING to setOf(
            CameraRequestState.SHOWN_ON_DEVICE,
            CameraRequestState.EXPIRED
        ),
        CameraRequestState.SHOWN_ON_DEVICE to setOf(
            CameraRequestState.ALLOWED,
            CameraRequestState.DENIED,
            CameraRequestState.EXPIRED
        ),
        CameraRequestState.ALLOWED to setOf(
            CameraRequestState.ACTIVE_VISIBLE,
            CameraRequestState.FINISHED
        ),
        CameraRequestState.ACTIVE_VISIBLE to setOf(
            CameraRequestState.FINISHED
        ),
        CameraRequestState.DENIED to setOf(CameraRequestState.FINISHED),
        CameraRequestState.EXPIRED to setOf(CameraRequestState.FINISHED),
        CameraRequestState.FINISHED to emptySet()
    )

    fun canTransition(from: CameraRequestState, to: CameraRequestState): Boolean =
        transitions[from]?.contains(to) == true

    /** La cámara solo puede abrirse desde ALLOWED, y siempre de forma visible. */
    fun canOpenCamera(state: CameraRequestState): Boolean =
        state == CameraRequestState.ALLOWED
}
