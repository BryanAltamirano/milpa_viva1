package com.example.milpaviva.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.milpaviva.ui.theme.*

// Tipos de lugar del mapa (iglesia, restaurante, museo, etc.) con su nombre y su ícono.
enum class Simbolo(val etiqueta: String, val icono: ImageVector) {
    IGLESIA("Iglesia", Icons.Filled.Church),
    RESTAURANTE("Restaurante", Icons.Filled.Restaurant),
    MUSEO("Museo", Icons.Filled.AccountBalance),
    ARTESANIAS("Artesanías", Icons.Filled.Palette),
    TEMAZCAL("Temazcal", Icons.Filled.HotTub),
    NAHUATL("Lengua Náhuatl", Icons.Filled.Translate),
    GLOBOS("Globos de Cantoya", Icons.Filled.Celebration),
    SENDERISMO("Senderismo", Icons.Filled.Hiking),
    CAMPISMO("Campismo", Icons.Filled.Forest),
    HOSPEDAJE("Hospedaje", Icons.Filled.Cottage),
    MIRADOR("Mirador", Icons.Filled.Landscape),
    AREA_RECREATIVA("Área recreativa", Icons.Filled.Park)
}

// Feria tradicional de un pueblo: mes en que se celebra y color con el que se distingue.
data class Feria(val pueblo: String, val mes: String, val color: Color)

// Calendario de ferias de los pueblos de Milpa Alta.
val FERIAS_TRADICIONALES = listOf(
    Feria("Villa Milpa Alta", "Agosto", GuindaMilpaAlta),
    Feria("San Pablo Oztotepec", "Septiembre", Bosque),
    Feria("San Antonio Tecómitl", "Marzo – Abril", Terracota),
    Feria("San Lorenzo Tlacoyucan", "Agosto", AzulPlaca),
    Feria("San Pedro Atocpan", "Octubre", PinMagenta),
    Feria("Santa Ana Tlacotenco", "Septiembre", DoradoInstitucional),
    Feria("San Salvador Cuauhtenco", "Diciembre", PinNaranja)
)

// Busca la feria de un pueblo por su nombre (o devuelve nada si no tiene).
fun feriaDe(pueblo: String): Feria? = FERIAS_TRADICIONALES.firstOrNull { it.pueblo == pueblo }
