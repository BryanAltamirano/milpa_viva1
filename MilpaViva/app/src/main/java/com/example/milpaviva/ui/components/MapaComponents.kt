package com.example.milpaviva.ui.components

import androidx.compose.foundation.Canvas
import com.example.milpaviva.R
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.Image
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.milpaviva.data.model.FERIAS_TRADICIONALES
import com.example.milpaviva.data.model.Simbolo
import com.example.milpaviva.ui.theme.*

// Fondo ilustrado tipo mapa: pergamino con un camino dorado punteado y árboles dibujados.
fun Modifier.mapaFondo(): Modifier = this.drawBehind {
    drawRect(Pergamino)
    val camino = Path().apply {
        moveTo(0f, size.height * .22f)
        cubicTo(size.width * .3f, size.height * .08f, size.width * .6f, size.height * .38f, size.width, size.height * .18f)
    }
    drawPath(camino, RutaCrema, style = Stroke(14f, cap = StrokeCap.Round))
    drawPath(camino, DoradoInstitucional.copy(alpha = .5f), style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f))))
    listOf(.08f to .05f, .9f to .08f, .5f to .03f, .95f to .55f, .04f to .7f, .85f to .93f, .12f to .9f).forEach { (x, y) ->
        val c = Offset(size.width * x, size.height * y)
        drawCircle(Bosque.copy(alpha = .30f), 22f, c)
        drawCircle(BosqueOscuro.copy(alpha = .30f), 14f, c.copy(y = c.y - 10f))
    }
}

// Pin del mapa en forma de gota con color propio. Con emblema muestra la imagen del pueblo y una palomita verde si ya se visitó.
@Composable
fun MapaPin(
    color: Color,
    activo: Boolean,
    modifier: Modifier = Modifier,
    @DrawableRes emblema: Int? = null,
    ancho: Dp = 30.dp
) {
    val alto = ancho * 1.27f
    Box(modifier.size(ancho, alto)) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.width / 2
            val punta = Path().apply {
                moveTo(size.width * .15f, r * 1.5f)
                lineTo(size.width / 2, size.height)
                lineTo(size.width * .85f, r * 1.5f)
                close()
            }
            drawPath(punta, color)
            drawCircle(color, r, Offset(r, r))
            if (emblema != null) {
                drawCircle(Color.White, r * .80f, Offset(r, r))
            } else {
                drawCircle(RutaCrema, r * .62f, Offset(r, r))
                drawCircle(if (activo) DoradoInstitucional else color.copy(alpha = .35f), r * .38f, Offset(r, r))
            }
        }
        if (emblema != null) {
            Image(
                painter = painterResource(emblema),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = ancho * 0.11f).size(ancho * 0.78f).clip(CircleShape)
            )
            if (activo) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(ancho * 0.38f).background(Bosque, CircleShape).border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(ancho * 0.24f)) }
            }
        }
    }
}

// Cuadro azul con el ícono de un tipo de lugar.
@Composable
fun SimboloChip(simbolo: Simbolo, modifier: Modifier = Modifier, tamano: Int = 28) {
    Box(
        modifier.size(tamano.dp).clip(RoundedCornerShape(5.dp)).background(AzulPlaca),
        contentAlignment = Alignment.Center
    ) {
        Icon(simbolo.icono, simbolo.etiqueta, tint = Color.White, modifier = Modifier.size((tamano * .64f).dp))
    }
}

// Tarjeta crema con borde dorado y animación de entrada; se puede tocar si recibe una acción.
@Composable
fun TarjetaMapa(
    modifier: Modifier = Modifier,
    borde: Color = DoradoInstitucional.copy(alpha = .7f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(18.dp)
    Column(
        modifier.aparece().clip(forma)
            .background(RutaCrema)
            .border(1.5.dp, borde, forma)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
        content = content
    )
}

// Título de sección con una línea dorada debajo.
@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(vertical = 6.dp)) {
        Text(texto, style = MaterialTheme.typography.titleLarge, color = GuindaMilpaAlta)
        Box(Modifier.padding(top = 4.dp).size(48.dp, 3.dp).background(DoradoInstitucional))
    }
}

// Franja de los cinco colores institucionales.
@Composable
fun FranjaCincoColores(modifier: Modifier = Modifier, alto: Dp = 5.dp) {
    Row(modifier.fillMaxWidth().height(alto)) {
        listOf(FranjaRojo, FranjaVerde, FranjaAzul, FranjaNaranja, FranjaRosa).forEach {
            Box(Modifier.weight(1f).fillMaxHeight().background(it))
        }
    }
}

// Encabezado guinda con el logo de la Alcaldía, título, subtítulo y logo de "Gobierno que lucha".
@Composable
fun EncabezadoInstitucional(titulo: String, subtitulo: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().background(GuindaCdmx).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.logo_alcaldia_blanco),
                contentDescription = "Alcaldía Milpa Alta",
                modifier = Modifier.height(52.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, color = Color.White, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                Text(subtitulo, color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.labelMedium, maxLines = 2)
            }
            Image(
                painter = painterResource(R.drawable.gobierno_que_lucha_blanco),
                contentDescription = "Gobierno que lucha",
                modifier = Modifier.height(30.dp),
                contentScale = ContentScale.Fit
            )
        }
        FranjaCincoColores()
    }
}

// Leyenda de los símbolos del mapa.
@Composable
fun LeyendaSimbologia(modifier: Modifier = Modifier) {
    TarjetaMapa(modifier) {
        Text("Simbología", style = MaterialTheme.typography.titleMedium, color = GuindaMilpaAlta)
        Spacer(Modifier.height(8.dp))
        Simbolo.entries.chunked(2).forEach { fila ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                fila.forEach {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        SimboloChip(it); Spacer(Modifier.width(8.dp))
                        Text(it.etiqueta, style = MaterialTheme.typography.bodyMedium, color = TintaMapa)
                    }
                }
            }
        }
    }
}

// Lista de las ferias tradicionales de los pueblos con su mes.
@Composable
fun FeriasTradicionales() {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(FERIAS_TRADICIONALES) { f ->
            Column(Modifier.clip(RoundedCornerShape(14.dp)).background(f.color).padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(f.pueblo, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(f.mes, color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
