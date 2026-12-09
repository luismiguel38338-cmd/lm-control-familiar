package com.lmproduce.lmfamilycontrol.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lmproduce.lmfamilycontrol.data.FamilyViewModel
import com.lmproduce.lmfamilycontrol.dpc.SupervisionManager
import com.lmproduce.lmfamilycontrol.dpc.SupervisionStatus
import com.lmproduce.lmfamilycontrol.ui.components.ScreenColumn
import com.lmproduce.lmfamilycontrol.ui.components.ScreenHeader
import com.lmproduce.lmfamilycontrol.ui.components.SectionCard
import com.lmproduce.lmfamilycontrol.ui.components.StatusText
import com.lmproduce.lmfamilycontrol.ui.theme.LmMuted

/** 5) Panel del padre/madre: estado real de la familia + tarjetas de navegación. */
@Composable
fun GuardianHomeScreen(
    viewModel: FamilyViewModel,
    onPairing: () -> Unit,
    onDevices: () -> Unit,
    onApps: () -> Unit,
    onRules: () -> Unit,
    onCameraRequest: () -> Unit,
    onActivity: () -> Unit,
    onSettings: () -> Unit,
    onLimitations: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val familyId by viewModel.familyId.collectAsState()
    val devices by viewModel.devices.collectAsState()
    ScreenColumn {
        ScreenHeader(
            title = "Panel del padre/madre",
            subtitle = "Tu familia, en un solo lugar."
        )
        SectionCard {
            Text("👨‍👧 Tu familia", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    user == null ->
                        "No has iniciado sesión: entra con tu cuenta de Google para crear tu familia y enlazar dispositivos."
                    familyId == null ->
                        "Todavía no has creado tu familia. Genera un código de emparejamiento para crearla y enlazar el primer dispositivo."
                    devices.isEmpty() ->
                        "Tu familia está creada. Ahora enlaza un dispositivo supervisado con un código de 6 dígitos."
                    else ->
                        "Familia activa · ${devices.size} dispositivo(s) enlazado(s)."
                },
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onPairing, modifier = Modifier.fillMaxWidth()) {
                Text(if (familyId == null) "Crear familia y generar código" else "Generar código de emparejamiento")
            }
        }
        Spacer(Modifier.height(14.dp))
        DashboardCard("📱", "Dispositivos", "Teléfonos y tablets enlazados a tu familia.", "Ver dispositivos", onDevices)
        DashboardCard("🧩", "Aplicaciones del dispositivo", "Inventario de apps del dispositivo supervisado.", "Ver aplicaciones", onApps)
        DashboardCard("⛔", "Bloqueos y límites", "Bloquea apps o ponles un límite diario, cuando la supervisión esté activa.", "Configurar", onRules)
        DashboardCard("📷", "Solicitar cámara", "Pide ver la cámara del dispositivo supervisado. La persona debe tocar «Permitir» en su pantalla.", "Solicitar", onCameraRequest)
        DashboardCard("📜", "Actividad", "Registro visible de reglas, solicitudes y respuestas.", "Ver actividad", onActivity)
        DashboardCard("⚙️", "Ajustes", "Cuenta, familia y preferencias.", "Abrir ajustes", onSettings)
        DashboardCard("ℹ️", "Supervisión y límites de Android", "Qué puede y qué no puede hacer esta app, sin cuentos.", "Leer", onLimitations)
    }
}

@Composable
private fun DashboardCard(
    icon: String,
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {
    SectionCard {
        Text("$icon  $title", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(description, color = LmMuted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(buttonText) }
    }
    Spacer(Modifier.height(14.dp))
}

/** 6) Dispositivos enlazados — lista REAL de Firestore (escucha en vivo). */
@Composable
fun DevicesScreen(viewModel: FamilyViewModel, onBack: () -> Unit, onPairing: () -> Unit) {
    val devices by viewModel.devices.collectAsState()
    val familyId by viewModel.familyId.collectAsState()
    ScreenColumn {
        ScreenHeader(
            title = "Dispositivos",
            subtitle = "Dispositivos enlazados a tu familia.",
            onBack = onBack
        )
        if (devices.isEmpty()) {
            SectionCard {
                Text("Todavía no hay dispositivos enlazados", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (familyId == null) {
                        "Primero crea tu familia generando un código de emparejamiento."
                    } else {
                        "Empareja el primer dispositivo supervisado con un código de 6 dígitos: " +
                            "en cuanto se enlace, aparecerá aquí en tiempo real."
                    },
                    color = LmMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onPairing, modifier = Modifier.fillMaxWidth()) {
                    Text("Emparejar un dispositivo")
                }
            }
        } else {
            devices.forEach { device ->
                SectionCard {
                    Text(device.label, fontWeight = FontWeight.Bold)
                    Text(
                        if (device.androidVersion.isNotBlank()) {
                            "Android ${device.androidVersion}"
                        } else {
                            "Dispositivo supervisado"
                        },
                        color = LmMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (device.lastSeenMillis > 0L) {
                        Text(
                            "Última conexión: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(java.util.Date(device.lastSeenMillis))}",
                            color = LmMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    StatusText(
                        text = if (device.supervisionActive) {
                            "✓ Supervisión activa"
                        } else {
                            "⚠️ Requiere activación de supervisión"
                        },
                        ok = device.supervisionActive
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

/** 7) Aplicaciones del dispositivo supervisado (inventario). */
@Composable
fun AppsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val status = remember { SupervisionManager.status(context) }
    ScreenColumn {
        ScreenHeader(
            title = "Aplicaciones del dispositivo",
            subtitle = "Inventario que reporta el propio dispositivo supervisado.",
            onBack = onBack
        )
        if (status == SupervisionStatus.NOT_PROVISIONED) {
            SupervisionRequiredCard()
            Spacer(Modifier.height(14.dp))
        }
        SectionCard {
            Text("Sin inventario todavía", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "El reporte del inventario de aplicaciones del dispositivo supervisado " +
                    "se conecta en la siguiente fase. Cuando un dispositivo enlazado lo " +
                    "reporte, su lista aparecerá aquí; mientras tanto esta lista está " +
                    "vacía de verdad, sin datos de ejemplo.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** 8) Bloqueos y límites. */
@Composable
fun RulesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val status = remember { SupervisionManager.status(context) }
    ScreenColumn {
        ScreenHeader(
            title = "Bloqueos y límites",
            subtitle = "Reglas por aplicación para el dispositivo supervisado.",
            onBack = onBack
        )
        if (status == SupervisionStatus.NOT_PROVISIONED) {
            SupervisionRequiredCard()
        } else {
            SectionCard {
                Text("✓ Supervisión activa en este equipo", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Las reglas se aplicarán con DevicePolicyManager (Fase 3).",
                    color = LmMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("Cómo funciona", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "• Permitida: la app se usa sin restricción.\n" +
                    "• Bloqueada: el dispositivo supervisado no puede abrirla.\n" +
                    "• Límite diario: minutos máximos por día.\n\n" +
                    "Las reglas se guardan por familia y dispositivo, y quedan en el " +
                    "registro de Actividad para que la familia las pueda revisar.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/** Tarjeta honesta que se muestra cuando Android no concede supervisión. */
@Composable
fun SupervisionRequiredCard() {
    SectionCard {
        Text("⚠️ Requiere activación de supervisión", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Android solo permite bloquear o limitar aplicaciones cuando esta app está " +
                "aprovisionada como Device Owner o Profile Owner en el dispositivo " +
                "supervisado (configuración guiada, normalmente tras restablecer el equipo " +
                "de fábrica). Sin eso, la app NO bloquea nada y no lo finge.",
            color = LmMuted,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/** 9) Solicitar cámara (lado del padre/madre). */
@Composable
fun CameraRequestScreen(viewModel: FamilyViewModel, onBack: () -> Unit) {
    val devices by viewModel.devices.collectAsState()
    ScreenColumn {
        ScreenHeader(
            title = "Solicitar cámara",
            subtitle = "Solicitud visible, nunca encubierta.",
            onBack = onBack
        )
        SectionCard {
            Text("Cómo es el flujo", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "1. Envías la solicitud desde aquí.\n" +
                    "2. El dispositivo supervisado la muestra EN PANTALLA COMPLETA.\n" +
                    "3. La persona toca «Permitir» o «No permitir».\n" +
                    "4. Solo si permite, se abre la vista previa en SU pantalla, con un " +
                    "indicador permanente mientras esté abierta.\n\n" +
                    "No hay transmisión remota en vivo ni capturas en segundo plano: " +
                    "esta función es una solicitud visible, no vigilancia oculta.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Text(
                when {
                    devices.isEmpty() ->
                        "Primero empareja un dispositivo supervisado: el envío de " +
                            "solicitudes se activa cuando exista al menos uno enlazado."
                    else ->
                        "El envío de solicitudes a tus ${devices.size} dispositivo(s) " +
                            "enlazado(s) se conecta en la siguiente fase; la pantalla de " +
                            "consentimiento ya existe en el dispositivo supervisado."
                },
                color = LmMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** 10) Actividad (registro de auditoría visible). */
@Composable
fun ActivityScreen(onBack: () -> Unit) {
    ScreenColumn {
        ScreenHeader(
            title = "Actividad",
            subtitle = "Registro de la familia: reglas, emparejamientos y solicitudes.",
            onBack = onBack
        )
        SectionCard {
            Text("Sin actividad registrada", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "El registro de actividad de la familia (emparejamientos, cambios de " +
                    "reglas y solicitudes de cámara, con fecha y quién lo hizo) se " +
                    "conecta en la siguiente fase. Todavía no hay entradas reales.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}
