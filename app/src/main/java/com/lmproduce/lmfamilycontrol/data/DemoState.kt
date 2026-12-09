package com.lmproduce.lmfamilycontrol.data

/**
 * ⚠️ ESTADO DEMO LOCAL.
 *
 * Desde la Fase 2, este objeto SOLO puede alimentar superficies previas al
 * login o vistas previas claramente marcadas. Las pantallas posteriores al
 * login (panel, dispositivos, ajustes...) leen datos reales de Firestore a
 * través de FamilyViewModel, o muestran estados vacíos reales.
 */
object DemoState {

    /** Sin dispositivos emparejados en la demo: se muestra el estado vacío. */
    val devices: List<DeviceInfo> = emptyList()

    /** Sin inventario: la lista de aplicaciones muestra su estado de permiso. */
    val appInventory: List<AppInventoryItem> = emptyList()

    val appRules: List<AppRule> = emptyList()

    val auditLog: List<AuditEntry> = emptyList()

    /** Código de ejemplo SOLO para previsualizar la pantalla de emparejar. */
    const val SAMPLE_PAIRING_CODE: String = "000000"
}
