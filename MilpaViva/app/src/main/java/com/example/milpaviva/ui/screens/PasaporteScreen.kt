package com.example.milpaviva.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.milpaviva.data.media.GaleriaDispositivo
import com.example.milpaviva.data.media.compartirImagen
import com.example.milpaviva.data.model.rememberContenido
import com.example.milpaviva.data.model.Visita
import com.example.milpaviva.data.preferencias.LocalPerfil
import com.example.milpaviva.export.ReportePdf
import com.example.milpaviva.export.SeccionReporte
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Las tres vistas del pasaporte: tarjetas de pueblos, libro de expedición (visitas) y vista previa del reporte.
private enum class Vista { PASAPORTE, LIBRO, REPORTE }

// Ancho máximo del contenido en tabletas.
private val ANCHO_MAXIMO = 840.dp

// Pantalla del pasaporte: elige un pueblo, toma fotos con la cámara, termina la visita para crear el collage, consulta el libro de expedición y exporta el reporte en PDF.
@Composable
fun PasaporteScreen() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val perfil = LocalPerfil.current

    val activity = context.getActivity()
    // ViewModel compartido con las demás pantallas.
    val viewModel: PasaporteViewModel = if (activity != null) viewModel(viewModelStoreOwner = activity) else viewModel()

    val pueblos = viewModel.pueblos
    val fotos = viewModel.fotosPorPueblo

    // Estado de la pantalla: vista actual, pueblo elegido, ventanas abiertas y datos de la foto en curso.
    var vista by rememberSaveable { mutableStateOf(Vista.PASAPORTE) }
    var nombreSeleccionado by rememberSaveable { mutableStateOf<String?>(null) }
    var nombreFicha by rememberSaveable { mutableStateOf<String?>(null) }
    var nombreParaTerminar by rememberSaveable { mutableStateOf<String?>(null) }
    var fotoAbierta by remember { mutableStateOf<Triple<Pueblo, File, Boolean>?>(null) }
    var visitaPorEliminar by remember { mutableStateOf<Visita?>(null) }

    var puebloParaFoto by rememberSaveable { mutableStateOf<String?>(null) }
    var rutaPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    var pidioAlmacenamiento by rememberSaveable { mutableStateOf(false) }

    // Resultado de la cámara: si la foto se tomó se registra; si se canceló se descarta el archivo vacío.
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val destino = puebloParaFoto
        val archivo = rutaPendiente?.let { File(it) }
        if (exito && destino != null && archivo != null && archivo.length() > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.registrarFoto(destino, archivo)
        } else archivo?.let { viewModel.descartarArchivo(it) }
        rutaPendiente = null
    }

    // Prepara el archivo de la foto y abre la cámara del teléfono.
    fun lanzarCamara() {
        val destino = puebloParaFoto ?: return
        try {
            val archivo = viewModel.nuevoArchivoFoto(destino)
            rutaPendiente = archivo.absolutePath
            cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo))
        } catch (e: Exception) {
            Toast.makeText(context, "No pudimos abrir la cámara", Toast.LENGTH_SHORT).show()
        }
    }

    // Revisa si ya se concedió el permiso de cámara.
    fun tienePermisoCamara() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    // Respuesta al pedir permisos: si se concede la cámara, se abre; si no, se avisa.
    val permisosLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        if (resultado[Manifest.permission.CAMERA] == true || tienePermisoCamara()) lanzarCamara()
        else Toast.makeText(context, "Necesitamos el permiso de cámara para tomar fotos", Toast.LENGTH_SHORT).show()
    }

    // Pide los permisos necesarios (cámara y, en Android viejo, almacenamiento) y abre la cámara.
    fun abrirCamara(p: Pueblo) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        puebloParaFoto = p.nombre
        val pedir = mutableListOf<String>()
        if (!tienePermisoCamara()) pedir += Manifest.permission.CAMERA
        if (!pidioAlmacenamiento && GaleriaDispositivo.necesitaPermiso(context)) { pedir += Manifest.permission.WRITE_EXTERNAL_STORAGE; pidioAlmacenamiento = true }
        if (pedir.isEmpty()) lanzarCamara() else permisosLauncher.launch(pedir.toTypedArray())
    }

    // Muestra como aviso emergente los mensajes del ViewModel.
    LaunchedEffect(viewModel.mensaje) {
        viewModel.mensaje?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); viewModel.consumirMensaje() }
    }

    // El botón "atrás" regresa a la vista anterior.
    BackHandler(enabled = vista != Vista.PASAPORTE) { vista = if (vista == Vista.REPORTE) Vista.LIBRO else Vista.PASAPORTE }

    Box(Modifier.fillMaxSize().mapaFondo()) {
        // Cambio animado entre las tres vistas.
        Crossfade(targetState = vista, animationSpec = tween(250), label = "vista") { actual ->
            when (actual) {
                Vista.PASAPORTE -> PasaporteInicio(
                    nombre = perfil.nombre, pueblos = pueblos, fotos = fotos,
                    visitasTotales = viewModel.visitas.values.sumOf { it.size },
                    onPueblo = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); nombreSeleccionado = it.nombre },
                    onLibro = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); vista = Vista.LIBRO }
                )
                // Libro de expedición con acciones: agregar fotos, terminar, ver o compartir collage, eliminar y abrir el reporte.
                Vista.LIBRO -> LibroExpedicion(
                    pueblos = pueblos, visitas = viewModel.visitas,
                    onVolver = { vista = Vista.PASAPORTE },
                    onAgregar = { abrirCamara(it) },
                    onTerminar = { nombreParaTerminar = it.nombre },
                    onFoto = { p, f, borrar -> fotoAbierta = Triple(p, f, borrar) },
                    onVerCollage = { viewModel.verCollage(it) },
                    onCompartir = { v -> v.collage?.let { compartirImagen(context, it, "Mi visita a ${v.pueblo} con Milpa Viva") } },
                    onEliminar = { visitaPorEliminar = it },
                    onReporte = { vista = Vista.REPORTE },
                    onIrAPasaporte = { vista = Vista.PASAPORTE }
                )
                Vista.REPORTE -> ReporteOficial(pueblos, fotos, perfil.nombre, onVolver = { vista = Vista.LIBRO })
            }
        }

        nombreSeleccionado?.let { nombre ->
            pueblos.firstOrNull { it.nombre == nombre }?.let { pueblo ->
                // Ventana del pueblo seleccionado (tomar foto, terminar visita, conocer el pueblo).
                PuebloDialog(
                    pueblo = pueblo, activa = viewModel.visitaActiva(nombre), anteriores = viewModel.visitas[nombre].orEmpty().count { it.terminada },
                    onCerrar = { nombreSeleccionado = null },
                    onTomarFoto = { abrirCamara(pueblo) },
                    onTerminar = { nombreParaTerminar = nombre },
                    onConocer = { nombreFicha = nombre },
                    onFoto = { f -> fotoAbierta = Triple(pueblo, f, true) }
                )
            }
        }

        nombreFicha?.let { nombre -> pueblos.firstOrNull { it.nombre == nombre }?.let { FichaPuebloDialog(it, onDismiss = { nombreFicha = null }) } }

        nombreParaTerminar?.let { nombre ->
            val activa = viewModel.visitaActiva(nombre)
            if (activa == null) nombreParaTerminar = null
            else AlertDialog(
                onDismissRequest = { nombreParaTerminar = null },
                containerColor = RutaCrema,
                icon = { Icon(Icons.Default.AutoAwesome, null, tint = GuindaCdmx) },
                title = { Text("¿Terminar tu visita?", color = GuindaCdmx, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
                // Confirmación antes de crear el collage (después ya no se pueden agregar fotos a esa visita).
                text = { Text("Crearemos un collage con las ${activa.fotos.size} fotos de tu visita a $nombre. Después ya no podrás agregar más fotos a esta visita.", color = TintaMapa) },
                confirmButton = {
                    Button(onClick = { nombreParaTerminar = null; nombreSeleccionado = null; viewModel.terminarVisita(nombre, perfil.nombre) },
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) { Text("Crear collage") }
                },
                dismissButton = { TextButton(onClick = { nombreParaTerminar = null }) { Text("Seguir tomando fotos", color = TintaMapa) } }
            )
        }

        fotoAbierta?.let { (pueblo, foto, sePuedeBorrar) ->
            AlertDialog(
                onDismissRequest = { fotoAbierta = null },
                containerColor = RutaCrema,
                title = { Text(pueblo.nombre, color = GuindaCdmx, style = MaterialTheme.typography.titleMedium) },
                text = { AsyncImage(foto, "Foto de ${pueblo.nombre}", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))) },
                confirmButton = { TextButton(onClick = { fotoAbierta = null }) { Text("Cerrar", color = TintaMapa) } },
                dismissButton = {
                    if (sePuedeBorrar) TextButton(onClick = { viewModel.eliminarFoto(pueblo.nombre, foto); fotoAbierta = null }) {
                        Icon(Icons.Default.Delete, null, tint = GuindaCdmx, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp)); Text("Eliminar", color = GuindaCdmx)
                    }
                }
            )
        }

        visitaPorEliminar?.let { visita ->
            AlertDialog(
                onDismissRequest = { visitaPorEliminar = null },
                containerColor = RutaCrema,
                title = { Text("¿Eliminar esta visita?", color = GuindaCdmx, style = MaterialTheme.typography.titleLarge) },
                // Confirmación antes de eliminar una visita.
                text = { Text("Se borrarán de la app las fotos y el collage de tu visita a ${visita.pueblo}. Las copias que ya están en tu galería no se borran.", color = TintaMapa) },
                confirmButton = { TextButton(onClick = { viewModel.eliminarVisita(visita); visitaPorEliminar = null }) { Text("Eliminar", color = GuindaCdmx, fontWeight = FontWeight.Bold) } },
                dismissButton = { TextButton(onClick = { visitaPorEliminar = null }) { Text("Cancelar", color = TintaMapa) } }
            )
        }

        viewModel.collageListo?.let { visita ->
            AlertDialog(
                onDismissRequest = { viewModel.cerrarCollage() },
                containerColor = RutaCrema,
                // Ventana con el collage terminado: se puede compartir o cerrar.
                title = { Text("¡Tu collage está listo!", color = GuindaCdmx, style = MaterialTheme.typography.titleLarge) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(visita.collage, "Collage de tu visita a ${visita.pueblo}", contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(2.dp, DoradoCdmx, RoundedCornerShape(12.dp)))
                        Text("También lo encuentras en tu Libro de Expedición.", fontSize = 12.sp, color = TintaMapa.copy(alpha = .7f), modifier = Modifier.padding(top = 8.dp), textAlign = TextAlign.Center)
                    }
                },
                confirmButton = {
                    Button(onClick = { visita.collage?.let { compartirImagen(context, it, "Mi visita a ${visita.pueblo} con Milpa Viva") } },
                        colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Compartir")
                    }
                },
                dismissButton = { TextButton(onClick = { viewModel.cerrarCollage() }) { Text("Listo", color = TintaMapa) } }
            )
        }

        // Indicador de "Armando tu collage…" mientras se genera.
        if (viewModel.generandoCollage) {
            Dialog(onDismissRequest = {}) {
                Column(Modifier.background(RutaCrema, RoundedCornerShape(20.dp)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    LuchoAnimado(tamano = 90.dp)
                    CircularProgressIndicator(color = GuindaCdmx, modifier = Modifier.size(28.dp))
                    Text("Armando tu collage…", color = TintaMapa, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }

        // Animación de sello al visitar un pueblo por primera vez.
        viewModel.selloNuevo?.let { SelloAnimado(it) { viewModel.consumirSello() } }
    }
}

// Pasaporte: barra de avance de pueblos visitados y la lista de tarjetas de los 12 pueblos.
@Composable
private fun PasaporteInicio(
    nombre: String,
    pueblos: List<Pueblo>,
    fotos: Map<String, List<File>>,
    visitasTotales: Int,
    onPueblo: (Pueblo) -> Unit,
    onLibro: () -> Unit
) {
    val visitados = pueblos.count { it.visitado }
    val progreso by animateFloatAsState(visitados / pueblos.size.toFloat(), tween(700), label = "progreso")

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val columnas = (minOf(maxWidth, ANCHO_MAXIMO) / 160.dp).toInt().coerceIn(2, 4)

        LazyColumn(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxHeight()) {
            item { EncabezadoInstitucional("Pasaporte Cultural", "Hola, $nombre · $visitados de ${pueblos.size} sellos") }
            item {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LuchoAnimado(tamano = 72.dp)
                        Spacer(Modifier.width(8.dp))
                        GloboLucho(
                            when {
                                visitados == 0 -> "Elige un pueblo, toma tu primera foto y consigue tu primer sello."
                                visitados < pueblos.size -> "¡Llevas $visitados ${if (visitados == 1) "sello" else "sellos"}, $nombre! Te faltan ${pueblos.size - visitados}."
                                else -> "¡Completaste tu pasaporte, $nombre! Eres un gran explorador."
                            }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progreso },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                        color = Bosque, trackColor = PergaminoOscuro
                    )
                    Spacer(Modifier.height(14.dp))
                    PasosPasaporte()
                    Spacer(Modifier.height(14.dp))
                    TarjetaMapa(onClick = onLibro, borde = DoradoCdmx) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(46.dp).background(GuindaCdmx, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.MenuBook, null, tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Libro de Expedición", style = MaterialTheme.typography.titleMedium, color = GuindaCdmx)
                                Text(
                                    if (visitasTotales == 0) "Aquí aparecerán tus visitas y collages"
                                    else "$visitasTotales ${if (visitasTotales == 1) "visita" else "visitas"} · ${fotos.values.sumOf { it.size }} fotos",
                                    fontSize = 12.sp, color = TintaMapa.copy(alpha = .75f)
                                )
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = GuindaCdmx)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    TituloSeccion("Pueblos originarios")
                }
            }
            items(pueblos.chunked(columnas)) { fila ->
                Row(Modifier.padding(horizontal = 16.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    fila.forEach { p -> PuebloCard(p, fotos[p.nombre].orEmpty().size, Modifier.weight(1f)) { onPueblo(p) } }
                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
            item { PieInstitucional() }
        }
    }
}

// Tarjeta de un pueblo con su pin, tipo de ruta, insignia y número de fotos; el borde cambia si ya se visitó.
@Composable
private fun PuebloCard(p: Pueblo, totalFotos: Int, modifier: Modifier, onClick: () -> Unit) {
    TarjetaMapa(
        modifier.animateContentSize(),
        borde = if (p.visitado) Bosque else DoradoCdmx.copy(alpha = .5f),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.Top) {
            MapaPin(p.pin, p.visitado, emblema = p.emblema, ancho = 34.dp)
            Spacer(Modifier.width(8.dp))
            Text(p.nombre, style = MaterialTheme.typography.titleMedium, color = TintaMapa, maxLines = 3, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (totalFotos == 0) "Sin sello todavía" else "$totalFotos ${if (totalFotos == 1) "foto" else "fotos"}",
            color = if (totalFotos == 0) TintaMapa.copy(alpha = .55f) else BosqueOscuro,
            fontWeight = FontWeight.SemiBold, fontSize = 11.sp
        )
    }
}

// Opciones de un pueblo: tomar foto, ver la visita en curso, terminarla, conocer el pueblo y ver las fotos.
@Composable
private fun PuebloDialog(
    pueblo: Pueblo,
    activa: Visita?,
    anteriores: Int,
    onCerrar: () -> Unit,
    onTomarFoto: () -> Unit,
    onTerminar: () -> Unit,
    onConocer: () -> Unit,
    onFoto: (File) -> Unit
) {
    val contexto = LocalContext.current
    val contenido = rememberContenido()
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = RutaCrema,
        title = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MapaPin(pueblo.pin, pueblo.visitado, emblema = pueblo.emblema, ancho = 36.dp)
                Spacer(Modifier.width(8.dp))
                Text(pueblo.nombre, color = GuindaCdmx, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onCerrar) { Icon(Icons.Default.Close, "Cerrar", tint = TintaMapa) }
            }
        },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(contenido.resumenDe(pueblo.clave) ?: pueblo.descripcion, color = TintaMapa, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pueblo.simbolos.forEach { SimboloChip(it, tamano = 26) } }
                pueblo.feria?.let { Text("Feria tradicional: ${it.mes}", color = it.color, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }

                Spacer(Modifier.height(12.dp))
                if (activa != null) {
                    Text("Visita en curso · ${activa.fotos.size} ${if (activa.fotos.size == 1) "foto" else "fotos"}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BosqueOscuro)
                    Spacer(Modifier.height(6.dp))
                    FotosCarrusel(activa.fotos, alTocar = onFoto, tamano = 72.dp)
                } else {
                    Text(
                        if (anteriores == 0) "Aún no visitas este pueblo. ¡Toma tu primera foto!" else "Tienes $anteriores ${if (anteriores == 1) "visita terminada" else "visitas terminadas"} aquí.",
                        fontSize = 12.sp, color = TintaMapa.copy(alpha = .7f), textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(14.dp))
                Button(onClick = onTomarFoto, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) {
                    Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                    Text(if (activa == null) "Empezar visita y tomar foto" else "Tomar otra foto", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                if (activa != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onTerminar, Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.5.dp, Bosque)) {
                        Icon(Icons.Default.AutoAwesome, null, tint = BosqueOscuro, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                        Text("Terminar visita y crear collage", color = BosqueOscuro, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onConocer) {
                    Icon(Icons.Default.MenuBook, null, tint = GuindaCdmx, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                    Text("Conocer el pueblo", color = GuindaCdmx, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {}
    )
}

// Libro de expedición: todas las visitas por pueblo con sus fotos y acciones; desde aquí se abre el reporte.
@Composable
private fun LibroExpedicion(
    pueblos: List<Pueblo>,
    visitas: Map<String, List<Visita>>,
    onVolver: () -> Unit,
    onAgregar: (Pueblo) -> Unit,
    onTerminar: (Pueblo) -> Unit,
    onFoto: (Pueblo, File, Boolean) -> Unit,
    onVerCollage: (Visita) -> Unit,
    onCompartir: (Visita) -> Unit,
    onEliminar: (Visita) -> Unit,
    onReporte: () -> Unit,
    onIrAPasaporte: () -> Unit
) {
    val todas = visitas.values.flatten().sortedByDescending { it.fechaMillis }
    val totalFotos = todas.sumOf { it.fotos.size }
    val formato = remember { SimpleDateFormat("d 'de' MMM yyyy · HH:mm", Locale("es", "MX")) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(GuindaCdmx).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) { Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White) }
            Column {
                Text("Libro de Expedición", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("${todas.size} ${if (todas.size == 1) "visita" else "visitas"} · $totalFotos fotos", color = Color.White.copy(alpha = .85f), fontSize = 11.sp)
            }
        }
        FranjaCincoColores()

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxHeight(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (todas.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            LuchoAnimado(tamano = 130.dp)
                            Text("Tu libro está vacío", style = MaterialTheme.typography.titleLarge, color = GuindaCdmx)
                            Text("Elige un pueblo en el Pasaporte y toma tus primeras fotos. Cada visita aparecerá aquí.", color = TintaMapa, textAlign = TextAlign.Center, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
                            Button(onClick = onIrAPasaporte, colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx), shape = RoundedCornerShape(14.dp)) { Text("Ir al Pasaporte") }
                        }
                    }
                } else {
                    item {
                        TarjetaMapa(borde = Bosque) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(42.dp).background(BosqueOscuro, CircleShape), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.MilitaryTech, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Recompensa desbloqueada", style = MaterialTheme.typography.titleMedium, color = BosqueOscuro)
                                    Text("15% de descuento en gastronomía local de Milpa Alta.", fontSize = 12.sp, color = TintaMapa.copy(alpha = .8f))
                                }
                            }
                        }
                    }
                    items(todas, key = { it.carpeta.absolutePath }) { visita ->
                        val pueblo = pueblos.firstOrNull { it.nombre == visita.pueblo } ?: return@items
                        TarjetaVisita(
                            visita = visita, pueblo = pueblo, fecha = formato.format(Date(visita.fechaMillis)),
                            onAgregar = { onAgregar(pueblo) }, onTerminar = { onTerminar(pueblo) },
                            onFoto = { f -> onFoto(pueblo, f, !visita.terminada) },
                            onVerCollage = { onVerCollage(visita) }, onCompartir = { onCompartir(visita) }, onEliminar = { onEliminar(visita) }
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Button(
                onClick = onReporte, enabled = totalFotos > 0,
                colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx), shape = RoundedCornerShape(16.dp),
                modifier = Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxWidth().padding(16.dp).height(52.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, null); Spacer(Modifier.width(8.dp))
                Text("Generar reporte para la Alcaldía", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Tarjeta de una visita: fotos, fecha y botones según esté en curso o terminada.
@Composable
private fun TarjetaVisita(
    visita: Visita, pueblo: Pueblo, fecha: String,
    onAgregar: () -> Unit, onTerminar: () -> Unit, onFoto: (File) -> Unit,
    onVerCollage: () -> Unit, onCompartir: () -> Unit, onEliminar: () -> Unit
) {
    TarjetaMapa(Modifier.animateContentSize(), borde = if (visita.terminada) DoradoCdmx else Bosque) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MapaPin(pueblo.pin, true, emblema = pueblo.emblema, ancho = 32.dp); Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(pueblo.nombre, style = MaterialTheme.typography.titleMedium, color = TintaMapa)
                Text(fecha, fontSize = 11.sp, color = TintaMapa.copy(alpha = .65f))
            }
            Text(
                if (visita.terminada) "Terminada" else "En curso", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                color = if (visita.terminada) GuindaCdmx else BosqueOscuro,
                modifier = Modifier.background(if (visita.terminada) MarfilCdmx else Bosque.copy(alpha = .15f), RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.height(10.dp))

        visita.collage?.let { collage ->
            AsyncImage(
                collage, "Collage de la visita a ${visita.pueblo}", contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onVerCollage)
            )
            Spacer(Modifier.height(10.dp))
        }
        Text("${visita.fotos.size} ${if (visita.fotos.size == 1) "foto" else "fotos"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TintaMapa.copy(alpha = .8f))
        Spacer(Modifier.height(6.dp))
        FotosCarrusel(visita.fotos, alTocar = onFoto, tamano = if (visita.terminada) 64.dp else 92.dp)
        Spacer(Modifier.height(10.dp))

        if (!visita.terminada) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAgregar, Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Agregar", fontSize = 12.sp)
                }
                Button(onClick = onTerminar, Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) {
                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Terminar", fontSize = 12.sp)
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onCompartir, Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx)) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Compartir collage", fontSize = 12.sp)
                }
                IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, "Eliminar visita", tint = GuindaCdmx) }
            }
        }
    }
}

// Vista previa del reporte oficial para la Alcaldía; el botón de abajo lo exporta como PDF para imprimir o compartir.
@Composable
private fun ReporteOficial(pueblos: List<Pueblo>, fotos: Map<String, List<File>>, visitante: String, onVolver: () -> Unit) {
    val context = LocalContext.current
    val fecha = remember { SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "MX")).format(Date()) }
    // Solo se incluyen los pueblos que tienen fotos.
    val conFotos = pueblos.filter { fotos[it.nombre].orEmpty().isNotEmpty() }
    val total = conFotos.sumOf { fotos[it.nombre].orEmpty().size }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(GuindaCdmx).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) { Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White) }
            Text("Vista previa del reporte", color = Color.White, style = MaterialTheme.typography.titleLarge)
        }
        FranjaCincoColores()
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxHeight(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color.White).border(BorderStroke(1.dp, PergaminoOscuro), RoundedCornerShape(6.dp))) {
                        Column(Modifier.fillMaxWidth().background(GuindaCdmx).padding(14.dp)) {
                            Text("ALCALDÍA MILPA ALTA", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text("Dirección General de Turismo", color = PergaminoOscuro, fontSize = 11.sp)
                        }
                        FranjaCincoColores()
                        Column(Modifier.padding(14.dp)) {
                            Text("Certificación de Ruta Cultural", style = MaterialTheme.typography.titleLarge, color = GuindaCdmx)
                            Text("Visitante: $visitante · $fecha", fontSize = 12.sp, color = TintaMapa.copy(alpha = .7f))
                            Spacer(Modifier.height(4.dp))
                            Text("$total evidencias de campo en ${conFotos.size} pueblos originarios.", fontSize = 12.sp, color = TintaMapa)
                        }
                    }
                }
                items(conFotos, key = { it.nombre }) { p ->
                    val lista = fotos[p.nombre].orEmpty()
                    TarjetaMapa {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MapaPin(p.pin, true, emblema = p.emblema, ancho = 32.dp); Spacer(Modifier.width(8.dp))
                            Text(p.nombre, style = MaterialTheme.typography.titleMedium, color = TintaMapa, modifier = Modifier.weight(1f))
                            Text("${lista.size} fotos", color = BosqueOscuro, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        FotosCarrusel(lista, alTocar = {}, tamano = 80.dp)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Button(
            onClick = {
                try {
                    val secciones = conFotos.map { SeccionReporte(it.nombre, it.tipo, it.pin.toArgb(), fotos[it.nombre].orEmpty()) }
                    ReportePdf.compartir(context, ReportePdf.generar(context, secciones, fecha, visitante))
                } catch (e: Exception) {
                    Toast.makeText(context, "No se pudo generar el PDF", Toast.LENGTH_SHORT).show()
                }
            },
            enabled = total > 0,
            colors = ButtonDefaults.buttonColors(containerColor = Bosque), shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = ANCHO_MAXIMO).fillMaxWidth().padding(16.dp).height(52.dp)
        ) {
            Icon(Icons.Default.PictureAsPdf, null); Spacer(Modifier.width(8.dp))
            Text("Exportar PDF para impresión", fontWeight = FontWeight.Bold)
        }
        }
    }
}
