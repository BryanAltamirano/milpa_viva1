package com.example.milpaviva.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.milpaviva.R
import com.example.milpaviva.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random


// Lucho, la mascota de la Alcaldía, animado: rebota y se balancea de forma continua.
@Composable
fun LuchoAnimado(modifier: Modifier = Modifier, tamano: Dp = 120.dp) {
    val transicion = rememberInfiniteTransition(label = "lucho")
    val rebote by transicion.animateFloat(
        initialValue = 0f, targetValue = -10f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "rebote"
    )
    val giro by transicion.animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse), label = "giro"
    )
    Image(
        painter = painterResource(R.drawable.lucho),
        contentDescription = "Lucho, la mascota de la Alcaldía",
        modifier = modifier.size(tamano).graphicsLayer { translationY = rebote * density; rotationZ = giro }
    )
}

// Globo de texto de Lucho: aparece con un pequeño rebote cada vez que cambia el texto.
@Composable
fun GloboLucho(texto: String, modifier: Modifier = Modifier) {
    val escala = remember { Animatable(0.85f) }
    LaunchedEffect(texto) { escala.snapTo(0.85f); escala.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) }
    Text(
        text = texto, fontSize = 13.sp, color = TintaMapa,
        modifier = modifier.graphicsLayer { scaleX = escala.value; scaleY = escala.value }
            .background(MarfilCdmx, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

// Celebración al ganar el sello de un pueblo: confeti de colores, Lucho y el mensaje. Se cierra solo a los 2.4 segundos o al tocar.
@Composable
fun SelloAnimado(pueblo: String, onFin: () -> Unit) {
    val escala = remember { Animatable(0f) }
    val confeti = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        escala.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) { confeti.animateTo(1f, tween(2000, easing = LinearEasing)) }
    LaunchedEffect(Unit) { delay(2400); onFin() }

    val colores = remember { listOf(FranjaRojo, FranjaVerde, FranjaAzul, FranjaNaranja, FranjaRosa) }
    // 40 partículas de confeti con posición y velocidad fijas por número (siempre se ven igual).
    val particulas = remember { List(40) { i -> Triple(Random(i).nextFloat(), Random(i + 100).nextFloat(), colores[i % colores.size]) } }

    Dialog(onDismissRequest = onFin, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onFin() },
            contentAlignment = Alignment.Center
        ) {
            // Dibujo del confeti cayendo y desvaneciéndose.
            Canvas(Modifier.fillMaxSize()) {
                particulas.forEachIndexed { i, (px, vel, color) ->
                    val y = confeti.value * (0.7f + vel) * size.height * 1.1f - 40f
                    val x = size.width * px + sin(confeti.value * 7f + i) * 24f
                    drawCircle(color.copy(alpha = (1f - confeti.value).coerceIn(0f, 1f)), 8f + (i % 3) * 4f, Offset(x, y))
                }
            }
            Column(
                Modifier.graphicsLayer { scaleX = escala.value; scaleY = escala.value }
                    .background(RutaCrema, RoundedCornerShape(24.dp)).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LuchoAnimado(tamano = 110.dp)
                Text("¡Sello conseguido!", style = MaterialTheme.typography.headlineMedium, color = GuindaCdmx, textAlign = TextAlign.Center)
                Text(pueblo, fontWeight = FontWeight.SemiBold, color = TintaMapa, textAlign = TextAlign.Center)
            }
        }
    }
}
