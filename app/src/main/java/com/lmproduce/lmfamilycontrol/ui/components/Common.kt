package com.lmproduce.lmfamilycontrol.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lmproduce.lmfamilycontrol.ui.theme.LmCard
import com.lmproduce.lmfamilycontrol.ui.theme.LmCardBorder
import com.lmproduce.lmfamilycontrol.ui.theme.LmMuted
import com.lmproduce.lmfamilycontrol.ui.theme.LmWarn

/** Columna de pantalla estándar: scroll vertical y márgenes de 20 dp. */
@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        content = content
    )
}

/** Cabecera estándar de pantalla, con botón de volver opcional. */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("← Volver") }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, color = LmMuted, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** Tarjeta de sección estilo LM Produce. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LmCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, LmCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

/**
 * Aviso visible para superficies previas al login o de vista previa local.
 * Las pantallas posteriores al login NO lo usan: muestran datos reales de
 * Firestore o estados vacíos reales.
 */
@Composable
fun DemoNotice(text: String = "Versión beta: inicia sesión con Google para activar la sincronización real entre dispositivos.") {
    Text(
        text = "🧪 $text",
        color = LmWarn,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}

/** Etiqueta de estado reutilizable. */
@Composable
fun StatusText(text: String, ok: Boolean) {
    Text(
        text = text,
        color = if (ok) MaterialTheme.colorScheme.secondary else LmWarn,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold
    )
}
