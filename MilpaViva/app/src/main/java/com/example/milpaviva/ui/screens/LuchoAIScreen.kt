package com.example.milpaviva.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.milpaviva.R
import com.example.milpaviva.data.model.Contenido
import com.example.milpaviva.data.model.rememberContenido
import com.example.milpaviva.data.network.MilpaApi
import com.example.milpaviva.data.model.FERIAS_TRADICIONALES
import com.example.milpaviva.data.model.sinAcentos
import com.example.milpaviva.data.preferencias.LocalPerfil
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Un mensaje del chat: identificador, texto y si lo escribió Lucho (bot) o el usuario.
data class MensajeChat(val id: String, val texto: String, val esDeBot: Boolean)

// Preguntas sugeridas que se pueden tocar para enviar rápido.
private val PREGUNTAS_RAPIDAS = listOf(
    "¿Qué hay en San Pedro Atocpan?", "¿Qué rutas hay?", "¿Dónde me hospedo?", "¿Cuándo son las ferias?", "¿Cómo consigo mis sellos?"
)

// Largo máximo de cada pregunta.
private const val MAXIMO_CARACTERES = 200

// Chat con Lucho, el asistente virtual de Milpa Alta. Responde con la inteligencia artificial del sitio y, si no hay conexión, con respuestas armadas con los datos de la app.
@Composable
fun LuchoAIScreen() {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val contexto = LocalContext.current
    val contenido = rememberContenido()
    val nombre = LocalPerfil.current.nombre

    // Estado del chat: mensajes (empieza con un saludo de Lucho), texto escrito y si Lucho está escribiendo.
    var listaMensajes by remember {
        mutableStateOf(listOf(MensajeChat("1", "¡Kuali tonal, $nombre! Soy Lucho, tu guía en Milpa Alta. Pregúntame por los pueblos, las rutas, el hospedaje o las ferias.", true)))
    }
    var textoInput by remember { mutableStateOf("") }
    var estaEscribiendo by remember { mutableStateOf(false) }
    val estadoLista = rememberLazyListState()

    // Baja la lista automáticamente al último mensaje.
    LaunchedEffect(listaMensajes.size, estaEscribiendo) {
        val ultimo = listaMensajes.size - 1 + if (estaEscribiendo) 1 else 0
        if (ultimo >= 0) estadoLista.animateScrollToItem(ultimo)
    }

    // Envía la pregunta: la agrega al chat, la manda al sitio y muestra la respuesta. Si el sitio falla usa la respuesta local.
    fun enviarMensaje(pregunta: String) {
        val limpia = pregunta.trim().take(MAXIMO_CARACTERES)
        if (limpia.isEmpty() || estaEscribiendo) return
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        listaMensajes = listaMensajes + MensajeChat(System.currentTimeMillis().toString(), limpia, false)
        textoInput = ""
        estaEscribiendo = true
        scope.launch {
            val respuesta = try {
                MilpaApi.lucho(limpia)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                delay(500)
                responderComoLucho(limpia, contenido)
            }
            listaMensajes = listaMensajes + MensajeChat((System.currentTimeMillis() + 1).toString(), respuesta, true)
            estaEscribiendo = false
        }
    }

    Column(Modifier.fillMaxSize().mapaFondo()) {
        Column {
            Row(Modifier.fillMaxWidth().background(GuindaCdmx).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painterResource(R.drawable.lucho), "Lucho", contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(MarfilCdmx).border(2.dp, DoradoCdmx, CircleShape)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Lucho · Guía Milpaltense", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Te cuento lo mismo que la página de la Alcaldía", fontSize = 12.sp, color = Color.White.copy(alpha = .85f))
                }
            }
            FranjaCincoColores()
        }

        Box(Modifier.weight(1f).fillMaxWidth().imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                LazyColumn(state = estadoLista, modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listaMensajes, key = { it.id }) { mensaje ->
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = if (mensaje.esDeBot) Alignment.Start else Alignment.End) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (mensaje.esDeBot) RutaCrema else GuindaCdmx,
                                border = if (mensaje.esDeBot) BorderStroke(1.dp, DoradoCdmx.copy(alpha = 0.6f)) else null
                            ) {
                                Text(
                                    text = mensaje.texto, fontSize = 14.sp,
                                    color = if (mensaje.esDeBot) TintaMapa else Color.White,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    if (estaEscribiendo) {
                        item(key = "escribiendo") { Text("Lucho está escribiendo…", fontSize = 12.sp, color = BosqueOscuro) }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                    items(PREGUNTAS_RAPIDAS) { pregunta ->
                        SuggestionChip(
                            onClick = { enviarMensaje(pregunta) },
                            label = { Text(pregunta, fontSize = 12.sp, color = TintaMapa) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = RutaCrema),
                            border = SuggestionChipDefaults.suggestionChipBorder(enabled = true, borderColor = DoradoCdmx)
                        )
                    }
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = textoInput,
                        onValueChange = { textoInput = it.take(MAXIMO_CARACTERES) },
                        placeholder = { Text("Pregúntale algo a Lucho…", color = TintaMapa.copy(alpha = 0.5f), fontSize = 13.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { enviarMensaje(textoInput) }),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = RutaCrema, unfocusedContainerColor = RutaCrema,
                            focusedBorderColor = GuindaCdmx, unfocusedBorderColor = DoradoCdmx,
                            focusedTextColor = TintaMapa, unfocusedTextColor = TintaMapa
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { enviarMensaje(textoInput) }, modifier = Modifier.size(50.dp).background(GuindaCdmx, CircleShape)) {
                        Icon(Icons.Default.Send, "Enviar", tint = Color.White)
                    }
                }
            }
        }
    }
}

// Respuesta sin internet: busca palabras clave en la pregunta (pueblos, rutas, hospedaje, ferias, comida, pasaporte) y responde con los datos guardados en la app.
private fun responderComoLucho(pregunta: String, c: Contenido): String {
    val q = sinAcentos(pregunta)

    val claves = listOf("villa milpa alta", "tecomitl", "atocpan", "oztotepec", "tlacotenco", "cuauhtenco", "tlacoyucan", "ohtenco", "xicomulco", "tecoxpa", "miacatlan", "tepenahuac")
    val clave = claves.firstOrNull { q.contains(it) } ?: if (q.contains("villa")) "villa milpa alta" else null
    if (clave != null) {
        val info = c.infoDe(clave)
        val resumen = c.resumenDe(clave, 320)
        if (info != null && resumen != null) {
            val lugares = c.lugaresDe(clave).size
            val extra = if (lugares > 0) " Tiene $lugares ${if (lugares == 1) "lugar de interés registrado" else "lugares de interés registrados"}." else ""
            return "${info.nombre}: $resumen$extra Entra a «Conocer el pueblo» en tu Pasaporte para ver todo."
        }
    }

    // Reconoce una ruta por su nombre ignorando palabras comunes.
    val palabrasSueltas = setOf("ruta", "vive", "siente", "ama", "para", "tu", "de", "los", "las", "la", "el", "e", "y")
    val ruta = c.rutas.firstOrNull { r ->
        sinAcentos(r.nombre).split(Regex("[^a-z]+")).any { it.length >= 4 && it !in palabrasSueltas && q.contains(it) }
    }
    if (ruta != null) {
        val texto = ruta.descripcion.replace("\n", " ").trim()
        return "${ruta.nombre}: ${if (texto.length > 320) texto.take(320).trimEnd() + "…" else texto}"
    }
    if (q.contains("ruta") || q.contains("recorrido") || q.contains("visitar") || q.contains("recomiend")) {
        return "Las rutas de Milpa Alta son: ${c.rutas.joinToString("; ") { it.nombre }}. Mira los detalles en Explorar, en «Nuestras Rutas»."
    }

    if (listOf("hosped", "dormir", "hotel", "alojar", "quedar", "cabana").any { q.contains(it) }) {
        return "Puedes hospedarte en: ${c.hospedajes.joinToString("; ") { it.nombre }}. Encuentras sus datos y cómo llegar en Explorar, en «Dónde hospedarse»."
    }

    if (q.contains("feria") || q.contains("fiesta")) {
        return "Las ferias tradicionales son: ${FERIAS_TRADICIONALES.joinToString("; ") { "${it.pueblo} (${it.mes.lowercase()})" }}. Te recomiendo confirmar las fechas con la Alcaldía antes de ir."
    }

    if (listOf("comer", "comida", "restaurante", "mole", "antojito", "hambre").any { q.contains(it) }) {
        val restaurantes = c.lugares.filter { it.tipo == "restaurante" }
        val ejemplos = restaurantes.take(3).joinToString("; ") { it.nombre }
        return if (restaurantes.isEmpty()) "Entra a la ruta «Del Mole» en Explorar para conocer la gastronomía de Milpa Alta."
        else "Hay ${restaurantes.size} restaurantes registrados, por ejemplo: $ejemplos. Los demás los ves dentro de la ficha de cada pueblo."
    }

    if (listOf("sello", "pasaporte", "foto", "collage", "visita", "app").any { q.contains(it) }) {
        return "Para conseguir un sello, abre tu Pasaporte, elige un pueblo y toma una foto. Cuando termines de recorrerlo, toca «Terminar visita» y yo armo un collage con tus fotos."
    }

    return "Puedo contarte de los 12 pueblos, las rutas, el hospedaje y las ferias. Prueba preguntando, por ejemplo: «¿Qué hay en San Pedro Atocpan?»."
}
