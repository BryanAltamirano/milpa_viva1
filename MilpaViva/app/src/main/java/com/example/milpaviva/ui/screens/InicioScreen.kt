package com.example.milpaviva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.milpaviva.data.model.AvisoInfo
import com.example.milpaviva.data.model.ContenidoRepo
import com.example.milpaviva.data.model.rememberContenido
import com.example.milpaviva.data.network.MilpaApi
import com.example.milpaviva.data.preferencias.LocalPerfil
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*

// Pantalla de inicio: saludo en náhuatl, accesos al pasaporte, perfil, mapa y Lucho, tarjeta del Milpabús, avisos y botón para explorar.
@Composable
fun InicioScreen(
    alAbrirSeccion: (String) -> Unit,
    alIrAlMapa: () -> Unit,
    alIrALucho: () -> Unit,
    alAbrirPasaporte: () -> Unit,
    alAbrirPerfil: () -> Unit
) {
    val context = LocalContext.current
    val contenido = rememberContenido()
    val nombre = LocalPerfil.current.nombre
    // Aviso que el usuario tocó (para mostrar su detalle).
    var avisoAbierto by remember { mutableStateOf<AvisoInfo?>(null) }

    Column(Modifier.fillMaxSize().mapaFondo()) {
        // Encabezado con logos y saludo personalizado con el nombre.
        EncabezadoInstitucional("Milpa Viva", "Tu guía para recorrer Milpa Alta")

        Column(
            Modifier.widthIn(max = 840.dp).align(Alignment.CenterHorizontally).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text("¡Kuali tonal, $nombre!", style = MaterialTheme.typography.headlineSmall, color = GuindaCdmx, fontWeight = FontWeight.Bold)
                Text("¿Qué quieres hacer hoy?", fontSize = 15.sp, color = TintaMapa.copy(alpha = .8f))
            }

            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(GuindaCdmx).clickable(onClick = alAbrirPasaporte).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Book, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        // Tarjeta grande hacia el pasaporte (fotos y collage).
                        Text("Mi pasaporte", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Sube fotos de tus visitas y crea tu collage", color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Color.White)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PasoPasaporte("1", "Elige un pueblo", Modifier.weight(1f))
                    PasoPasaporte("2", "Sube tus fotos", Modifier.weight(1f))
                    PasoPasaporte("3", "Crea tu collage", Modifier.weight(1f))
                }
                Button(
                    onClick = alAbrirPasaporte, modifier = Modifier.fillMaxWidth().height(48.dp).pulso(), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DoradoCdmx, contentColor = Color.Black)
                ) {
                    Icon(Icons.Filled.AddAPhoto, null); Spacer(Modifier.width(8.dp))
                    Text("Subir fotos y crear collage", fontWeight = FontWeight.Bold)
                }
            }

            TarjetaMapa(Modifier.fillMaxWidth().clickable(onClick = alAbrirPerfil), borde = GuindaCdmx.copy(alpha = .5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Person, null, tint = GuindaCdmx, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        // Acceso al perfil.
                        Text("Mi perfil", fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 15.sp)
                        Text("Tu nombre, tu avance y tus datos", fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = GuindaCdmx)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = alIrAlMapa, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Map, null, tint = GuindaCdmx, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Mapa y rutas", color = GuindaCdmx, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { alAbrirSeccion("llegar") }, modifier = Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Directions, null, tint = GuindaCdmx, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Cómo llegar", color = GuindaCdmx, fontWeight = FontWeight.Bold)
                }
            }

            TarjetaMilpabus(contenido.proxima) {
                MilpaApi.urlSitio("milpabus")?.let { abrirEnlace(context, it) }
            }

            TarjetaMapa(Modifier.fillMaxWidth().clickable(onClick = alIrALucho), borde = GuindaCdmx.copy(alpha = .5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(GuindaCdmx, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.SmartToy, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        // Acceso a Lucho IA.
                        Text("Pregúntale a Lucho", fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 15.sp)
                        Text("Tu guía virtual: dónde comer, qué visitar, cuándo son las ferias...", fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = GuindaCdmx)
                }
            }

            // Carrusel de avisos y noticias; cada uno abre una ventana con su detalle y enlace.
            if (contenido.avisos.isNotEmpty()) {
                Column {
                    TituloSeccion("Avisos y noticias")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(contenido.avisos) { aviso ->
                            Column(
                                modifier = Modifier.width(260.dp).height(130.dp).clip(RoundedCornerShape(16.dp))
                                    .background(colorDeAviso(aviso.color)).clickable { avisoAbierto = aviso }.padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(shape = RoundedCornerShape(6.dp), color = Color.Black.copy(alpha = 0.28f)) {
                                    Text(aviso.etiqueta, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Text(aviso.titulo, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { alAbrirSeccion("rutas") }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DoradoCdmx)
            ) {
                Icon(Icons.Filled.Explore, null); Spacer(Modifier.width(8.dp))
                // Botón para ir a Explorar.
                Text("Explorar rutas, pueblos y hospedaje", fontWeight = FontWeight.Bold)
            }

            // Aviso de red si no se pudo actualizar el contenido.
            if (ContenidoRepo.avisoRed.isNotEmpty()) {
                Text(ContenidoRepo.avisoRed, fontSize = 11.sp, color = TintaMapa.copy(alpha = .65f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    // Ventana con el detalle del aviso y botón para abrir su enlace.
    avisoAbierto?.let { aviso ->
        AlertDialog(
            onDismissRequest = { avisoAbierto = null },
            containerColor = RutaCrema,
            icon = { Icon(Icons.Filled.Campaign, null, tint = colorDeAviso(aviso.color)) },
            title = { Text(aviso.titulo, color = GuindaCdmx, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    Text(aviso.etiqueta, fontWeight = FontWeight.Bold, color = colorDeAviso(aviso.color), fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(aviso.texto.ifEmpty { "Consulta los detalles y más noticias en el sitio oficial de la Alcaldía Milpa Alta." }, color = TintaMapa, fontSize = 14.sp)
                }
            },
            confirmButton = {
                Button(onClick = { abrirEnlace(context, aviso.enlace.ifEmpty { "https://www.milpa-alta.cdmx.gob.mx/" }); avisoAbierto = null }, colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) {
                    Icon(Icons.Filled.OpenInNew, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Abrir sitio")
                }
            },
            dismissButton = { TextButton(onClick = { avisoAbierto = null }) { Text("Cerrar", color = TintaMapa) } }
        )
    }
}

// Tarjeta del Milpabús: próxima salida, ocupación y fecha límite de reservación, con botón para reservar en el sitio.
@Composable
private fun TarjetaMilpabus(proxima: com.example.milpaviva.data.model.ProximaSalida?, alReservar: () -> Unit) {
    val forma = RoundedCornerShape(18.dp)
    Column(Modifier.fillMaxWidth().clip(forma).background(GuindaCdmx).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.DirectionsBus, null, tint = Color.White, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
            Text("Milpabus", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        if (proxima != null) {
            Text("Próxima salida", color = Color.White.copy(alpha = .85f), fontSize = 12.sp)
            if (proxima.ruta.isNotEmpty()) Text(proxima.ruta, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(proxima.fecha, color = Color.White, fontSize = 14.sp)
            Text("${proxima.ocupados} de ${proxima.capacidad} lugares reservados", color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
            if (proxima.reservaHasta.isNotEmpty()) Text("Reserva hasta el ${proxima.reservaHasta}", color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
            if (proxima.estado.isNotEmpty()) Text(proxima.estado, color = DoradoCdmx, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        } else {
            Text("Consulta el calendario de salidas, sus rutas y los lugares disponibles.", color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
        }
        if (MilpaApi.urlSitio("milpabus") != null) {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = alReservar, shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = GuindaCdmx)
            ) { Text("Reservar mi lugar", fontWeight = FontWeight.Bold) }
        }
    }
}

// Color del aviso según el nombre de color que manda el sitio.
private fun colorDeAviso(nombre: String): Color = when (nombre) {
    "azul" -> AzulPlaca
    "rojo" -> PinRojo
    "verde" -> Bosque
    "magenta" -> PinMagenta
    "dorado" -> DoradoCdmx
    else -> GuindaCdmx
}

// Paso numerado de la guía rápida del pasaporte.
@Composable
private fun PasoPasaporte(numero: String, texto: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .16f)).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(24.dp).background(DoradoCdmx, CircleShape), contentAlignment = Alignment.Center) {
            Text(numero, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Text(texto, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
    }
}
