package com.example.milpaviva.data.model

import java.io.File

// Una visita a un pueblo guardada en el teléfono: su carpeta, las fotos tomadas y el collage final (si ya se generó).
data class Visita(
    val pueblo: String,
    val id: String,
    val carpeta: File,
    val fotos: List<File>,
    val collage: File?
) {
    // La visita está terminada cuando ya existe el collage.
    val terminada: Boolean get() = collage != null
    // Fecha de la visita: el identificador guarda la hora; si no es válido se usa la fecha de la carpeta.
    val fechaMillis: Long get() = id.toLongOrNull() ?: carpeta.lastModified()
}
