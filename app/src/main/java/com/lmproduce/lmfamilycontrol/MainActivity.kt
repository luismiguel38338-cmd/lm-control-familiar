package com.lmproduce.lmfamilycontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lmproduce.lmfamilycontrol.ui.AppNav
import com.lmproduce.lmfamilycontrol.ui.theme.LMFamilyTheme

/**
 * LM Control Familiar — beta 0.1.0.
 *
 * Inicio de sesión real con Google (Firebase Auth + Credential Manager) y
 * sincronización real con Firestore: usuarios, familias, códigos de
 * emparejamiento y dispositivos. La compilación exige
 * app/google-services.json (consola de Firebase); sin ese archivo la app ni
 * siquiera se construye, y en tiempo de ejecución el login se muestra
 * deshabilitado con su nota si la configuración no se detecta.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LMFamilyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNav()
                }
            }
        }
    }
}
