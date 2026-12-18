package com.example.milpaviva.data.preferencias

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

// Guarda en el teléfono (SharedPreferences) el nombre del usuario y si ya vio el tutorial.
class Preferencias(context: Context) {
    private val almacen = context.applicationContext.getSharedPreferences("milpa_viva_prefs", Context.MODE_PRIVATE)

    var nombre: String
        get() = almacen.getString(CLAVE_NOMBRE, "") ?: ""
        set(valor) { almacen.edit().putString(CLAVE_NOMBRE, valor).apply() }

    var tutorialVisto: Boolean
        get() = almacen.getBoolean(CLAVE_TUTORIAL, false)
        set(valor) { almacen.edit().putBoolean(CLAVE_TUTORIAL, valor).apply() }

    // Claves de guardado y reglas del nombre: mínimo 2 y máximo 24 caracteres.
    companion object {
        private const val CLAVE_NOMBRE = "nombre"
        private const val CLAVE_TUTORIAL = "tutorial_visto"
        const val MINIMO = 2
        const val MAXIMO = 24

        // Deja solo letras, números y algunos signos, quita espacios repetidos y recorta al máximo.
        fun limpiarNombre(texto: String): String =
            texto.filter { it.isLetterOrDigit() || it == ' ' || it == '.' || it == '-' || it == '_' || it == '\'' }
                .replace(Regex("\\s+"), " ")
                .take(MAXIMO)

        // El nombre es válido si, ya limpio, tiene al menos 2 caracteres.
        fun esValido(texto: String): Boolean = limpiarNombre(texto).trim().length >= MINIMO
    }
}

// Perfil observable por la interfaz: cuando cambia el nombre o el tutorial, las pantallas se actualizan solas.
class PerfilUsuario(private val preferencias: Preferencias) {
    var nombre by mutableStateOf(preferencias.nombre)
        private set
    var tutorialVisto by mutableStateOf(preferencias.tutorialVisto)
        private set

    // Limpia y guarda el nombre si es válido.
    fun guardarNombre(nuevo: String) {
        val limpio = Preferencias.limpiarNombre(nuevo).trim()
        if (limpio.length < Preferencias.MINIMO) return
        preferencias.nombre = limpio
        nombre = limpio
    }

    // Marca el tutorial como visto.
    fun marcarTutorialVisto() {
        preferencias.tutorialVisto = true
        tutorialVisto = true
    }

    // Permite volver a ver el tutorial (desde el perfil).
    fun reiniciarTutorial() {
        preferencias.tutorialVisto = false
        tutorialVisto = false
    }
}

// Forma de compartir el perfil con todas las pantallas sin pasarlo una por una; se provee en MainActivity.
val LocalPerfil = staticCompositionLocalOf<PerfilUsuario> { error("Falta PerfilUsuario: se provee en MainActivity") }
