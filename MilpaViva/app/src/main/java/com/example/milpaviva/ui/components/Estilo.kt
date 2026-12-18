package com.example.milpaviva.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.milpaviva.ui.theme.*


// Efecto de entrada: el elemento aparece con un fundido subiendo un poco. Solo ocurre la primera vez que se muestra.
fun Modifier.aparece(retraso: Int = 0): Modifier = composed {
    var yaSeVio by rememberSaveable { mutableStateOf(false) }
    val avance = remember { Animatable(if (yaSeVio) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!yaSeVio) { avance.animateTo(1f, tween(350, delayMillis = retraso, easing = FastOutSlowInEasing)); yaSeVio = true }
    }
    val px = with(LocalDensity.current) { 28.dp.toPx() }
    graphicsLayer { alpha = avance.value; translationY = (1f - avance.value) * px }
}

// Efecto de latido suave para llamar la atención sobre un botón.
fun Modifier.pulso(): Modifier = composed {
    val transicion = rememberInfiniteTransition(label = "pulso")
    val escala by transicion.animateFloat(1f, 1.04f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "escala")
    graphicsLayer { scaleX = escala; scaleY = escala }
}

// Título de sección: barra de color con un ícono circular y el texto.
@Composable
fun TituloColor(texto: String, color: Color, icono: ImageVector, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().aparece().clip(RoundedCornerShape(14.dp)).background(color).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).background(Color.White.copy(alpha = .22f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icono, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(texto, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// Lucho (la mascota) con un globo de texto que dice una frase.
@Composable
fun LuchoComenta(frase: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().aparece(), verticalAlignment = Alignment.CenterVertically) {
        LuchoAnimado(tamano = 64.dp)
        Spacer(Modifier.width(8.dp))
        GloboLucho(frase, Modifier.weight(1f, fill = false))
    }
}

// Tres pasos del pasaporte: elige un pueblo, sube tus fotos, crea tu collage.
@Composable
fun PasosPasaporte(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("1" to "Elige un pueblo", "2" to "Sube tus fotos", "3" to "Crea tu collage").forEachIndexed { i, (n, t) ->
            Column(
                Modifier.weight(1f).aparece(retraso = 120 * i).clip(RoundedCornerShape(12.dp)).background(GuindaCdmx).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(26.dp).background(DoradoCdmx, CircleShape), contentAlignment = Alignment.Center) {
                    Text(n, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(t, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
