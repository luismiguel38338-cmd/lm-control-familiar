package com.lmproduce.lmfamilycontrol.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lmproduce.lmfamilycontrol.camera.CameraConsentMachine
import com.lmproduce.lmfamilycontrol.data.CameraRequestState
import com.lmproduce.lmfamilycontrol.data.FamilyViewModel
import com.lmproduce.lmfamilycontrol.dpc.SupervisionManager
import com.lmproduce.lmfamilycontrol.dpc.SupervisionStatus
import com.lmproduce.lmfamilycontrol.ui.components.DemoNotice
import com.lmproduce.lmfamilycontrol.ui.components.ScreenColumn
import com.lmproduce.lmfamilycontrol.ui.components.ScreenHeader
import com.lmproduce.lmfamilycontrol.ui.components.SectionCard
import com.lmproduce.lmfamilycontrol.ui.components.StatusText
import com.lmproduce.lmfamilycontrol.ui.theme.LmMuted
import com.lmproduce.lmfamilycontrol.ui.theme.LmRed

/**
 * Inicio del dispositivo supervisado.
 *
 * Regla de oro del producto: este teléfono SIEMPRE muestra, de forma
 * permanente y visible, que está supervisado. Nada de modo oculto.
 */
@Composable
fun SupervisedHomeScreen(
    viewModel: FamilyViewModel,
    onPairing: () -> Unit,
    onCameraDemo: () -> Unit,
    onLimitations: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val status = remember { SupervisionManager.status(context) }
    val familyId by viewModel.familyId.collectAsState()
    val deviceId by viewModel.deviceId.collectAsState()

    // Cada apertura de la app en un equipo supervisado ya enlazado
    // actualiza su «última conexión» en el panel del padre/madre.
    LaunchedEffect(deviceId) {
        if (deviceId != null) viewModel.touchDeviceConnection()
    }
    ScreenColumn {
        ScreenHeader(
            title = "Dispositivo supervisado",
            subtitle = "Este equipo forma parte de una familia en LM Control Familiar."
        )
        SectionCard {
            Text("👁️ Este dispositivo está supervisado", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "El padre/madre puede poner bloqueos y límites de aplicaciones en este " +
                    "equipo. Las solicitudes de cámara siempre se muestran en pantalla " +
                    "y requieren tu permiso aquí mismo.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(10.dp))
            StatusText(
                text = when (status) {
                    SupervisionStatus.DEVICE_OWNER -> "✓ Supervisión activa (Device Owner)"
                    SupervisionStatus.PROFILE_OWNER -> "✓ Supervisión activa (Profile Owner)"
                    SupervisionStatus.NOT_PROVISIONED -> "⚠️ Supervisión aún no activada en este equipo"
                },
                ok = status != SupervisionStatus.NOT_PROVISIONED
            )
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("Enlace con la familia", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                if (familyId != null && deviceId != null) {
                    "✓ Este dispositivo está enlazado a tu familia. Su última conexión " +
                        "se actualiza en el panel del padre/madre cada vez que abres la app."
                } else {
                    "Este dispositivo todavía no está enlazado. Escribe el código de 6 " +
                        "dígitos del panel del padre/madre para enlazarlo."
                },
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("Acciones", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onPairing, modifier = Modifier.fillMaxWidth()) {
                Text("Emparejar con código")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onCameraDemo, modifier = Modifier.fillMaxWidth()) {
                Text("Ver cómo se pide la cámara")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onLimitations, modifier = Modifier.fillMaxWidth()) {
                Text("Supervisión y límites de Android")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) {
                Text("Ajustes")
            }
        }
    }
}

/**
 * Pantalla de consentimiento de cámara — el corazón transparente del producto.
 *
 * Representa lo que ve la persona en el dispositivo supervisado cuando llega
 * una solicitud. En la Fase 1 es una demostración local de la máquina de
 * estados (ver camera/CameraConsent.kt):
 *
 * PENDING → SHOWN_ON_DEVICE → ALLOWED → ACTIVE_VISIBLE → FINISHED
 *                          ↘ DENIED ↗
 *
 * La "vista previa" de la demo es un recuadro: la cámara real (CameraX) se
 * conecta en la Fase 4, y SOLO podrá abrirse desde el estado ALLOWED.
 */
@Composable
fun CameraConsentScreen(onBack: () -> Unit) {
    var state by remember { mutableStateOf(CameraRequestState.SHOWN_ON_DEVICE) }

    fun move(to: CameraRequestState) {
        if (CameraConsentMachine.canTransition(state, to)) state = to
    }

    ScreenColumn {
        ScreenHeader(
            title = "Solicitud de cámara",
            subtitle = "Petición recibida del panel del padre/madre.",
            onBack = onBack
        )
        DemoNotice("Demo local de la pantalla de consentimiento: no se abre ninguna cámara real en la Fase 1.")

        when (state) {
            CameraRequestState.SHOWN_ON_DEVICE -> {
                SectionCard {
                    Text("📷 Quieren ver la cámara de este dispositivo", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Si tocas «Permitir», se abrirá la vista de la cámara EN ESTA " +
                            "PANTALLA, con un indicador visible todo el tiempo. Puedes " +
                            "cerrarla cuando quieras. Si tocas «No permitir», no se abre nada.",
                        color = LmMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { move(CameraRequestState.ALLOWED) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Permitir")
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { move(CameraRequestState.DENIED) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("No permitir")
                    }
                }
            }

            CameraRequestState.ALLOWED -> {
                SectionCard {
                    Text("Permiso concedido", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "La vista previa solo puede abrirse desde este estado y siempre " +
                            "de forma visible.",
                        color = LmMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { move(CameraRequestState.ACTIVE_VISIBLE) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir vista previa (demo)")
                    }
                }
            }

            CameraRequestState.ACTIVE_VISIBLE -> {
                // Indicador PERMANENTE mientras la cámara esté abierta.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LmRed, RoundedCornerShape(12.dp))
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🔴 CÁMARA ABIERTA — VISIBLE EN ESTE DISPOSITIVO",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1A1A1E), RoundedCornerShape(16.dp))
                        .height(320.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Vista previa de la cámara\n(la cámara real llega en la Fase 4)",
                        color = LmMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { move(CameraRequestState.FINISHED) },
                    colors = ButtonDefaults.buttonColors(containerColor = LmRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar cámara")
                }
            }

            CameraRequestState.DENIED -> {
                SectionCard {
                    Text("Solicitud rechazada", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "No se abrió la cámara. La respuesta queda registrada en Actividad.",
                        color = LmMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
                }
            }

            else -> {
                SectionCard {
                    Text("Solicitud terminada", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Estado final: $state. La cámara está cerrada.",
                        color = LmMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
                }
            }
        }
    }
}
