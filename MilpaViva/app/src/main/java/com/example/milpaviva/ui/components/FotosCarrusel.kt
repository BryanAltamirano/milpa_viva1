package com.example.milpaviva.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
// Lista de fotos con carga perezosa (solo dibuja las visibles).
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.milpaviva.ui.theme.*
import java.io.File

// Fila horizontal de fotos pequeñas de una visita. Al tocar una se avisa para abrirla ampliada.
@Composable
fun FotosCarrusel(
    fotos: List<File>,
    modifier: Modifier = Modifier,
    tamano: Dp = 92.dp,
    alTocar: (File) -> Unit
) {
    val estado = rememberLazyListState()
    // Cuántas fotos quedan fuera de la vista a la derecha.
    val faltan by remember(fotos.size) {
        derivedStateOf {
            val ultimoVisible = estado.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            (fotos.size - 1 - ultimoVisible).coerceAtLeast(0)
        }
    }
    // Qué parte del carrusel ya se ha recorrido (para la barra de progreso).
    val avance by remember(fotos.size) {
        derivedStateOf {
            val ultimoVisible = estado.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            if (fotos.isEmpty()) 0f else ((ultimoVisible + 1) / fotos.size.toFloat()).coerceIn(0f, 1f)
        }
    }

    Column(modifier) {
        Box {
            LazyRow(state = estado, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(fotos, key = { it.absolutePath }) { foto ->
                    AsyncImage(
                        model = foto, contentDescription = "Foto de la visita", contentScale = ContentScale.Crop,
                        modifier = Modifier.size(tamano).clip(RoundedCornerShape(12.dp))
                            .border(2.dp, DoradoCdmx, RoundedCornerShape(12.dp)).clickable { alTocar(foto) }
                    )
                }
            }
            // Si hay más fotos a la derecha, muestra un degradado y la etiqueta "+N" con una flecha.
            if (faltan > 0) {
                Box(
                    Modifier.align(Alignment.CenterEnd).height(tamano).width(56.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, RutaCrema)))
                )
                Row(
                    Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)
                        .background(GuindaCdmx, RoundedCornerShape(20.dp)).padding(start = 8.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("+$faltan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Icon(Icons.Default.ChevronRight, "Desliza para ver más", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
        // Barra de progreso del recorrido, solo cuando hay varias fotos.
        if (fotos.size > 3 && (faltan > 0 || avance < 1f || estado.canScrollBackward)) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { avance },
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                color = GuindaCdmx, trackColor = PergaminoOscuro
            )
        }
    }
}
