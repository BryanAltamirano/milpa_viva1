package com.example.milpaviva.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.milpaviva.data.model.rememberContenido
import com.example.milpaviva.data.model.EnlaceInfo
import com.example.milpaviva.data.model.HospedajeInfo
import com.example.milpaviva.data.model.RutaInfo
import com.example.milpaviva.data.model.imagenAsset
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*
import kotlinx.coroutines.launch

// Sitio oficial de la Alcaldía.
private const val SITIO_ALCALDIA = "https://www.milpa-alta.cdmx.gob.mx/"

// Secciones de Explorar con su clave y nombre: pueblos, rutas, hospedaje, lugares, ferias, cómo llegar y consejos.
private val SECCIONES = listOf(
    "pueblos" to "Pueblos", "rutas" to "Rutas", "hospedaje" to "Hospedaje",
    "lugares" to "Lugares", "ferias" to "Ferias", "llegar" to "Cómo llegar", "consejos" to "Consejos"
)

// Color e ícono de cada sección.
private val COLOR_SECCION = mapOf(
    "pueblos" to GuindaCdmx, "rutas" to Color(0xFF3E8E41), "hospedaje" to Color(0xFF009ED1), "lugares" to Color(0xFFE0561B),
    "ferias" to Color(0xFFC0307A), "llegar" to Color(0xFF1F5C99), "consejos" to Color(0xFFB28E5C)
)
private val ICONO_SECCION = mapOf(
    "pueblos" to Icons.Default.Landscape, "rutas" to Icons.Default.Explore, "hospedaje" to Icons.Default.Hotel, "lugares" to Icons.Default.Place,
    "ferias" to Icons.Default.Celebration, "llegar" to Icons.Default.DirectionsBus, "consejos" to Icons.Default.Lightbulb
)
// Frases que dice Lucho al inicio de cada sección.
private val FRASES_LUCHO = mapOf(
    "pueblos" to "Son 12 pueblos originarios. ¡Cada uno tiene su historia, toca uno para conocerla!",
    "rutas" to "Estas rutas salen del Milpabús, ¡es gratis! Reserva tu lugar con tiempo.",
    "hospedaje" to "¿Te quedas a dormir? Aquí tienes dónde hospedarte.",
    "lugares" to "Las iglesias y capillas de Milpa Alta son del siglo XVI, ¡no te las pierdas!",
    "ferias" to "En Milpa Alta hay fiesta casi todo el año. ¡Checa las fechas!",
    "llegar" to "Llegar es fácil: toca el botón de cada ruta y te llevo con el mapa.",
    "consejos" to "Lleva zapato cómodo, gorra y agua. ¡Y no olvides tu pasaporte!"
)

// Muestra a Lucho con su frase solo si esa sección fue elegida al azar.
@Composable
private fun LuchoAlAzar(clave: String, elegidos: List<String>) {
    if (clave in elegidos) LuchoComenta(FRASES_LUCHO.getValue(clave), Modifier.padding(bottom = 6.dp))
}

// Pantalla Explorar: una sola lista con todas las secciones y una barra de botones para saltar a cada una. Usa el contenido del sitio (o el guardado).
@Composable
fun ExploreScreen(seccionInicial: String? = null, alLlegarASeccion: () -> Unit = {}) {
    val context = LocalContext.current
    val contenido = rememberContenido()
    val activity = context.getActivity()
    val vm: PasaporteViewModel = if (activity != null) viewModel(viewModelStoreOwner = activity) else viewModel()
    val pueblos = vm.pueblos

    var imagenAmpliada by remember { mutableStateOf<ImagenAmpliada?>(null) }
    var nombreFicha by rememberSaveable { mutableStateOf<String?>(null) }

    // Lucho aparece al azar en 3 de las 7 secciones.
    val luchoEn = remember { SECCIONES.map { it.first }.shuffled().take(3) }
    val estadoLista = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // Desplaza la lista hasta la sección pedida.
    fun irA(clave: String) {
        val indice = SECCIONES.indexOfFirst { it.first == clave }
        if (indice >= 0) scope.launch { estadoLista.animateScrollToItem(indice) }
    }

    // Si se llegó desde Inicio con una sección elegida, se desplaza hasta ella.
    LaunchedEffect(seccionInicial) {
        if (seccionInicial != null) {
            kotlinx.coroutines.delay(150)
            irA(seccionInicial)
            alLlegarASeccion()
        }
    }

    Column(Modifier.fillMaxSize().mapaFondo()) {
        EncabezadoInstitucional("Explorar Milpa Alta", "Pueblos, rutas, hospedaje y más")
        // Botones de sección (chips) de colores en la parte superior.
        LazyRow(
            Modifier.fillMaxWidth().background(Pergamino).padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SECCIONES) { (clave, titulo) ->
                val color = COLOR_SECCION.getValue(clave)
                AssistChip(
                    onClick = { irA(clave) }, label = { Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    leadingIcon = { Icon(ICONO_SECCION.getValue(clave), null, tint = Color.White, modifier = Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = color, labelColor = Color.White),
                    border = null
                )
            }
        }

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                Modifier.widthIn(max = 840.dp).fillMaxSize(), state = estadoLista,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Lista de secciones, una tras otra: pueblos, rutas, hospedaje, lugares, ferias, cómo llegar y consejos.
                item(key = "pueblos") {
                    Column {
                        TituloColor("Nuestros 12 pueblos", COLOR_SECCION.getValue("pueblos"), ICONO_SECCION.getValue("pueblos"))
                        Spacer(Modifier.height(8.dp))
                        LuchoAlAzar("pueblos", luchoEn)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(pueblos, key = { it.nombre }) { pueblo ->
                                val info = contenido.infoDe(pueblo.clave)
                                Column(
                                    Modifier.width(150.dp).clip(RoundedCornerShape(16.dp)).background(RutaCrema)
                                        .border(1.5.dp, if (pueblo.visitado) Bosque else DoradoCdmx.copy(alpha = .6f), RoundedCornerShape(16.dp))
                                        .clickable { nombreFicha = pueblo.nombre }
                                ) {
                                    if (info != null) AsyncImage(
                                        model = imagenAsset(info.imagen), contentDescription = pueblo.nombre, contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(100.dp)
                                    )
                                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.Top) {
                                        MapaPin(pueblo.pin, pueblo.visitado, emblema = pueblo.emblema, ancho = 26.dp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(pueblo.nombre, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TintaMapa, maxLines = 3)
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "rutas") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TituloColor("Nuestras Rutas", COLOR_SECCION.getValue("rutas"), ICONO_SECCION.getValue("rutas"))
                        LuchoAlAzar("rutas", luchoEn)
                        contenido.rutas.forEach { ruta -> TarjetaRuta(ruta, contenido, alAmpliar = { imagenAmpliada = it }) }
                        if (contenido.experiencias.isNotEmpty()) {
                            TituloColor("Dónde se hacen las rutas", COLOR_SECCION.getValue("rutas"), Icons.Default.Place)
                            Text("Cada ruta con su lugar, horario, costo y cómo llegar. Agenda con anticipación.", fontSize = 12.sp, color = TintaMapa.copy(alpha = .75f))
                            contenido.experiencias.forEach { e ->
                                TarjetaMapa(Modifier.fillMaxWidth(), borde = GuindaCdmx.copy(alpha = .5f)) { TarjetaExperiencia(e) }
                            }
                        }
                    }
                }

                item(key = "hospedaje") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TituloColor("Dónde hospedarse", COLOR_SECCION.getValue("hospedaje"), ICONO_SECCION.getValue("hospedaje"))
                        LuchoAlAzar("hospedaje", luchoEn)
                        contenido.hospedajes.forEach { h -> TarjetaHospedaje(h, alAmpliar = { imagenAmpliada = it }) }
                    }
                }

                item(key = "lugares") { Column { LuchoAlAzar("lugares", luchoEn); SeccionLugares(contenido.lugares, pueblos) } }

                item(key = "ferias") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TituloColor("Ferias tradicionales", COLOR_SECCION.getValue("ferias"), ICONO_SECCION.getValue("ferias"))
                        LuchoAlAzar("ferias", luchoEn)
                        FeriasTradicionales()
                        Text("Te recomendamos confirmar las fechas con la Alcaldía antes de tu visita.", fontSize = 11.sp, color = TintaMapa.copy(alpha = .65f))
                        LeyendaSimbologia()
                    }
                }

                item(key = "llegar") { Column { LuchoAlAzar("llegar", luchoEn); SeccionComoLlegar() } }

                item(key = "consejos") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TituloColor("Consejos para tu visita", COLOR_SECCION.getValue("consejos"), ICONO_SECCION.getValue("consejos"))
                        LuchoAlAzar("consejos", luchoEn)
                        TarjetaConsejos()
                    }
                }
                item { Spacer(Modifier.height(4.dp)) }

                item(key = "pie") {
                    PieInstitucional(Modifier.layout { medible, restricciones ->
                        val ancho = restricciones.maxWidth + 32.dp.roundToPx()
                        val colocable = medible.measure(restricciones.copy(minWidth = ancho, maxWidth = ancho))
                        layout(colocable.width, colocable.height) { colocable.place(-16.dp.roundToPx(), 0) }
                    })
                }
            }
        }
    }

    nombreFicha?.let { nombre -> pueblos.firstOrNull { it.nombre == nombre }?.let { FichaPuebloDialog(it, onDismiss = { nombreFicha = null }) } }

    imagenAmpliada?.let { imagen ->
        VisorImagen(imagen, onCerrar = { imagenAmpliada = null }) {
            if (imagen.enlaces.isNotEmpty()) BotonesEnlaces(imagen.enlaces, oscuro = true)
        }
    }
}

// Botones con los enlaces de una ruta (por ejemplo, reservar en el sitio o ver el mapa).
@Composable
private fun BotonesEnlaces(enlaces: List<EnlaceInfo>, oscuro: Boolean = false) {
    val context = LocalContext.current
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        enlaces.forEach { enlace ->
            val (texto, icono) = when (enlace.tipo) {
                "ubicacion" -> "Ubicación" to Icons.Default.Place
                "video" -> "Video" to Icons.Default.PlayCircle
                else -> "Facebook" to Icons.Default.Public
            }
            Button(
                onClick = { abrirEnlace(context, enlace.url) },
                colors = ButtonDefaults.buttonColors(containerColor = if (oscuro) Color.White else GuindaCdmx, contentColor = if (oscuro) GuindaCdmx else Color.White),
                shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(icono, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(texto, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

// Tarjeta de una ruta: imagen, descripción, destinos y botones.
@Composable
private fun TarjetaRuta(ruta: RutaInfo, contenido: com.example.milpaviva.data.model.Contenido, alAmpliar: (ImagenAmpliada) -> Unit) {
    val contexto = LocalContext.current
    var expandida by remember { mutableStateOf(false) }
    val ampliar = { alAmpliar(ImagenAmpliada(imagenAsset(ruta.imagen), "Folleto de ${ruta.nombre}", ruta.enlaces)) }

    TarjetaMapa(Modifier.fillMaxWidth(), borde = GuindaCdmx.copy(alpha = .5f)) {
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = ampliar)) {
            AsyncImage(
                model = imagenAsset(ruta.imagen), contentDescription = "Folleto de ${ruta.nombre}",
                contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize()
            )
            Row(
                Modifier.align(Alignment.BottomEnd).padding(8.dp).background(Color.Black.copy(alpha = .6f), RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ZoomIn, null, tint = Color.White, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                Text("Ver folleto completo", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).background(GuindaCdmx, CircleShape), contentAlignment = Alignment.Center) {
                Icon(iconoWeb(ruta.icono), null, tint = Color.White, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(ruta.nombre, style = MaterialTheme.typography.titleMedium, color = TintaMapa, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            ruta.descripcion, fontSize = 13.sp, color = TintaMapa.copy(alpha = .85f), lineHeight = 19.sp,
            maxLines = if (expandida) Int.MAX_VALUE else 3, overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = { expandida = !expandida }, contentPadding = PaddingValues(0.dp)) {
            Text(if (expandida) "Leer menos" else "Leer más", color = GuindaCdmx, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        if (ruta.destinos.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("Destinos de la ruta:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TintaMapa)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ruta.destinos.forEach { d ->
                    TextButton(
                        onClick = {
                            if (d.lat != null && d.lng != null) abrirNavegacion(contexto, d.lat, d.lng, d.nombre)
                            else abrirEnlace(contexto, "geo:0,0?q=" + Uri.encode(d.busqueda.ifEmpty { d.nombre + ", Milpa Alta, CDMX" }))
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Directions, null, tint = GuindaCdmx, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                        Text(d.nombre, color = GuindaCdmx, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f, fill = false))
                        Text("  Cómo llegar", color = TintaMapa.copy(alpha = .6f), fontSize = 11.sp)
                    }
                }
            }
            Text("Confirma horarios y puntos de salida con Turismo antes de ir.", fontSize = 10.sp, color = TintaMapa.copy(alpha = .6f))
            Spacer(Modifier.height(4.dp))
        }
        if (ruta.enlaces.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            BotonesEnlaces(ruta.enlaces)
        }
    }
}

// Tarjeta de un hospedaje: foto, descripción, ubicación, horario, contacto y servicios.
@Composable
private fun TarjetaHospedaje(h: HospedajeInfo, alAmpliar: (ImagenAmpliada) -> Unit) {
    val context = LocalContext.current
    TarjetaMapa(Modifier.fillMaxWidth(), borde = FranjaRosa.copy(alpha = .6f)) {
        AsyncImage(
            model = imagenAsset(h.imagen), contentDescription = h.nombre, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                .clickable { alAmpliar(ImagenAmpliada(imagenAsset(h.imagen), h.nombre)) }
        )
        Spacer(Modifier.height(8.dp))
        Text(h.nombre, style = MaterialTheme.typography.titleMedium, color = GuindaCdmx)
        Text(h.descripcion, fontSize = 13.sp, color = TintaMapa, modifier = Modifier.padding(vertical = 4.dp))
        Text("Ubicación: ${h.ubicacion}", fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
        Text("Horario: ${h.horario}", fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
        Text(h.contacto, fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
        Row(Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            h.servicios.forEach {
                Row(
                    Modifier.clip(RoundedCornerShape(20.dp)).background(PergaminoOscuro).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(iconoWeb(it.icono), null, tint = GuindaCdmx, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(it.texto, fontSize = 11.sp, color = TintaMapa)
                }
            }
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val telefono = Regex("\\d[\\d\\s]{8,}\\d").find(h.contacto)?.value?.filter { it.isDigit() }
            if (telefono != null) OutlinedButton(onClick = { abrirEnlace(context, "tel:$telefono", Intent.ACTION_DIAL) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Llamar", fontSize = 12.sp)
            }
            OutlinedButton(onClick = { abrirEnlace(context, "geo:0,0?q=" + Uri.encode(h.ubicacion)) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Icon(Icons.Default.Directions, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Cómo llegar", fontSize = 12.sp)
            }
        }
    }
}

// Lugares de interés agrupados por pueblo.
@Composable
private fun SeccionLugares(lugares: List<com.example.milpaviva.data.model.LugarInfo>, pueblos: List<Pueblo>) {
    val tipos = listOf("iglesia", "capilla", "restaurante")
    var tipo by rememberSaveable { mutableStateOf("iglesia") }
    var verTodos by rememberSaveable { mutableStateOf(false) }
    val filtrados = lugares.filter { it.tipo == tipo }
    val visibles = if (verTodos) filtrados else filtrados.take(4)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TituloColor("Lugares de interés", COLOR_SECCION.getValue("lugares"), ICONO_SECCION.getValue("lugares"))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tipos.forEach { t ->
                val cantidad = lugares.count { it.tipo == t }
                FilterChip(
                    selected = tipo == t, onClick = { tipo = t; verTodos = false },
                    label = { Text("${etiquetaTipoLugar(t)} ($cantidad)", fontSize = 12.sp) },
                    leadingIcon = { Icon(iconoTipoLugar(t), null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = colorTipoLugar(t), selectedLabelColor = Color.White, selectedLeadingIconColor = Color.White)
                )
            }
        }
        visibles.forEach { lugar ->
            val nombrePueblo = pueblos.firstOrNull { it.clave == lugar.pueblo }?.nombre
            TarjetaLugar(lugar, etiquetaPueblo = nombrePueblo)
        }
        if (filtrados.size > 4) {
            TextButton(onClick = { verTodos = !verTodos }) {
                Text(if (verTodos) "Ver menos" else "Ver los ${filtrados.size}", color = GuindaCdmx, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Indicaciones para llegar a Milpa Alta en transporte público.
@Composable
private fun SeccionComoLlegar() {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TituloColor("Cómo llegar a Milpa Alta", COLOR_SECCION.getValue("llegar"), ICONO_SECCION.getValue("llegar"))
        TarjetaMapa(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.DirectionsBus, null, tint = GuindaCdmx, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp))
                Column {
                    Text("Desde el Cetram Tláhuac", fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 14.sp)
                    Text("Aborda el autobús Ruta 30 (andén 3) o Ruta 21 (andén 2), que llegan a Milpa Alta. Tiempo aproximado: 1 hora.", fontSize = 13.sp, color = TintaMapa.copy(alpha = .85f))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.DirectionsBus, null, tint = GuindaCdmx, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp))
                Column {
                    Text("Desde Taxqueña", fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 14.sp)
                    Text("Aborda el autobús Ruta 81 en el paradero sur (andén M) hacia Milpa Alta. Tiempo aproximado: 1 hora 20 minutos.", fontSize = 13.sp, color = TintaMapa.copy(alpha = .85f))
                }
            }
            Text("Información tomada del folleto turístico; confirma las rutas y horarios vigentes antes de salir.", fontSize = 11.sp, color = TintaMapa.copy(alpha = .6f), modifier = Modifier.padding(top = 8.dp))
        }
        TarjetaMapa(Modifier.fillMaxWidth(), borde = DoradoCdmx) {
            Text("Oficina de Turismo", style = MaterialTheme.typography.titleMedium, color = GuindaCdmx)
            Text("Aguascalientes núm. 82, barrio Santa Martha, Villa Milpa Alta, C.P. 12000.", fontSize = 13.sp, color = TintaMapa, modifier = Modifier.padding(top = 4.dp))
            Text("Teléfono: 55 5862 3150, ext. 1809", fontSize = 13.sp, color = TintaMapa)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { abrirEnlace(context, "tel:+525558623150", Intent.ACTION_DIAL) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Llamar", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { abrirEnlace(context, "geo:0,0?q=" + Uri.encode("Aguascalientes 82, Santa Martha, Villa Milpa Alta")) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(Icons.Default.Directions, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Cómo llegar", fontSize = 12.sp)
                }
            }
        }
    }
}

// Consejos para el visitante.
@Composable
private fun TarjetaConsejos() {
    val consejos = listOf(
        Icons.Default.Hiking to "Usa ropa y calzado cómodos: muchos recorridos son a pie.",
        Icons.Default.WbSunny to "Lleva gorra, agua y algo para el frío: el clima puede cambiar durante el día.",
        Icons.Default.Payments to "Lleva efectivo: en mercados y puestos locales no siempre aceptan tarjeta."
    )
    TarjetaMapa(Modifier.fillMaxWidth()) {
        consejos.forEach { (icono, texto) ->
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icono, null, tint = GuindaCdmx, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(texto, fontSize = 13.sp, color = TintaMapa)
            }
        }
    }
}
