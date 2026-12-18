package com.example.milpaviva.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Esquema de colores de la app: guinda como color principal, verde como secundario y dorado de apoyo, sobre fondo pergamino.
private val LightColorScheme = lightColorScheme(
    primary = GuindaMilpaAlta,
    secondary = Bosque,
    tertiary = DoradoInstitucional,
    background = Pergamino,
    surface = RutaCrema,
    surfaceVariant = PergaminoOscuro,
    onPrimary = SurfaceLight,
    onSecondary = SurfaceLight,
    onTertiary = TintaMapa,
    onBackground = TintaMapa,
    onSurface = TintaMapa,
    onSurfaceVariant = TintaMapa,
    outline = DoradoInstitucional
)

// Tema que envuelve toda la interfaz con los colores y la tipografía de Milpa Viva.
@Composable
fun MilpaVivaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = MilpaTypography,
        content = content
    )
}
