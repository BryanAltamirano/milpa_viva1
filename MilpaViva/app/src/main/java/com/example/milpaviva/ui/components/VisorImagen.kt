package com.example.milpaviva.ui.components

import androidx.compose.foundation.background
// Doble toque: alterna entre tamaño normal y ampliado.
import androidx.compose.foundation.gestures.detectTapGestures
// Pellizco y arrastre: cambia el zoom y mueve la imagen sin salirse de sus bordes.
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.milpaviva.data.model.EnlaceInfo

// Imagen que se mostrará ampliada: su origen (archivo o dirección), una descripción y, si los tiene, enlaces relacionados.
data class ImagenAmpliada(val modelo: Any, val descripcion: String, val enlaces: List<EnlaceInfo> = emptyList())

// Visor a pantalla completa con zoom: se acerca pellizcando (de 1x a 6x), se mueve arrastrando y con doble toque se amplía o se restablece. Tiene botón para cerrar y un espacio inferior (pie) para contenido extra.
@Composable
fun VisorImagen(imagen: ImagenAmpliada, onCerrar: () -> Unit, pie: @Composable ColumnScope.() -> Unit = {}) {
    // Zoom actual y desplazamiento de la imagen.
    var escala by remember { mutableFloatStateOf(1f) }
    var desplazamiento by remember { mutableStateOf(Offset.Zero) }

    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val anchoPx = constraints.maxWidth.toFloat()
                val altoPx = constraints.maxHeight.toFloat()

                AsyncImage(
                    model = imagen.modelo,
                    contentDescription = imagen.descripcion,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onDoubleTap = {
                                if (escala > 1f) { escala = 1f; desplazamiento = Offset.Zero } else escala = 2.5f
                            })
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, arrastre, zoom, _ ->
                                escala = (escala * zoom).coerceIn(1f, 6f)
                                val limiteX = anchoPx * (escala - 1f) / 2f
                                val limiteY = altoPx * (escala - 1f) / 2f
                                desplazamiento = Offset(
                                    (desplazamiento.x + arrastre.x * escala).coerceIn(-limiteX, limiteX),
                                    (desplazamiento.y + arrastre.y * escala).coerceIn(-limiteY, limiteY)
                                )
                            }
                        }
                        .graphicsLayer { scaleX = escala; scaleY = escala; translationX = desplazamiento.x; translationY = desplazamiento.y }
                )
            }

            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Barra superior con el botón de cerrar y la instrucción de uso.
                IconButton(onClick = onCerrar) { Icon(Icons.Default.Close, "Cerrar", tint = Color.White) }
                Text(
                    "Pellizca para acercar · doble toque para ampliar", color = Color.White.copy(alpha = .85f),
                    fontSize = 12.sp, textAlign = TextAlign.Start, modifier = Modifier.weight(1f)
                )
            }
            Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, content = pie)
        }
    }
}
