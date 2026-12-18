package com.example.milpaviva.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.milpaviva.data.network.MilpaApi
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// Pantalla Comunidad: muestra las fotos que otros viajeros publicaron (ya aprobadas en el sitio) y permite publicar una foto propia.
@Composable
fun ComunidadScreen() {
    val scope = rememberCoroutineScope()
    // Estado: lista de publicaciones, página cargada, total de páginas, carga en curso y errores.
    val publicaciones = remember { mutableStateListOf<MilpaApi.Publicacion>() }
    var paginaCargada by remember { mutableIntStateOf(0) }
    var totalPaginas by remember { mutableIntStateOf(1) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var mostrarFormulario by remember { mutableStateOf(false) }

    // Pide la primera página o la siguiente al sitio y la agrega a la lista; si falla, guarda el mensaje de error.
    fun cargar(reiniciar: Boolean) {
        if (cargando) return
        val siguiente = if (reiniciar) 1 else paginaCargada + 1
        if (!reiniciar && siguiente > totalPaginas) return
        cargando = true
        error = null
        scope.launch {
            try {
                val r = MilpaApi.listarPublicaciones(siguiente)
                if (reiniciar) publicaciones.clear()
                publicaciones.addAll(r.publicaciones)
                paginaCargada = r.pagina
                totalPaginas = r.paginas
            } catch (e: Exception) {
                error = e.message ?: "No se pudieron cargar las publicaciones."
            }
            cargando = false
        }
    }

    // Al abrir la pantalla se carga la primera página.
    LaunchedEffect(Unit) { cargar(true) }

    Column(Modifier.fillMaxSize().mapaFondo()) {
        EncabezadoInstitucional("Comunidad", "Fotos de viajeros · Milpa Viva")
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(publicaciones, key = { it.id }) { pub ->
                    TarjetaMapa(Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = pub.imagenUrl,
                            contentDescription = pub.descripcion,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(pub.descripcion, fontSize = 14.sp, color = TintaMapa)
                        Spacer(Modifier.height(6.dp))
                        // Cada publicación muestra la foto, el usuario y la descripción.
                        Text("Por: ${pub.usuario}", fontSize = 11.sp, color = GuindaCdmx, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (cargando) {
                            CircularProgressIndicator(color = GuindaCdmx, modifier = Modifier.padding(16.dp))
                        } else if (error != null) {
                            Text(error ?: "", color = TintaMapa, fontSize = 13.sp)
                            TextButton(onClick = { cargar(publicaciones.isEmpty()) }) { Text("Reintentar", color = GuindaCdmx) }
                        } else if (publicaciones.isEmpty()) {
                            Text("Aún no hay publicaciones. ¡Sé la primera persona en compartir una foto!", color = TintaMapa, fontSize = 13.sp)
                        } else if (paginaCargada < totalPaginas) {
                            // Botones para reintentar tras un error o ver más publicaciones.
                            TextButton(onClick = { cargar(false) }) { Text("Ver más", color = GuindaCdmx) }
                        }
                    }
                }
            }
            ExtendedFloatingActionButton(
                onClick = { mostrarFormulario = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                // Botón flotante para abrir el formulario.
                text = { Text("Publicar") },
                containerColor = GuindaCdmx,
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }

    if (mostrarFormulario) {
        PublicarDialogo(
            onCerrar = { mostrarFormulario = false },
            onEnviada = { mostrarFormulario = false }
        )
    }
}

// Foto ya leída en memoria con su tipo (JPG, PNG o WebP).
private class FotoLeida(val bytes: ByteArray, val tipoMime: String)

// Lee la foto elegida; si pesa más de 9 MB la reduce (máximo 2400 px) y la comprime como JPG.
private fun leerFoto(contexto: Context, uri: Uri): FotoLeida {
    val resolver = contexto.contentResolver
    val tipo = resolver.getType(uri) ?: "image/jpeg"
    val original = resolver.openInputStream(uri)?.use { it.readBytes() } ?: throw MilpaApi.ApiException("No se pudo leer la foto.")
    if (original.size <= 9 * 1024 * 1024) return FotoLeida(original, tipo)

    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(original, 0, original.size, medidas)
    var muestra = 1
    while (medidas.outWidth / muestra > 2400 || medidas.outHeight / muestra > 2400) muestra *= 2
    val reducida = BitmapFactory.decodeByteArray(original, 0, original.size, BitmapFactory.Options().apply { inSampleSize = muestra })
        ?: throw MilpaApi.ApiException("No se pudo leer la foto.")
    val salida = ByteArrayOutputStream()
    reducida.compress(Bitmap.CompressFormat.JPEG, 85, salida)
    reducida.recycle()
    return FotoLeida(salida.toByteArray(), "image/jpeg")
}

// Formulario para publicar: usuario, descripción y foto. Valida los datos y sube la foto; la publicación se muestra cuando el equipo de la Alcaldía la apruebe.
@Composable
private fun PublicarDialogo(onCerrar: () -> Unit, onEnviada: () -> Unit) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferencias = remember { contexto.getSharedPreferences("milpa_viva", Context.MODE_PRIVATE) }
    var usuario by remember { mutableStateOf(preferencias.getString("usuario", "") ?: "") }
    var descripcion by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf<Uri?>(null) }
    var enviando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> if (uri != null) foto = uri }

    AlertDialog(
        onDismissRequest = { if (!enviando) onCerrar() },
        title = { Text("Nueva publicación") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = usuario, onValueChange = { usuario = it.take(30) },
                    label = { Text("Tu nombre de usuario") },
                    supportingText = { Text("3 a 30 caracteres: letras, números, punto, guion o guion bajo") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion, onValueChange = { descripcion = it.take(350) },
                    label = { Text("¿Qué quieres compartir?") },
                    supportingText = { Text("${descripcion.length}/350") },
                    modifier = Modifier.fillMaxWidth().height(130.dp)
                )
                if (foto != null) {
                    AsyncImage(
                        model = foto, contentDescription = "Foto elegida", contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                OutlinedButton(
                    onClick = { selector.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !enviando, modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (foto == null) "Elegir foto" else "Cambiar foto")
                }
                Text("Tu publicación se mostrará cuando el equipo de la Alcaldía la apruebe.", fontSize = 12.sp, color = TintaMapa.copy(alpha = 0.7f))
                if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        },
        confirmButton = {
            Button(
                enabled = !enviando,
                colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx),
                onClick = {
                    val nombre = usuario.trim()
                    val texto = descripcion.trim()
                    val uri = foto
                    // Validaciones: usuario de 3 a 30 caracteres, descripción de al menos 5 y una foto elegida.
                    if (!Regex("^[\\p{L}\\p{N}_.\\-]{3,30}$").matches(nombre)) { error = "El usuario debe tener de 3 a 30 caracteres: letras, números, punto, guion o guion bajo."; return@Button }
                    if (texto.length < 5) { error = "Escribe al menos 5 caracteres en la descripción."; return@Button }
                    if (uri == null) { error = "Elige una foto."; return@Button }
                    error = null
                    enviando = true
                    scope.launch {
                        try {
                            // Se lee la foto en segundo plano, se publica y se recuerda el usuario para la próxima vez.
                            val fotoLeida = withContext(Dispatchers.IO) { leerFoto(contexto, uri) }
                            MilpaApi.publicar(nombre, texto, fotoLeida.bytes, fotoLeida.tipoMime)
                            preferencias.edit().putString("usuario", nombre).apply()
                            Toast.makeText(contexto, "¡Gracias! Se mostrará cuando sea aprobada.", Toast.LENGTH_LONG).show()
                            onEnviada()
                        } catch (e: Exception) {
                            error = e.message ?: "No se pudo enviar la publicación."
                        }
                        enviando = false
                    }
                }
            ) { Text(if (enviando) "Enviando…" else "Publicar") }
        },
        dismissButton = { TextButton(onClick = onCerrar, enabled = !enviando) { Text("Cancelar") } }
    )
}
