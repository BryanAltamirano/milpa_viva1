package com.example.milpaviva.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import com.example.milpaviva.data.model.rememberContenido
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Satellite
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.milpaviva.data.model.MapaIlustrado
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*

// Datos de un pueblo tocado en el mapa (para avisar a otras pantallas).
data class PuebloUbicacion(val id: Int, val nombre: String, val zona: String, val especialidad: String, val colorZona: Color, val visitado: Boolean)

// Tamaño del mapa ilustrado y conversión de las coordenadas del dibujo a dp.
private const val MAPA_ANCHO_DP = 900f
private const val ESCALA = MAPA_ANCHO_DP / MapaIlustrado.ANCHO
private val MAPA_ALTO_DP = (MapaIlustrado.ALTO * ESCALA).dp
private val NAVY = Color(0xFF14213D)

// Convierte una coordenada del dibujo a dp.
private fun aDp(valor: Float, origen: Float): Dp = ((valor - origen) * ESCALA).dp

// Pantalla del mapa: alterna entre el mapa ilustrado y el mapa real (OpenStreetMap/Esri). Al tocar un pin se muestra una ficha corta del pueblo.
@Composable
fun MapScreen(onPuebloMapClick: (PuebloUbicacion) -> Unit = {}) {
    val context = LocalContext.current
    val activity = context.getActivity()
    val vm: PasaporteViewModel = if (activity != null) viewModel(viewModelStoreOwner = activity) else viewModel()
    val pueblos = vm.pueblos
    val fotos = vm.fotosPorPueblo
    val haptic = LocalHapticFeedback.current

    val mapa = remember { MapaIlustrado.cargar(context) }
    val contenido = rememberContenido()

    // Estado: pueblo seleccionado, ficha abierta, pantalla completa, modo real y satélite.
    var nombreSeleccionado by rememberSaveable { mutableStateOf<String?>(null) }
    var nombreFicha by rememberSaveable { mutableStateOf<String?>(null) }
    var pantallaCompleta by rememberSaveable { mutableStateOf(false) }
    var modoReal by rememberSaveable { mutableStateOf(false) }
    var satelite by rememberSaveable { mutableStateOf(false) }

    val seleccionado = pueblos.firstOrNull { it.nombre == nombreSeleccionado }

    // Al tocar un pueblo: vibra, lo selecciona (o lo deselecciona si ya lo estaba) y avisa.
    val alTocarPueblo: (Pueblo) -> Unit = { pueblo ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        nombreSeleccionado = if (nombreSeleccionado == pueblo.nombre) null else pueblo.nombre
        onPuebloMapClick(PuebloUbicacion(pueblos.indexOf(pueblo) + 1, pueblo.nombre, pueblo.tipo, pueblo.descripcion, pueblo.pin, pueblo.visitado))
    }

    Column(Modifier.fillMaxSize().mapaFondo()) {
        EncabezadoInstitucional("Mapa de Milpa Alta", "Toca un pueblo para conocerlo")

        SelectorVistaMapa(modoReal = modoReal, onCambiar = { modoReal = it }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).align(Alignment.CenterHorizontally))

        // Mapa ilustrado: Lucho con un globo, el mapa que se desplaza y botón de pantalla completa.
        if (!modoReal) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 840.dp).fillMaxSize().verticalScroll(rememberScrollState())) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LuchoAnimado(tamano = 72.dp)
                            Spacer(Modifier.width(8.dp))
                            GloboLucho("¡Toca el pin de un pueblo y te cuento qué puedes visitar!")
                        }
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).border(1.5.dp, DoradoCdmx, RoundedCornerShape(18.dp))) {
                            Box(Modifier.horizontalScroll(rememberScrollState())) {
                                MapaIlustradoVista(mapa, pueblos, nombreSeleccionado, alTocarPueblo)
                            }
                        }
                        Button(
                            onClick = { pantallaCompleta = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)
                        ) {
                            Icon(Icons.Default.Fullscreen, null); Spacer(Modifier.width(8.dp))
                            Text("Ver mapa completo", fontWeight = FontWeight.Bold)
                        }
                    }
                    PieInstitucional()
                }
                Box(Modifier.align(Alignment.BottomCenter).widthIn(max = 840.dp).fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                    seleccionado?.let { FichaCorta(it, fotos[it.nombre].orEmpty().size, contenido, onCerrar = { alTocarPueblo(it) }) { nombreFicha = it.nombre } }
                }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                ContenidoMapaReal(
                    pueblos = pueblos, contenido = contenido, seleccionado = seleccionado, satelite = satelite,
                    onSatelite = { satelite = it }, alTocarPueblo = alTocarPueblo,
                    fotos = fotos, onConocer = { nombreFicha = it.nombre }, onPantallaCompleta = { pantallaCompleta = true }
                )
            }
        }
    }

    if (pantallaCompleta) {
        MapaCompletoDialog(
            mapa = mapa, pueblos = pueblos, contenido = contenido, seleccionado = seleccionado, fotos = fotos,
            modoReal = modoReal, onCambiarModo = { modoReal = it }, satelite = satelite, onSatelite = { satelite = it },
            onTocarPueblo = alTocarPueblo, onConocer = { nombreFicha = it.nombre }, onCerrar = { pantallaCompleta = false }
        )
    }
    nombreFicha?.let { nombre -> pueblos.firstOrNull { it.nombre == nombre }?.let { FichaPuebloDialog(it, onDismiss = { nombreFicha = null }) } }
}

// Selector para cambiar entre mapa ilustrado y mapa real.
@Composable
private fun SelectorVistaMapa(modoReal: Boolean, onCambiar: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(24.dp)).background(RutaCrema).border(1.5.dp, DoradoCdmx, RoundedCornerShape(24.dp)).padding(3.dp)) {
        listOf(false to "Mapa ilustrado", true to "Mapa real").forEach { (esReal, texto) ->
            val activo = modoReal == esReal
            Row(
                Modifier.clip(RoundedCornerShape(20.dp)).background(if (activo) GuindaCdmx else Color.Transparent)
                    .clickable { onCambiar(esReal) }.padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (esReal) Icons.Default.Public else Icons.Default.Palette, null, tint = if (activo) Color.White else GuindaCdmx, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(texto, color = if (activo) Color.White else GuindaCdmx, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

// Mapa real con aviso si no hay internet, botón de satélite y ficha del pueblo elegido.
@Composable
private fun ContenidoMapaReal(
    pueblos: List<Pueblo>, contenido: com.example.milpaviva.data.model.Contenido, seleccionado: Pueblo?, satelite: Boolean,
    onSatelite: (Boolean) -> Unit, alTocarPueblo: (Pueblo) -> Unit,
    fotos: Map<String, List<java.io.File>>, onConocer: (Pueblo) -> Unit, onPantallaCompleta: (() -> Unit)?, onCerrar: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val conInternet = remember { hayInternet(context) }
    Box(Modifier.fillMaxSize()) {
        MapaRealVista(Modifier.fillMaxSize(), pueblos, contenido, seleccionado, satelite, alTocarPueblo)

        if (onCerrar != null) {
            IconButton(
                onClick = onCerrar,
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp).size(40.dp).background(GuindaCdmx, CircleShape)
            ) { Icon(Icons.Default.Close, "Cerrar mapa", tint = Color.White) }
        } else if (onPantallaCompleta != null) {
            IconButton(
                onClick = onPantallaCompleta,
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp).size(40.dp).background(GuindaCdmx, CircleShape)
            ) { Icon(Icons.Default.Fullscreen, "Ver mapa en pantalla completa", tint = Color.White) }
        }

        Row(
            Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(20.dp)).background(RutaCrema.copy(alpha = .95f))
                .border(1.dp, DoradoCdmx, RoundedCornerShape(20.dp)).clickable { onSatelite(!satelite) }.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (satelite) Icons.Default.Map else Icons.Default.Satellite, null, tint = GuindaCdmx, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (satelite) "Ver calles" else "Ver satélite", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GuindaCdmx)
        }

        if (!conInternet) {
            Text(
                "Sin internet: el mapa real necesita conexión. Prueba el mapa ilustrado.",
                color = Color.White, fontSize = 12.sp, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp, start = 16.dp, end = 16.dp)
                    .background(GuindaCdmx.copy(alpha = .92f), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Text(
            if (satelite) "Imágenes © Esri, Maxar, Earthstar Geographics" else "Mapa © Esri, HERE, Garmin, OpenStreetMap contributors", fontSize = 9.sp, color = TintaMapa,
            modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).background(Color.White.copy(alpha = .75f), RoundedCornerShape(6.dp)).padding(horizontal = 5.dp, vertical = 2.dp)
        )

        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 22.dp)) {
            AnimatedVisibility(visible = seleccionado != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                seleccionado?.let { FichaCorta(it, fotos[it.nombre].orEmpty().size, contenido, onCerrar = { alTocarPueblo(it) }) { onConocer(it) } }
            }
        }
    }
}

// Ficha corta sobre el mapa: foto, resumen, experiencias, lugares y botón "Conocer el pueblo".
@Composable
private fun FichaCorta(pueblo: Pueblo, totalFotos: Int, contenido: com.example.milpaviva.data.model.Contenido, onCerrar: () -> Unit = {}, onConocer: () -> Unit) {
    val context = LocalContext.current
    val rutas = remember(pueblo.clave, contenido) { contenido.rutasDe(pueblo.clave) }
    val experiencias = remember(pueblo.clave, contenido) { contenido.experienciasDe(pueblo.clave) }
    val total = rutas.size + experiencias.size
    val ubicacion = contenido.ubicaciones[pueblo.clave]
    var verRutas by remember(pueblo.clave) { mutableStateOf(false) }

    TarjetaMapa(Modifier.fillMaxWidth().heightIn(max = 430.dp), borde = GuindaCdmx) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MapaPin(pueblo.pin, pueblo.visitado, emblema = pueblo.emblema, ancho = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(pueblo.nombre, style = MaterialTheme.typography.titleMedium, color = TintaMapa)
                    pueblo.feria?.let { Text("Feria: ${it.mes}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = it.color) }
                }
                IconButton(onClick = onCerrar, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Close, "Cerrar", tint = TintaMapa) }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pueblo.simbolos.forEach { SimboloChip(it) } }
            Text(
                if (totalFotos == 0) "Aún sin fotos · ve al Pasaporte para empezar tu visita"
                else "$totalFotos ${if (totalFotos == 1) "foto guardada" else "fotos guardadas"}",
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                color = if (totalFotos == 0) TintaMapa.copy(alpha = .6f) else BosqueOscuro,
                modifier = Modifier.padding(top = 6.dp)
            )

            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onConocer, colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx),
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.MenuBook, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                    Text("Conocer el pueblo", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                if (ubicacion != null) OutlinedButton(
                    onClick = { abrirNavegacion(context, ubicacion.first, ubicacion.second, pueblo.nombre) },
                    shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Directions, null, tint = GuindaCdmx, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp))
                    Text("Cómo llegar", color = GuindaCdmx, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            OutlinedButton(
                onClick = { verRutas = !verRutas }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Explore, null, tint = GuindaCdmx, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                Text("Rutas turísticas de este pueblo ($total)", color = GuindaCdmx, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Icon(if (verRutas) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = GuindaCdmx)
            }
            if (verRutas) {
                if (total == 0) {
                    Text("Todavía no hay rutas turísticas registradas en este pueblo.", fontSize = 12.sp, color = TintaMapa.copy(alpha = .7f), modifier = Modifier.padding(top = 8.dp))
                }
                experiencias.forEach { e -> TarjetaExperiencia(e, Modifier.padding(top = 10.dp)) }
                rutas.forEach { (ruta, destinos) ->
                    Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                        Text(ruta.nombre, fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 13.sp)
                        Text(ruta.descripcion, fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f), maxLines = 3, overflow = TextOverflow.Ellipsis)
                        destinos.forEach { d ->
                            TextButton(
                                onClick = {
                                    if (d.lat != null && d.lng != null) abrirNavegacion(context, d.lat, d.lng, d.nombre)
                                    else abrirEnlace(context, "geo:0,0?q=" + android.net.Uri.encode(d.busqueda.ifEmpty { d.nombre + ", Milpa Alta, CDMX" }))
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Directions, null, tint = GuindaCdmx, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                                Text("Cómo llegar a ${d.nombre}", color = GuindaCdmx, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tarjeta de una experiencia (taller, recorrido, etc.) con días, horario, costo y contacto.
@Composable
internal fun TarjetaExperiencia(e: com.example.milpaviva.data.model.ExperienciaInfo, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier.fillMaxWidth()) {
        Text(e.nombre, fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 13.sp)
        if (e.estado == "por_activar") Text("Próximamente: confirma disponibilidad con Turismo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GuindaCdmx)
        if (e.estado == "confirmar") Text("Dato de la Alcaldía y la prensa: confirma horarios con Turismo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GuindaCdmx)
        if (e.espacio.isNotEmpty() && e.espacio != e.nombre) Text(e.espacio, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TintaMapa)
        if (e.descripcion.isNotEmpty()) Text(e.descripcion, fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
        if (e.ubicacion.isNotEmpty()) Text("Dónde: ${e.ubicacion}", fontSize = 12.sp, color = TintaMapa)
        val horario = listOf(e.dias, e.horario).filter { it.isNotEmpty() }.joinToString(" · ")
        if (horario.isNotEmpty()) Text("Horario: $horario", fontSize = 12.sp, color = TintaMapa)
        if (e.costo.isNotEmpty()) Text("Costo: ${e.costo}", fontSize = 12.sp, color = TintaMapa)
        if (e.contacto.isNotEmpty()) Text("Informes y reservaciones: ${e.contacto}", fontSize = 12.sp, color = TintaMapa)
        if (e.notas.isNotEmpty()) Text(e.notas, fontSize = 11.sp, color = TintaMapa.copy(alpha = .7f))
        if (e.sitios.isNotEmpty()) Text("Se recorre: ${e.sitios.joinToString(", ")}", fontSize = 11.sp, color = TintaMapa.copy(alpha = .7f))
        val busqueda = listOf(e.espacio, e.ubicacion).filter { it.isNotEmpty() }.joinToString(", ") + ", Milpa Alta, CDMX"
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(
                onClick = { abrirEnlace(context, "geo:0,0?q=" + android.net.Uri.encode(busqueda)) },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Icon(Icons.Default.Directions, null, tint = GuindaCdmx, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                Text("Cómo llegar", color = GuindaCdmx, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            if (e.contacto.isNotEmpty()) TextButton(
                onClick = { abrirEnlace(context, "tel:" + e.contacto.filter { it.isDigit() }) },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                Icon(Icons.Default.Call, null, tint = GuindaCdmx, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                Text("Llamar", color = GuindaCdmx, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

// Dibuja el mapa ilustrado: fondo, caminos, árboles y los pines tocables de los pueblos.
@Composable
private fun MapaIlustradoVista(mapa: MapaIlustrado, pueblos: List<Pueblo>, seleccionado: String?, alTocar: (Pueblo) -> Unit) {
    Box(Modifier.width(MAPA_ANCHO_DP.dp).height(MAPA_ALTO_DP)) {
        Canvas(Modifier.fillMaxSize()) { dibujarFondo(mapa) }

        Text(
            "Teutli", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = BosqueOscuro,
            modifier = Modifier.offset(aDp(895f, MapaIlustrado.X0), aDp(595f, MapaIlustrado.Y0))
        )

        mapa.pines.forEach { pin ->
            val pueblo = pueblos.firstOrNull { it.clave == pin.clave } ?: return@forEach
            val elegido = seleccionado == pueblo.nombre
            val tamano = 38.dp

            Box(
                Modifier.offset(aDp(pin.x, MapaIlustrado.X0) - tamano / 2, aDp(pin.y, MapaIlustrado.Y0) - tamano / 2)
                    .clickable { alTocar(pueblo) }
            ) {
                MapaPin(color = if (elegido) GuindaCdmx else FranjaRojo, activo = pueblo.visitado, emblema = pueblo.emblema, ancho = tamano)
            }

            val anchoEtiqueta = 110.dp
            val xTexto = aDp(pin.x + pin.dx, MapaIlustrado.X0)
            val xEtiqueta = when (pin.ancla) {
                "end" -> xTexto - anchoEtiqueta
                "start" -> xTexto
                else -> xTexto - anchoEtiqueta / 2
            }
            Text(
                text = pin.linea1 + "\n" + pin.linea2,
                fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 13.sp,
                color = if (elegido) Color.White else NAVY,
                style = if (elegido) TextStyle() else TextStyle(shadow = Shadow(Color.White, Offset.Zero, 10f)),
                textAlign = when (pin.ancla) { "end" -> TextAlign.End; "start" -> TextAlign.Start; else -> TextAlign.Center },
                modifier = Modifier
                    .offset(xEtiqueta, aDp(pin.y + pin.dy, MapaIlustrado.Y0) - 12.dp)
                    .width(anchoEtiqueta)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (elegido) GuindaCdmx else Color.Transparent)
                    .padding(horizontal = 3.dp)
            )
        }
    }
}

// Mapa a pantalla completa con zoom y botón de reinicio.
@Composable
private fun MapaCompletoDialog(
    mapa: MapaIlustrado, pueblos: List<Pueblo>, contenido: com.example.milpaviva.data.model.Contenido,
    seleccionado: Pueblo?, fotos: Map<String, List<java.io.File>>,
    modoReal: Boolean, onCambiarModo: (Boolean) -> Unit, satelite: Boolean, onSatelite: (Boolean) -> Unit,
    onTocarPueblo: (Pueblo) -> Unit, onConocer: (Pueblo) -> Unit, onCerrar: () -> Unit
) {
    var reinicio by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Pergamino) {
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.background(GuindaCdmx).statusBarsPadding()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCerrar) { Icon(Icons.Default.Close, "Cerrar mapa", tint = Color.White) }
                        Text("Mapa completo", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (!modoReal) IconButton(onClick = { reinicio++ }) { Icon(Icons.Default.FilterCenterFocus, "Volver a ver todo el mapa", tint = Color.White) }
                    }
                    SelectorVistaMapa(modoReal, onCambiarModo, Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally))
                    FranjaCincoColores()
                }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (modoReal) {
                        ContenidoMapaReal(
                            pueblos = pueblos, contenido = contenido, seleccionado = seleccionado, satelite = satelite,
                            onSatelite = onSatelite, alTocarPueblo = onTocarPueblo, fotos = fotos, onConocer = onConocer, onPantallaCompleta = null, onCerrar = onCerrar
                        )
                    } else {
                        MapaIlustradoZoom(mapa, pueblos, seleccionado, reinicio, onTocarPueblo)
                        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp).widthIn(max = 560.dp)) {
                            if (seleccionado == null) {
                                Text(
                                    "Pellizca para acercar y arrastra para moverte",
                                    fontSize = 12.sp, color = Color.White, textAlign = TextAlign.Center,
                                    modifier = Modifier.align(Alignment.CenterHorizontally).background(GuindaCdmx.copy(alpha = .85f), RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            } else {
                                FichaCorta(seleccionado, fotos[seleccionado.nombre].orEmpty().size, contenido, onCerrar = { onTocarPueblo(seleccionado) }) { onConocer(seleccionado) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Mapa ilustrado con zoom y desplazamiento con los dedos, ajustado al tamaño de la pantalla.
@Composable
private fun MapaIlustradoZoom(mapa: MapaIlustrado, pueblos: List<Pueblo>, seleccionado: Pueblo?, reinicio: Int, onTocarPueblo: (Pueblo) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val densidad = LocalDensity.current
        val anchoPantalla = with(densidad) { maxWidth.toPx() }
        val altoPantalla = with(densidad) { maxHeight.toPx() }
        val anchoMapa = with(densidad) { MAPA_ANCHO_DP.dp.toPx() }
        val altoMapa = with(densidad) { MAPA_ALTO_DP.toPx() }
        val ajuste = minOf(anchoPantalla / anchoMapa, altoPantalla / altoMapa)

        var escala by remember(ajuste, reinicio) { mutableFloatStateOf(ajuste) }
        var desplazamiento by remember(ajuste, reinicio) {
            mutableStateOf(Offset((anchoPantalla - anchoMapa * ajuste) / 2f, (altoPantalla - altoMapa * ajuste) / 2f))
        }

        Box(
            Modifier.fillMaxSize().pointerInput(ajuste, reinicio) {
                detectTransformGestures { centro, arrastre, zoom, _ ->
                    val nueva = (escala * zoom).coerceIn(ajuste * 0.8f, ajuste * 5f)
                    val factor = nueva / escala
                    desplazamiento = centro - (centro - desplazamiento) * factor + arrastre
                    escala = nueva
                }
            }
        ) {
            Box(
                Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                    .size(MAPA_ANCHO_DP.dp, MAPA_ALTO_DP)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = escala; scaleY = escala
                        translationX = desplazamiento.x; translationY = desplazamiento.y
                    }
            ) { MapaIlustradoVista(mapa, pueblos, seleccionado?.nombre, onTocarPueblo) }
        }
    }
}

// Dibuja el fondo del mapa con los datos del JSON: caminos con flechas y árboles (pinos y otros).
private fun DrawScope.dibujarFondo(mapa: MapaIlustrado) {
    val e = size.width / MapaIlustrado.ANCHO
    fun p(x: Float, y: Float) = Offset((x - MapaIlustrado.X0) * e, (y - MapaIlustrado.Y0) * e)

    mapa.arboles.forEach { a ->
        val base = p(a.x, a.y)
        val alto = 60f * a.escala * e
        val ancho = (if (a.esPino) 30f else 40f) * a.escala * e
        drawRect(Color(0xFF8A6A3F), Offset(base.x - ancho * .05f, base.y - alto * .45f), Size(ancho * .1f, alto * .45f))
        if (a.esPino) {
            listOf(.85f to Color(0xFF5C9420), .6f to Color(0xFF6CA325), .35f to Color(0xFF7DB32F)).forEach { (nivel, color) ->
                val y1 = base.y - alto * nivel
                val tri = Path().apply {
                    moveTo(base.x, y1 - alto * .3f); lineTo(base.x + ancho / 2, y1 + alto * .1f); lineTo(base.x - ancho / 2, y1 + alto * .1f); close()
                }
                drawPath(tri, color)
            }
        } else {
            drawCircle(Color(0xFFA6CE39), ancho * .42f, Offset(base.x, base.y - alto * .68f))
            drawCircle(Color(0xFF8DBA2B), ancho * .24f, Offset(base.x - ancho * .15f, base.y - alto * .58f))
            drawCircle(Color(0xFFB9DB5A), ancho * .2f, Offset(base.x + ancho * .17f, base.y - alto * .78f))
        }
    }

    val campo = Path().apply {
        moveTo(p(740f, 668f).x, p(740f, 668f).y); lineTo(p(1120f, 668f).x, p(1120f, 668f).y)
        lineTo(p(1150f, 735f).x, p(1150f, 735f).y); lineTo(p(705f, 735f).x, p(705f, 735f).y); close()
    }
    drawPath(campo, Color(0xFF7A3E1D))
    val cerro = Path().apply {
        moveTo(p(755f, 668f).x, p(755f, 668f).y)
        cubicTo(p(790f, 612f).x, p(790f, 612f).y, p(830f, 590f).x, p(830f, 590f).y, p(862f, 590f).x, p(862f, 590f).y)
        cubicTo(p(930f, 590f).x, p(930f, 590f).y, p(990f, 640f).x, p(990f, 640f).y, p(1040f, 650f).x, p(1040f, 650f).y)
        cubicTo(p(1068f, 640f).x, p(1068f, 640f).y, p(1092f, 656f).x, p(1092f, 656f).y, p(1102f, 668f).x, p(1102f, 668f).y)
        close()
    }
    drawPath(cerro, Color(0xFF3FA53A))
    listOf(682f, 697f, 712f, 726f).forEachIndexed { i, y ->
        val ini = p(744f - i * 10f, y); val fin = p(1126f + i * 8f, y)
        drawLine(
            Color(0xFF5BA82A), ini, fin, strokeWidth = 8f * e,
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(16f * e, 11f * e))
        )
    }

    mapa.caminos.forEach { c ->
        val ruta = Path()
        c.puntos.forEachIndexed { i, (x, y) -> val o = p(x, y); if (i == 0) ruta.moveTo(o.x, o.y) else ruta.lineTo(o.x, o.y) }
        drawPath(ruta, NAVY, style = Stroke(9f * e, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (c.flecha) {
            val punta = Path().apply {
                moveTo(p(570f, 178f).x, p(570f, 178f).y); lineTo(p(596f, 184f).x, p(596f, 184f).y)
                lineTo(p(580f, 204f).x, p(580f, 204f).y); close()
            }
            drawPath(punta, FranjaRojo)
        }
    }
}
