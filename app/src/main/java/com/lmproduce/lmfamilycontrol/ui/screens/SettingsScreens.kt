package com.lmproduce.lmfamilycontrol.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lmproduce.lmfamilycontrol.auth.FirebaseConfig
import com.lmproduce.lmfamilycontrol.data.FamilyViewModel
import com.lmproduce.lmfamilycontrol.ui.components.ScreenColumn
import com.lmproduce.lmfamilycontrol.ui.components.ScreenHeader
import com.lmproduce.lmfamilycontrol.ui.components.SectionCard
import com.lmproduce.lmfamilycontrol.ui.components.StatusText
import com.lmproduce.lmfamilycontrol.ui.theme.LmMuted

/** 11) Ajustes. */
@Composable
fun SettingsScreen(
    viewModel: FamilyViewModel,
    onBack: () -> Unit,
    onLimitations: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val configured = FirebaseConfig.isConfigured(context)
    val user by viewModel.user.collectAsState()
    val role by viewModel.role.collectAsState()
    val familyId by viewModel.familyId.collectAsState()
    ScreenColumn {
        ScreenHeader(title = "Ajustes", subtitle = "Cuenta, familia y este dispositivo.", onBack = onBack)
        SectionCard {
            Text("Cuenta", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            StatusText(
                text = if (configured) "✓ Firebase configurado" else "⚠️ Firebase sin configurar en esta compilación",
                ok = configured
            )
            Spacer(Modifier.height(6.dp))
            if (user != null) {
                Text(
                    "Sesión iniciada como ${user!!.displayName ?: "usuario"} (${user!!.email ?: "sin correo"}).",
                    color = LmMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.signOut()
                        onSignedOut()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar sesión")
                }
            } else {
                Text(
                    "No hay sesión iniciada en este dispositivo.",
                    color = LmMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("Familia", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    familyId == null -> "Este dispositivo todavía no pertenece a ninguna familia."
                    role == "padre" -> "Eres el padre/madre de tu familia. Los dispositivos enlazados se ven en el panel."
                    else -> "Este dispositivo está enlazado como supervisado a tu familia."
                },
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("Este dispositivo", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Rol actual: " + when (role) {
                    "padre" -> "padre/madre"
                    "supervisado" -> "dispositivo supervisado"
                    else -> "sin elegir"
                } + ". Estado de supervisión y permisos, siempre visibles y honestos.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onLimitations, modifier = Modifier.fillMaxWidth()) {
                Text("Ver supervisión y límites de Android")
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("Acerca de", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "LM Control Familiar · LM Produce\nVersión 0.1.0 (beta — sesión y sincronización reales con Firebase)",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * 12) Supervisión y límites de Android — la pantalla de la verdad.
 *
 * Su trabajo es decir, dentro de la propia app, qué se puede y qué no se
 * puede hacer. Si una función no es posible en un equipo concreto, aquí se
 * explica por qué, en vez de fingir que funciona.
 */
@Composable
fun LimitationsScreen(onBack: () -> Unit) {
    ScreenColumn {
        ScreenHeader(
            title = "Supervisión y límites de Android",
            subtitle = "Lo que esta app puede hacer, y lo que no, dicho claro.",
            onBack = onBack
        )
        SectionCard {
            Text("✅ Lo que SÍ hace", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "• Sincronizar dos o más dispositivos de la misma familia con cuentas de Google (Firebase).\n" +
                    "• Emparejar dispositivos con un código de 6 dígitos que caduca.\n" +
                    "• Mostrar el inventario de aplicaciones del dispositivo supervisado.\n" +
                    "• Bloquear aplicaciones y poner límites diarios CUANDO el dispositivo " +
                    "supervisado está aprovisionado como Device Owner o Profile Owner.\n" +
                    "• Solicitudes de cámara visibles, con permiso en pantalla e indicador permanente.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("⛔ Lo que NO hace (ni hará)", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "• Nada oculto: sin modo espía, sin monitoreo secreto, sin capturas en segundo plano.\n" +
                    "• Sin transmisión remota en vivo de la cámara.\n" +
                    "• Sin leer mensajes, llamadas ni ubicación en secreto: no es una app espía.\n" +
                    "• Sin usar el servicio de accesibilidad para bloquear apps (abuso prohibido de esa API).",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("⚠️ Lo que Android exige para bloquear apps", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Android protege las aplicaciones de terceros: una app normal NO puede " +
                    "impedir que se abra otra. El bloqueo real solo existe si esta app es " +
                    "Device Owner o Profile Owner del dispositivo supervisado, lo que se " +
                    "configura con el aprovisionamiento oficial (código QR o adb), " +
                    "normalmente en un equipo recién restablecido de fábrica.\n\n" +
                    "Si un equipo no está aprovisionado, la app lo dice: «requiere " +
                    "activación de supervisión». Las reglas se pueden guardar, pero se " +
                    "muestran como NO aplicadas hasta que la supervisión esté activa.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
