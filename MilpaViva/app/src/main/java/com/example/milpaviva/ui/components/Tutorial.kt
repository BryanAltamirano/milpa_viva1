package com.example.milpaviva.ui.components

// El contenido del paso se desliza hacia adelante o hacia atrás al cambiar.
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.milpaviva.ui.theme.*

// Un paso del tutorial: ícono, color, título y explicación.
private data class PasoTutorial(val icono: ImageVector, val color: Color, val titulo: String, val texto: String)

// Los 7 pasos del tutorial inicial de Lucho: pasaporte, fotos, terminar visita, mapa, explorar, Lucho IA y reporte.
private val PASOS = listOf(
    PasoTutorial(Icons.Default.MenuBook, GuindaCdmx, "Tu Pasaporte",
        "Aquí viven los 12 pueblos originarios de Milpa Alta. Cada vez que visites uno, toca su tarjeta y toma fotos para conseguir su sello."),
    PasoTutorial(Icons.Default.PhotoCamera, FranjaAzul, "Toma tus fotos",
        "Puedes tomar todas las fotos que quieras en cada pueblo. Se guardan en tu Libro de Expedición y también en la galería de tu teléfono."),
    PasoTutorial(Icons.Default.AutoAwesome, FranjaRosa, "Termina tu visita",
        "Cuando acabes de recorrer un pueblo, toca «Terminar visita» y yo armo un collage con tus fotos, listo para compartir."),
    PasoTutorial(Icons.Default.Map, FranjaVerde, "El mapa",
        "Toca los pines para conocer cada pueblo. Abre el mapa completo para acercarte con los dedos y recorrerlo con calma."),
    PasoTutorial(Icons.Default.Explore, FranjaNaranja, "Explorar",
        "Rutas, hospedaje, ferias y consejos para tu visita, con la misma información de la página de la Alcaldía."),
    PasoTutorial(Icons.Default.SmartToy, AzulPlaca, "Pregúntame a mí",
        "En Lucho IA puedes preguntarme lo que quieras sobre Milpa Alta: qué comer, qué visitar o cómo es cada ruta."),
    PasoTutorial(Icons.Default.Description, BosqueOscuro, "Reporte para la Alcaldía",
        "En el Libro de Expedición puedes generar un reporte en PDF con todas tus visitas, listo para imprimir.")
)

// Tutorial a pantalla completa que se muestra la primera vez. Se puede saltar; al terminar se marca como visto.
@Composable
fun TutorialLucho(onTerminar: () -> Unit) {
    // Paso actual (se conserva si se gira la pantalla).
    var paso by rememberSaveable { mutableIntStateOf(0) }
    val actual = PASOS[paso]
    val esUltimo = paso == PASOS.lastIndex

    Dialog(onDismissRequest = onTerminar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Pergamino) {
            Column(
                Modifier.fillMaxSize().systemBarsPadding().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (!esUltimo) TextButton(onClick = onTerminar) { Text("Saltar", color = TintaMapa) }
                    else Spacer(Modifier.height(48.dp))
                }

                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = paso,
                        transitionSpec = {
                            val haciaAdelante = targetState > initialState
                            (slideInHorizontally(tween(300)) { if (haciaAdelante) it / 2 else -it / 2 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(300)) { if (haciaAdelante) -it / 2 else it / 2 } + fadeOut(tween(200)))
                        },
                        label = "paso"
                    ) { indice ->
                        val p = PASOS[indice]
                        Column(
                            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LuchoAnimado(tamano = 150.dp)
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.size(56.dp).background(p.color, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(p.icono, null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(p.titulo, style = MaterialTheme.typography.headlineMedium, color = GuindaCdmx, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                p.texto, fontSize = 16.sp, lineHeight = 24.sp, color = TintaMapa, textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 480.dp).padding(horizontal = 8.dp)
                            )
                        }
                    }
                }

                Row(Modifier.padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Puntos indicadores; el del paso actual se alarga.
                    PASOS.indices.forEach { i ->
                        val ancho by animateDpAsState(if (i == paso) 22.dp else 8.dp, label = "punto")
                        Box(Modifier.height(8.dp).width(ancho).background(if (i == paso) actual.color else PergaminoOscuro, RoundedCornerShape(4.dp)))
                    }
                }

                Row(Modifier.fillMaxWidth().widthIn(max = 480.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Botones Atrás y Siguiente (en el último paso dice "¡Empezar!").
                    if (paso > 0) OutlinedButton(onClick = { paso-- }, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) {
                        Text("Atrás", color = TintaMapa)
                    }
                    Button(
                        onClick = { if (esUltimo) onTerminar() else paso++ },
                        Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)
                    ) { Text(if (esUltimo) "¡Empezar!" else "Siguiente", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
