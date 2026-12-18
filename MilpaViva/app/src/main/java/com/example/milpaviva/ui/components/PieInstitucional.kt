package com.example.milpaviva.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.milpaviva.R
import com.example.milpaviva.ui.theme.*

// Datos de contacto oficiales de la Alcaldía que se muestran en el pie.
private const val CORREO_CONTACTO = "contacto@milpa-alta.cdmx.gob.mx"
private const val CORREO_ALCALDIA = "milpa-alta@cdmx.gob.mx"
private const val TELEFONO_TEXTO = "(55) 5862 3150"
private const val TELEFONO_MARCAR = "+525558623150"
private const val DIRECCION = "Av. México Esq. Constitución S/N, Alcaldía Milpa Alta C.P. 12000."
private const val SITIO_ALCALDIA = "https://www.milpa-alta.cdmx.gob.mx/"
private const val PROGRAMA_GOBIERNO = "https://www.milpa-alta.cdmx.gob.mx/transparencia/alcaldiavin/AMA/2025/DSGRI/01/PG_Milpa_Alta.pdf"

// Abre una dirección web, correo o teléfono con la app correspondiente; si no hay ninguna avisa con un mensaje.
fun abrirEnlace(context: Context, uri: String, accion: String = Intent.ACTION_VIEW) {
    try {
        context.startActivity(Intent(accion, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No encontramos una app para abrir esto", Toast.LENGTH_SHORT).show()
    }
}

// Abre Google Maps para llegar a un punto; si no está instalado usa cualquier app de mapas.
fun abrirNavegacion(context: Context, lat: Double, lng: Double, nombre: String) {
    try {
        val ruta = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$lat,$lng"))
            .setPackage("com.google.android.apps.maps").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(ruta)
    } catch (e: ActivityNotFoundException) {
        abrirEnlace(context, "geo:0,0?q=$lat,$lng(${Uri.encode(nombre)})")
    }
}

// Pie de página institucional: logos, contacto, emergencias (911 y 089), programa de gobierno y derechos reservados.
@Composable
fun PieInstitucional(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val patron = ImageBitmap.imageResource(R.drawable.footer_patron)
    // Patrón decorativo que se repite como fondo.
    val brochaPatron = remember(patron) { ShaderBrush(ImageShader(patron, TileMode.Repeated, TileMode.Repeated)) }

    Column(modifier.fillMaxWidth()) {
        FranjaCincoColores()
        Column(
            Modifier.fillMaxWidth().background(GuindaCdmx).drawBehind { drawRect(brochaPatron) }.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Image(painterResource(R.drawable.logo_alcaldia_blanco), "Alcaldía Milpa Alta", Modifier.height(72.dp), contentScale = ContentScale.Fit)
                Box(Modifier.width(1.dp).height(56.dp).background(Color.White.copy(alpha = .4f)))
                Image(painterResource(R.drawable.gobierno_que_lucha_blanco), "Gobierno que lucha", Modifier.height(44.dp), contentScale = ContentScale.Fit)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Filas de contacto: correo, teléfono, dirección y correo de la Alcaldía (cada una abre la app correspondiente).
                Text("Contacto", color = Color.White, style = MaterialTheme.typography.titleMedium)
                FilaContacto(Icons.Filled.Email, CORREO_CONTACTO) { abrirEnlace(context, "mailto:$CORREO_CONTACTO") }
                FilaContacto(Icons.Filled.Phone, TELEFONO_TEXTO) { abrirEnlace(context, "tel:$TELEFONO_MARCAR", Intent.ACTION_DIAL) }
                FilaContacto(Icons.Filled.Place, DIRECCION) { abrirEnlace(context, "geo:0,0?q=" + Uri.encode(DIRECCION)) }
                FilaContacto(Icons.Filled.Email, CORREO_ALCALDIA) { abrirEnlace(context, "mailto:$CORREO_ALCALDIA") }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Botones para llamar a emergencias y denuncia anónima.
                Text("Emergencias", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonPie("911", "Emergencias", Modifier.weight(1f)) { abrirEnlace(context, "tel:911", Intent.ACTION_DIAL) }
                    BotonPie("089", "Denuncia anónima", Modifier.weight(1f)) { abrirEnlace(context, "tel:089", Intent.ACTION_DIAL) }
                }
            }

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, Color.White.copy(alpha = .6f), RoundedCornerShape(12.dp))
                    .clickable { abrirEnlace(context, PROGRAMA_GOBIERNO) }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Description, null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text("Descarga el programa de Gobierno", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Comunicación", "Trámites y Servicios", "Transparencia").forEach {
                    Text(it, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { abrirEnlace(context, SITIO_ALCALDIA) })
                }
            }
        }
        Box(Modifier.fillMaxWidth().background(Color(0xFF7A1A38)).padding(12.dp), contentAlignment = Alignment.Center) {
            Text(
                "© 2026 Alcaldía Milpa Alta. Todos los derechos reservados.",
                color = Color.White.copy(alpha = .9f), fontSize = 11.sp, textAlign = TextAlign.Center
            )
        }
    }
}

// Fila con ícono y texto que se puede tocar.
@Composable
private fun FilaContacto(icono: ImageVector, texto: String, alTocar: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = alTocar).padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
        Icon(icono, null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(texto, color = Color.White, fontSize = 13.sp)
    }
}

// Botón con borde para los números de emergencia.
@Composable
private fun BotonPie(numero: String, descripcion: String, modifier: Modifier, alTocar: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, Color.White.copy(alpha = .6f), RoundedCornerShape(12.dp))
            .clickable(onClick = alTocar).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(numero, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
        Text(descripcion, color = Color.White.copy(alpha = .9f), fontSize = 11.sp)
    }
}
