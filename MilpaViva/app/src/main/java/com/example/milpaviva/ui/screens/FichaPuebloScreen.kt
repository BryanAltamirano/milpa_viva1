package com.example.milpaviva.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.milpaviva.R
import com.example.milpaviva.data.model.rememberContenido
import com.example.milpaviva.data.model.LugarInfo
import com.example.milpaviva.data.model.imagenAsset
import com.example.milpaviva.ui.components.*
import com.example.milpaviva.ui.theme.*

// Clave corta (sin acentos) de cada pueblo, usada para buscar su información, lugares y ubicación.
val Pueblo.clave: String
    get() = when {
        nombre.contains("Villa") -> "villa milpa alta"
        nombre.contains("Tecómitl") -> "tecomitl"
        nombre.contains("Atocpan") -> "atocpan"
        nombre.contains("Oztotepec") -> "oztotepec"
        nombre.contains("Tlacotenco") -> "tlacotenco"
        nombre.contains("Cuauhtenco") -> "cuauhtenco"
        nombre.contains("Tlacoyucan") -> "tlacoyucan"
        nombre.contains("Ohtenco") -> "ohtenco"
        nombre.contains("Xicomulco") -> "xicomulco"
        nombre.contains("Tecoxpa") -> "tecoxpa"
        nombre.contains("Miacatlán") -> "miacatlan"
        else -> "tepenahuac"
    }

// Emblema (imagen del pin) de cada pueblo.
val Pueblo.emblema: Int
    get() = when (clave) {
        "villa milpa alta" -> R.drawable.pin_villa
        "tecomitl" -> R.drawable.pin_tecomitl
        "atocpan" -> R.drawable.pin_atocpan
        "oztotepec" -> R.drawable.pin_oztotepec
        "tlacotenco" -> R.drawable.pin_tlacotenco
        "cuauhtenco" -> R.drawable.pin_cuauhtenco
        "tlacoyucan" -> R.drawable.pin_tlacoyucan
        "ohtenco" -> R.drawable.pin_ohtenco
        "xicomulco" -> R.drawable.pin_xicomulco
        "tecoxpa" -> R.drawable.pin_tecoxpa
        "miacatlan" -> R.drawable.pin_miacatlan
        else -> R.drawable.pin_tepenahuac
    }

// Ficha completa de un pueblo a pantalla completa: foto, símbolos, feria, botón "Cómo llegar", descripción y lugares de interés por tipo.
@Composable
fun FichaPuebloDialog(pueblo: Pueblo, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val contenido = rememberContenido()
    // Información y lugares del pueblo (se recalculan solo si cambia el contenido).
    val info = remember(pueblo.clave, contenido) { contenido.infoDe(pueblo.clave) }
    val lugares = remember(pueblo.clave, contenido) { contenido.lugaresDe(pueblo.clave) }
    var fotoAmpliada by remember { mutableStateOf<ImagenAmpliada?>(null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Pergamino) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().background(GuindaCdmx).statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White) }
                    MapaPin(pueblo.pin, false, emblema = pueblo.emblema, ancho = 30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(pueblo.nombre, color = Color.White, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                }
                FranjaCincoColores()

                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    // Foto del pueblo; al tocarla se abre el visor con zoom.
                    info?.let {
                        AsyncImage(
                            model = imagenAsset(it.imagen), contentDescription = pueblo.nombre,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(210.dp)
                                .clickable { fotoAmpliada = ImagenAmpliada(imagenAsset(it.imagen), pueblo.nombre) }
                        )
                    }
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            pueblo.simbolos.forEach { SimboloChip(it) }
                        }
                        pueblo.feria?.let { Text("Feria tradicional: ${it.mes}", color = it.color, fontWeight = FontWeight.Bold, fontSize = 13.sp) }

                        // Botón que abre Google Maps con la ruta al pueblo.
                        contenido.ubicaciones[pueblo.clave]?.let { (lat, lng) ->
                            Button(
                                onClick = { abrirNavegacion(context, lat, lng, pueblo.nombre) },
                                colors = ButtonDefaults.buttonColors(containerColor = GuindaCdmx), shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Directions, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                                Text("Cómo llegar a ${pueblo.nombre}", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (info != null) {
                            // Descripción dividida en párrafos; los textos cortos sin punto final se muestran como subtítulos.
                            TituloSeccion("Conoce el pueblo")
                            info.descripcion.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }.forEach { parrafo ->
                                val esTitulo = parrafo.length <= 70 && !parrafo.endsWith(".") && !parrafo.contains("\n")
                                if (esTitulo) Text(parrafo, style = MaterialTheme.typography.titleMedium, color = GuindaCdmx, modifier = Modifier.padding(top = 6.dp))
                                else Text(parrafo, fontSize = 14.sp, lineHeight = 21.sp, color = TintaMapa)
                            }
                        } else {
                            Text(pueblo.descripcion, fontSize = 14.sp, color = TintaMapa)
                        }

                        if (lugares.isNotEmpty()) {
                            // Lugares agrupados por tipo: iglesias, capillas, restaurantes y hospedaje.
                            TituloSeccion("Lugares de interés")
                            listOf("iglesia", "capilla", "restaurante", "hospedaje").forEach { tipo ->
                                val delTipo = lugares.filter { it.tipo == tipo }
                                if (delTipo.isNotEmpty()) {
                                    Text(etiquetaTipoLugar(tipo), style = MaterialTheme.typography.titleMedium, color = TintaMapa)
                                    delTipo.forEach { TarjetaLugar(it) }
                                }
                            }
                        }
                    }
                    PieInstitucional()
                    Spacer(Modifier.navigationBarsPadding())
                }
            }
        }
    }
    fotoAmpliada?.let { VisorImagen(it, onCerrar = { fotoAmpliada = null }) }
}

// Tarjeta de un lugar: nombre, datos, ruta, botón de cómo llegar (si tiene ubicación) y de llamar (si tiene teléfono).
@Composable
internal fun TarjetaLugar(lugar: LugarInfo, etiquetaPueblo: String? = null) {
    val context = LocalContext.current
    val color = colorTipoLugar(lugar.tipo)
    TarjetaMapa(Modifier.fillMaxWidth(), borde = color.copy(alpha = .7f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                Icon(iconoTipoLugar(lugar.tipo), null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(lugar.nombre, fontWeight = FontWeight.Bold, color = TintaMapa, fontSize = 14.sp)
                if (etiquetaPueblo != null) Text(etiquetaPueblo, fontSize = 11.sp, color = GuindaCdmx, fontWeight = FontWeight.SemiBold)
                if (lugar.ruta.isNotEmpty()) Text("Ruta: ${lugar.ruta}", fontSize = 11.sp, color = TintaMapa.copy(alpha = .65f))
            }
        }
        Spacer(Modifier.height(6.dp))
        listOf("Dirección" to lugar.direccion, "Días" to lugar.dias, "Horario" to lugar.horario, "Costos" to lugar.costos, "Contacto" to lugar.contacto, "" to lugar.detalle)
            .filter { it.second.isNotEmpty() }
            .forEach { (etiqueta, valor) ->
                Text(if (etiqueta.isEmpty()) valor else "$etiqueta: $valor", fontSize = 12.sp, color = TintaMapa, modifier = Modifier.padding(vertical = 1.dp))
            }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lugar.lat != null && lugar.lng != null) {
                OutlinedButton(onClick = {
                    abrirNavegacion(context, lugar.lat, lugar.lng, lugar.nombre)
                }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(Icons.Default.Directions, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Cómo llegar", fontSize = 12.sp)
                }
            } else {
                Text("Ubicación en el mapa pendiente", fontSize = 11.sp, color = TintaMapa.copy(alpha = .55f), modifier = Modifier.align(Alignment.CenterVertically))
            }
            val telefono = Regex("\\d[\\d\\s]{8,}\\d").find(lugar.contacto)?.value?.filter { it.isDigit() }
            if (telefono != null) {
                OutlinedButton(onClick = { abrirEnlace(context, "tel:$telefono", Intent.ACTION_DIAL) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Llamar", fontSize = 12.sp)
                }
            }
        }
    }
}
