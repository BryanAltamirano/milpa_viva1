package com.example.milpaviva.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.milpaviva.ui.theme.*

// Traduce el nombre de un ícono de Font Awesome (el que usa el sitio web) a un ícono de la app. Si no hay equivalente usa un pin de lugar.
fun iconoWeb(nombreFontAwesome: String): ImageVector = when {
    "hat-cowboy" in nombreFontAwesome -> Icons.Filled.HistoryEdu
    "campground" in nombreFontAwesome -> Icons.Filled.Forest
    "tree" in nombreFontAwesome -> Icons.Filled.Park
    "bowl-food" in nombreFontAwesome -> Icons.Filled.Restaurant
    "droplet" in nombreFontAwesome -> Icons.Filled.WaterDrop
    "leaf" in nombreFontAwesome -> Icons.Filled.Eco
    "seedling" in nombreFontAwesome -> Icons.Filled.Spa
    "people-roof" in nombreFontAwesome -> Icons.Filled.FamilyRestroom
    "wifi" in nombreFontAwesome -> Icons.Filled.Wifi
    "shower" in nombreFontAwesome -> Icons.Filled.Shower
    "parking" in nombreFontAwesome -> Icons.Filled.LocalParking
    "paw" in nombreFontAwesome -> Icons.Filled.Pets
    "mug-hot" in nombreFontAwesome -> Icons.Filled.Coffee
    else -> Icons.Filled.Place
}

// Ícono para cada tipo de lugar.
fun iconoTipoLugar(tipo: String): ImageVector = when (tipo) {
    "iglesia" -> Icons.Filled.Church
    "capilla" -> Icons.Filled.Church
    "restaurante" -> Icons.Filled.Restaurant
    "hospedaje" -> Icons.Filled.Hotel
    else -> Icons.Filled.Place
}

// Color de la franja institucional para cada tipo de lugar.
fun colorTipoLugar(tipo: String): Color = when (tipo) {
    "iglesia" -> FranjaAzul
    "capilla" -> FranjaVerde
    "restaurante" -> FranjaNaranja
    "hospedaje" -> FranjaRosa
    else -> GuindaCdmx
}

// Nombre en plural para mostrar el tipo de lugar.
fun etiquetaTipoLugar(tipo: String): String = when (tipo) {
    "iglesia" -> "Iglesias"
    "capilla" -> "Capillas de barrio"
    "restaurante" -> "Restaurantes"
    "hospedaje" -> "Hospedaje"
    else -> tipo
}
