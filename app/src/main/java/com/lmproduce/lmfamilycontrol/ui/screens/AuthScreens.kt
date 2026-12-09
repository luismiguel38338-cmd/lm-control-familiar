package com.lmproduce.lmfamilycontrol.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lmproduce.lmfamilycontrol.auth.FirebaseConfig
import com.lmproduce.lmfamilycontrol.auth.GoogleSignIn
import com.lmproduce.lmfamilycontrol.data.FamilyViewModel
import com.lmproduce.lmfamilycontrol.ui.components.DemoNotice
import com.lmproduce.lmfamilycontrol.ui.components.ScreenHeader
import com.lmproduce.lmfamilycontrol.ui.components.SectionCard
import com.lmproduce.lmfamilycontrol.ui.theme.LmMuted
import kotlinx.coroutines.launch

@Composable
private fun Modifier.screenPadding(): Modifier =
    this.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)

/** 1) Bienvenida: qué es la app y, con la misma claridad, qué NO es. */
@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    Column(modifier = Modifier.screenPadding()) {
        Text("🛡️", style = MaterialTheme.typography.displayMedium)
        Spacer(Modifier.height(12.dp))
        Text(
            "LM Control Familiar",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Sincroniza el teléfono del padre/madre con el dispositivo supervisado de la familia: " +
                "emparejamiento con código, bloqueos y límites de aplicaciones, y solicitudes " +
                "de cámara siempre visibles.",
            color = LmMuted
        )
        Spacer(Modifier.height(20.dp))
        SectionCard {
            Text("Transparencia primero", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "• Nada oculto: el dispositivo supervisado siempre sabe que está supervisado.\n" +
                    "• La cámara solo se abre si la persona toca «Permitir» en pantalla.\n" +
                    "• Sin modo espía, sin capturas en segundo plano, sin monitoreo secreto.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(20.dp))
        DemoNotice()
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Continuar")
        }
    }
}

/** 2) Iniciar sesión con Google (Firebase Auth + Credential Manager). */
@Composable
fun LoginScreen(
    viewModel: FamilyViewModel,
    onSignedIn: () -> Unit,
    onExploreDemo: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val configured = remember { FirebaseConfig.isConfigured(context) }
    val scope = rememberCoroutineScope()
    var signingIn by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.screenPadding()) {
        ScreenHeader(
            title = "Iniciar sesión con Google",
            subtitle = "La misma cuenta conecta el panel del padre/madre y el dispositivo supervisado.",
            onBack = onBack
        )
        SectionCard {
            Text("Cuenta de Google", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "El inicio de sesión usa Firebase Auth con Google (Credential " +
                    "Manager): eliges tu cuenta en el selector oficial de Android " +
                    "y la sesión queda guardada en este dispositivo.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    signingIn = true
                    error = null
                    scope.launch {
                        val result = GoogleSignIn.signIn(context)
                        signingIn = false
                        result
                            .onSuccess { firebaseUser ->
                                viewModel.onSignedIn(firebaseUser)
                                onSignedIn()
                            }
                            .onFailure { e -> error = e.message }
                    }
                },
                enabled = configured && !signingIn,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (signingIn) "Iniciando sesión…" else "Continuar con Google")
            }
            if (!configured) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "⚠️ Firebase todavía no está configurado en esta compilación " +
                        "(falta google-services.json). El botón está deshabilitado a propósito: " +
                        "la app no finge inicios de sesión.",
                    color = LmMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "⚠️ $error",
                    color = LmMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onExploreDemo, modifier = Modifier.fillMaxWidth()) {
            Text("Explorar sin cuenta (vista previa)")
        }
        Text(
            "La vista previa no sincroniza nada: sirve para revisar las pantallas. " +
                "Todo lo real (familia, dispositivos, reglas) exige iniciar sesión.",
            color = LmMuted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** 3) Elegir rol de este dispositivo. */
@Composable
fun RoleScreen(onGuardian: () -> Unit, onSupervised: () -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.screenPadding()) {
        ScreenHeader(
            title = "¿Qué es este dispositivo?",
            subtitle = "El rol se puede cambiar después desde Ajustes.",
            onBack = onBack
        )
        SectionCard {
            Text("👨‍👧 Soy el padre/madre", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Este teléfono lleva el panel: empareja dispositivos, pone bloqueos y " +
                    "límites, y envía solicitudes visibles.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onGuardian, modifier = Modifier.fillMaxWidth()) {
                Text("Usar como panel del padre/madre")
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionCard {
            Text("📱 Dispositivo supervisado", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Este es el teléfono/tablet de la familia que recibe la supervisión. " +
                    "Siempre mostrará un aviso claro de que está supervisado.",
                color = LmMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onSupervised, modifier = Modifier.fillMaxWidth()) {
                Text("Usar como dispositivo supervisado")
            }
        }
    }
}

/**
 * 4) Emparejar con código de 6 dígitos (REAL, Firestore).
 *
 * - Padre/madre: crea su familia (si no tiene) y genera el código aquí.
 * - Dispositivo supervisado: escribe el código y se enlaza de verdad:
 *   el código se marca usado y el equipo aparece en devices/ del panel.
 */
@Composable
fun PairingScreen(
    viewModel: FamilyViewModel,
    isGuardian: Boolean,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    val pairingCode by viewModel.pairingCode.collectAsState()
    val busy by viewModel.busy.collectAsState()
    val message by viewModel.message.collectAsState()
    val signedIn by viewModel.user.collectAsState()

    Column(modifier = Modifier.screenPadding()) {
        ScreenHeader(
            title = "Emparejar con código",
            subtitle = if (isGuardian) {
                "Genera un código de 6 dígitos que caduca en 10 minutos y escríbelo en el dispositivo supervisado para enlazarlo a tu familia."
            } else {
                "Escribe el código de 6 dígitos que generó el padre/madre en su panel para enlazar este dispositivo a la familia."
            },
            onBack = onBack
        )
        if (signedIn == null) {
            SectionCard {
                Text("Primero inicia sesión con Google", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "El emparejamiento real necesita tu cuenta: sin sesión no se crea " +
                        "ninguna familia ni se enlaza ningún dispositivo.",
                    color = LmMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else if (isGuardian) {
            SectionCard {
                Text("Tu código de emparejamiento", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (pairingCode != null) {
                    Text(
                        pairingCode!!,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Escríbelo en el dispositivo supervisado antes de que caduque (10 minutos). " +
                            "Cada código sirve una sola vez.",
                        color = LmMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Button(
                    onClick = { viewModel.createFamilyAndCode() },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (busy) "Generando…" else if (pairingCode == null) {
                            "Crear familia y generar código"
                        } else {
                            "Generar un código nuevo"
                        }
                    )
                }
            }
        } else {
            SectionCard {
                Text("Código de emparejamiento", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { if (it.length <= 6) code = it.filter { c -> c.isDigit() } },
                    label = { Text("000000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.joinWithCode(code) },
                    enabled = !busy && code.length == 6,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (busy) "Enlazando…" else "Emparejar este dispositivo")
                }
            }
        }
        if (message != null) {
            Spacer(Modifier.height(12.dp))
            Text(message!!, color = LmMuted, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(14.dp))
        OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text("Volver al panel")
        }
    }
}
